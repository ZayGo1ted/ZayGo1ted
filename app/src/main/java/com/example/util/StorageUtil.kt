package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.FileOutputStream
import java.util.*

object StorageUtil {

    private const val PREFS_NAME = "alischicken_prefs"
    private const val KEY_ROOT_URI = "storage_root_uri"

    fun saveRootFolderUri(context: Context, uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ROOT_URI, uri.toString())
            .apply()
    }

    fun getRootFolderUri(context: Context): Uri? {
        val uriString = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ROOT_URI, null)
        return uriString?.let { Uri.parse(it) }
    }

    fun createClientFolder(context: Context, clientName: String) {
        val rootUri = getRootFolderUri(context) ?: return
        val rootDoc = DocumentFile.fromTreeUri(context, rootUri) ?: return
        val folderName = clientName.replace(" ", "_")
        
        if (rootDoc.findFile(folderName) == null) {
            rootDoc.createDirectory(folderName)
        }
    }

    private fun getTargetFolder(context: Context, clientName: String): DocumentFile? {
        val rootUri = getRootFolderUri(context) ?: return null
        val rootDoc = DocumentFile.fromTreeUri(context, rootUri) ?: return null
        
        val clientFolderName = clientName.replace(" ", "_")
        val clientDoc = rootDoc.findFile(clientFolderName) ?: rootDoc.createDirectory(clientFolderName) ?: return null
        
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR).toString()
        val month = (calendar.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        
        val yearDoc = clientDoc.findFile(year) ?: clientDoc.createDirectory(year) ?: return null
        return yearDoc.findFile(month) ?: yearDoc.createDirectory(month)
    }

    fun savePdfSilently(
        context: Context,
        htmlContent: String,
        clientName: String,
        fileName: String,
        onComplete: (Uri?) -> Unit
    ) {
        val handler = Handler(Looper.getMainLooper())
        
        handler.post {
            val webView = WebView(context)
            // Disable hardware acceleration for background drawing to canvas
            webView.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
            
            // Standard A4 width in pixels at standard DPI
            val widthPx = (210 * context.resources.displayMetrics.densityDpi / 25.4).toInt()
            
            webView.settings.javaScriptEnabled = true
            webView.settings.loadWithOverviewMode = true
            webView.settings.useWideViewPort = true
            
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    // Give it a bit more time to fully render images/styles
                    handler.postDelayed({
                        val targetFolder = getTargetFolder(context, clientName)
                        if (targetFolder == null) {
                            onComplete(null)
                            return@postDelayed
                        }

                        val pdfDocFile = targetFolder.createFile("application/pdf", fileName)
                        if (pdfDocFile == null) {
                            onComplete(null)
                            return@postDelayed
                        }

                        try {
                            // Measure and layout as a long strip
                            webView.measure(
                                android.view.View.MeasureSpec.makeMeasureSpec(widthPx, android.view.View.MeasureSpec.EXACTLY),
                                android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
                            )
                            val totalHeight = webView.measuredHeight
                            webView.layout(0, 0, widthPx, totalHeight)

                            // Inject JS to get section heights and row positions
                            val script = """
                                (function() {
                                    var content = document.getElementById('invoice-content');
                                    var header = document.getElementById('header-section');
                                    var footer = document.getElementById('footer-section');
                                    var itemsTable = document.getElementById('items-table');
                                    var tableRows = itemsTable.querySelectorAll('tbody tr');
                                    
                                    function getRelativeTop(el) {
                                        return el.getBoundingClientRect().top - content.getBoundingClientRect().top;
                                    }
                                    
                                    function getRelativeHeight(el) {
                                        return el.getBoundingClientRect().height;
                                    }

                                    var rowOffsets = [];
                                    for (var i = 0; i < tableRows.length; i++) {
                                        rowOffsets.push(getRelativeTop(tableRows[i]));
                                    }
                                    
                                    var result = {
                                        headerHeight: getRelativeHeight(header) + getRelativeTop(header),
                                        footerHeight: getRelativeHeight(footer),
                                        tableTopInContent: getRelativeTop(itemsTable),
                                        tableHeaderHeight: getRelativeHeight(itemsTable.querySelector('thead')),
                                        rowOffsets: rowOffsets,
                                        totalHeight: content.offsetHeight
                                    };
                                    return JSON.stringify(result);
                                })();
                            """.trimIndent()

                            webView.evaluateJavascript(script) { jsonResult ->
                                try {
                                    val cleanedJson = jsonResult?.removePrefix("\"")?.removeSuffix("\"")?.replace("\\\"", "\"")
                                    val json = org.json.JSONObject(cleanedJson ?: "{}")
                                    
                                    val headerHeight = json.optInt("headerHeight", 0)
                                    val footerHeight = json.optInt("footerHeight", 0)
                                    val tableTop = json.optInt("tableTopInContent", 0)
                                    val tableHeaderHeight = json.optInt("tableHeaderHeight", 0)
                                    val rowOffsetsArr = json.optJSONArray("rowOffsets") ?: org.json.JSONArray()
                                    val totalContentHeight = json.optInt("totalHeight", 0)
                                    
                                    val pageHeightPx = (297 * context.resources.displayMetrics.densityDpi / 25.4).toInt()
                                    val document = android.graphics.pdf.PdfDocument()
                                    
                                    var currentRowIndex = 0
                                    val numRows = rowOffsetsArr.length()
                                    var pageNumber = 1
                                    
                                    val margin = 40f // PDF page margin
                                    
                                    while (currentRowIndex < numRows || pageNumber == 1) {
                                        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(widthPx, pageHeightPx, pageNumber).create()
                                        val page = document.startPage(pageInfo)
                                        val canvas = page.canvas
                                        
                                        var currentPdfY = margin
                                        
                                        // 1. Draw Header on every page
                                        canvas.save()
                                        canvas.clipRect(0f, currentPdfY, widthPx.toFloat(), currentPdfY + headerHeight)
                                        canvas.translate(0f, currentPdfY) 
                                        webView.draw(canvas)
                                        canvas.restore()
                                        currentPdfY += headerHeight
                                        
                                        // 2. Draw Table Header on every page
                                        canvas.save()
                                        canvas.clipRect(0f, currentPdfY, widthPx.toFloat(), currentPdfY + tableHeaderHeight)
                                        canvas.translate(0f, currentPdfY - tableTop.toFloat())
                                        webView.draw(canvas)
                                        canvas.restore()
                                        currentPdfY += tableHeaderHeight
                                        
                                        // 3. Draw Rows that fit
                                        var rowsOnThisPage = 0
                                        while (currentRowIndex < numRows) {
                                            val rowY = rowOffsetsArr.getInt(currentRowIndex)
                                            val rowHeight = if (currentRowIndex + 1 < numRows) {
                                                rowOffsetsArr.getInt(currentRowIndex + 1) - rowY
                                            } else {
                                                // Find table end relative to rows (totalContentHeight - footerHeight - rowY)
                                                (totalContentHeight - footerHeight) - rowY
                                            }.coerceAtLeast(10)
                                            
                                            val isLastRow = (currentRowIndex == numRows - 1)
                                            val spaceRequired = rowHeight + (if (isLastRow) footerHeight + 20 else 0)
                                            
                                            if (currentPdfY + spaceRequired <= pageHeightPx - margin || (rowsOnThisPage == 0)) {
                                                // Draw Row
                                                canvas.save()
                                                canvas.clipRect(0f, currentPdfY, widthPx.toFloat(), currentPdfY + rowHeight)
                                                canvas.translate(0f, currentPdfY - rowY.toFloat())
                                                webView.draw(canvas)
                                                canvas.restore()
                                                
                                                currentPdfY += rowHeight
                                                currentRowIndex++
                                                rowsOnThisPage++
                                            } else {
                                                break
                                            }
                                        }
                                        
                                        // 4. Draw Footer if it's the last page
                                        if (currentRowIndex >= numRows) {
                                            val footerTopInWeb = totalContentHeight - footerHeight
                                            val footerAvailableY = pageHeightPx - margin - footerHeight
                                            val targetFooterY = if (currentPdfY + 20f > footerAvailableY) currentPdfY + 20f else footerAvailableY
                                            
                                            canvas.save()
                                            canvas.clipRect(0f, targetFooterY, widthPx.toFloat(), targetFooterY + footerHeight)
                                            canvas.translate(0f, targetFooterY - footerTopInWeb.toFloat())
                                            webView.draw(canvas)
                                            canvas.restore()
                                        }
                                        
                                        document.finishPage(page)
                                        pageNumber++
                                        if (pageNumber > 20) break // Safety break
                                        if (currentRowIndex >= numRows) break
                                    }

                                    context.contentResolver.openOutputStream(pdfDocFile.uri)?.use { outputStream ->
                                        document.writeTo(outputStream)
                                    }
                                    document.close()
                                    onComplete(pdfDocFile.uri)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    onComplete(null)
                                }
                            }
                        } catch (e: Exception) {
                            onComplete(null)
                        }
                    }, 1000) // Increased delay to 1s
                }
            }
            // Set initial layout
            webView.layout(0, 0, widthPx, 2000)
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
        }
    }
}
