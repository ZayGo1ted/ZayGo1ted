package com.example.util

import com.example.data.Invoice
import java.text.SimpleDateFormat
import java.util.*

object ReceiptGenerator {

    fun generateHtml(context: android.content.Context, invoice: Invoice, logoBase64: String? = null): String {
        val prefs = context.getSharedPreferences("alischicken_prefs", android.content.Context.MODE_PRIVATE)
        val sName = prefs.getString("supplier_name", "Ali's Chicken") ?: "Ali's Chicken"
        val sSlogan = prefs.getString("supplier_slogan", "Distribution en Gros de Volaille Premium") ?: "Distribution en Gros de Volaille Premium"
        val sAddress = prefs.getString("supplier_address", "Quartier Industriel, Kénitra, Maroc") ?: "Quartier Industriel, Kénitra, Maroc"
        val sPhone = prefs.getString("supplier_phone", "+212 678-678-087") ?: "+212 678-678-087"
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = sdf.format(Date(invoice.date))
        
        val itemsList = JsonUtil.deserializeItems(invoice.itemsJson)

        var itemsHtml = ""
        itemsList.forEachIndexed { index, item ->
            itemsHtml += """
                <tr>
                    <td class="center-align">${index + 1}</td>
                    <td>${item.productName}</td>
                    <td class="right-align">${"%.1f".format(item.quantity).replace(",", ".")}</td>
                    <td class="right-align">${"%.2f".format(item.price).replace(",", ".")}</td>
                    <td class="right-align">${"%.2f".format(item.total).replace(",", ".")}</td>
                </tr>
            """.trimIndent()
        }

        val logoHtml = if (!logoBase64.isNullOrEmpty()) {
            """<img src="data:image/png;base64,$logoBase64" class="company-logo" />"""
        } else {
            """
            <svg class="company-logo" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200">
                <circle cx="100" cy="80" r="75" fill="none" stroke="#2D1600" stroke-width="8"/>
                <path d="M110 30 C 90 0, 75 25, 75 25 C 50 15, 30 40, 50 60 C 15 60, 10 110, 50 130 C 35 150, 75 160, 90 145 C 115 160, 150 130, 130 110 C 160 90, 150 30, 110 30 Z" fill="#2D1600"/>
                <circle cx="120" cy="50" r="4" fill="#ffffff" />
                <path d="M135 55 L 145 60 L 132 65 Z" fill="#D97706" />
                <text x="100" y="180" font-family="Arial, sans-serif" font-size="20" font-weight="900" fill="#2D1600" text-anchor="middle">$sName</text>
                <text x="100" y="198" font-family="Arial, sans-serif" font-size="11" font-weight="bold" fill="#D97706" text-anchor="middle">$sSlogan</text>
            </svg>
            """.trimIndent()
        }

        val html = """
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bon de Livraison - $sName</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; color: #1a1a1a; background-color: #ffffff; font-size: 13px; line-height: 1.4; width: 100%; margin: 0; padding: 0; overflow-x: hidden; }
        #invoice-content { width: 100%; padding: 40px; background: white; }
        .header-section { width: 100%; margin-bottom: 20px; }
        .header-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }
        .header-table td { vertical-align: top; }
        .company-logo { width: 120px; height: 120px; margin-bottom: 15px; object-fit: contain; }
        .company-info h1 { font-size: 20px; font-weight: 800; color: #000; text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 5px; }
        .company-info p { color: #555; font-size: 11px; line-height: 1.5; }
        .doc-title-box { text-align: right; }
        .doc-title { font-size: 28px; font-weight: 900; color: #1a1a1a; text-transform: uppercase; margin-bottom: 15px; }
        .doc-meta { display: inline-block; width: 220px; text-align: right; }
        .doc-meta td { padding: 4px 0; border-bottom: 1px dashed #e0e0e0; }
        .doc-meta td.label { font-weight: bold; text-align: left; color: #555; width: 100px; }
        .doc-meta td.value { text-align: right; font-weight: 500; }
        .client-box { width: 100%; border-collapse: collapse; margin-bottom: 25px; background: #fafafa; border: 1px solid #ededed; border-radius: 4px; }
        .client-box td { padding: 15px; vertical-align: top; }
        .client-title { font-size: 10px; font-weight: bold; text-transform: uppercase; color: #777; margin-bottom: 5px; letter-spacing: 0.5px; }
        .client-name { font-size: 15px; font-weight: 700; color: #000; margin-bottom: 5px; }
        .client-details p { color: #444; font-size: 12px; margin-bottom: 2px; }
        .items-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }
        .items-table th { background-color: #1a1a1a; color: #ffffff; font-weight: 700; text-transform: uppercase; font-size: 10px; letter-spacing: 0.5px; padding: 10px 12px; text-align: left; border: 1px solid #1a1a1a; }
        .items-table th.right-align, .items-table td.right-align { text-align: right; }
        .items-table th.center-align, .items-table td.center-align { text-align: center; }
        .items-table td { padding: 10px 12px; border-bottom: 1px solid #eee; font-size: 12px; border-left: 1px solid #eee; border-right: 1px solid #eee; }
        .items-table tr:nth-child(even) td { background-color: #fafafa; }
        .totals-section { width: 100%; }
        .totals-container-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .totals-container-table td { vertical-align: top; width: 50%; }
        .amount-words-box { font-size: 11px; color: #555; padding-right: 20px; line-height: 1.6; }
        .amount-words-title { font-weight: bold; color: #222; margin-bottom: 4px; }
        .totals-box { width: 100%; border-collapse: collapse; }
        .totals-box td { padding: 8px 12px; border: 1px solid #eee; font-size: 12px; }
        .totals-box td.label { font-weight: bold; color: #555; width: 60%; }
        .totals-box td.value { text-align: right; font-weight: 600; }
        .totals-box tr.grand-total td { background-color: #1a1a1a; color: #ffffff; font-weight: 700; font-size: 14px; border: 1px solid #1a1a1a; }
        .totals-box tr.grand-total td.label { color: #ffffff; }
        .signature-table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        .signature-table td { width: 50%; vertical-align: top; padding: 10px; height: 120px; border: 1px dashed #cccccc; border-radius: 4px; }
        .signature-title { font-size: 11px; font-weight: bold; text-transform: uppercase; color: #555; margin-bottom: 10px; text-align: center; }
        .signature-placeholder { text-align: center; color: #bbbbbb; font-style: italic; font-size: 11px; margin-top: 40px; }
        .footer-note { text-align: center; font-size: 11px; color: #777; margin-top: 30px; border-top: 1px solid #eaeaea; padding-top: 15px; }
    </style>
</head>
<body>
    <div id="invoice-content">
        <div id="header-section" class="header-section">
            <table class="header-table">
                <tr>
                    <td style="width: 55%;">
                        ${logoHtml}
                        <div class="company-info">
                            <h1>$sName</h1>
                            <p>$sSlogan</p>
                            <p>$sAddress</p>
                            <p>Tél: $sPhone</p>
                        </div>
                    </td>
                    <td style="width: 45%;">
                        <div class="doc-title-box">
                            <div class="doc-title">Bon de Livraison</div>
                            <table class="doc-meta">
                                <tr><td class="label">N° de Bon:</td><td class="value">${invoice.invoiceNumber}</td></tr>
                                <tr><td class="label">Date:</td><td class="value">${dateString}</td></tr>
                                <tr><td class="label">Réglement:</td><td class="value">Espèces</td></tr>
                            </table>
                        </div>
                    </td>
                </tr>
            </table>
            <table class="client-box">
                <tr>
                    <td>
                        <div class="client-title">Destinataire (Client)</div>
                        <div class="client-name">${invoice.customerName}</div>
                        <div class="client-details">
                            <p><strong>Adresse:</strong> ${invoice.customerAddress}</p>
                            <p><strong>Tél:</strong> ${invoice.customerPhone}</p>
                        </div>
                    </td>
                </tr>
            </table>
        </div>
        
        <table class="items-table" id="items-table">
            <thead>
                <tr>
                    <th class="center-align" style="width: 8%;">N°</th>
                    <th style="width: 52%;">Désignation</th>
                    <th class="right-align" style="width: 12%;">Qté</th>
                    <th class="right-align" style="width: 14%;">P.U</th>
                    <th class="right-align" style="width: 14%;">Total</th>
                </tr>
            </thead>
            <tbody>
                $itemsHtml
            </tbody>
        </table>

        <div id="footer-section" class="totals-section">
            <table class="totals-container-table">
                <tr>
                    <td>
                        <div class="amount-words-box">
                            <div class="amount-words-title">Arrêté le présent bon à la somme de :</div>
                            <p><em>${NumberToFrenchWords.convert(Math.round(invoice.total))} Dirhams</em></p>
                        </div>
                    </td>
                    <td>
                        <table class="totals-box">
                            <tr>
                                <td class="label">Total Brut</td>
                                <td class="value">${"%.2f".format(invoice.subtotal).replace(",", ".")} DH</td>
                            </tr>
                            <tr>
                                <td class="label">Remise (${"%.0f".format(invoice.discountPercent)}%)</td>
                                <td class="value">${"%.2f".format(invoice.subtotal - invoice.total).replace(",", ".")} DH</td>
                            </tr>
                            <tr class="grand-total">
                                <td class="label">TOTAL NET A PAYER</td>
                                <td class="value">${"%.2f".format(invoice.total).replace(",", ".")} DH</td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </table>
            <table class="signature-table">
                <tr>
                    <td style="margin-right: 10px;">
                        <div class="signature-title">Signature Client</div>
                        <div class="signature-placeholder">Reçu conforme (nom & signature)</div>
                    </td>
                    <td>
                        <div class="signature-title">Cachet et Signature Fournisseur</div>
                        <div class="signature-placeholder">$sName</div>
                    </td>
                </tr>
            </table>
            <div class="footer-note">
                <p>$sName - Patente N° 45678901 | RC Kénitra 12345 | IF 98765432</p>
                <p style="margin-top: 5px; font-weight: bold;">Merci pour votre confiance !</p>
            </div>
        </div>
    </div>
</body>
</html>
        """.trimIndent()

        return html
    }
}
