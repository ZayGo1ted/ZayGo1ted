package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Customer
import com.example.data.Invoice
import com.example.data.InvoiceItem
import com.example.ui.MainViewModel
import com.example.ui.components.CustomHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InputBg
import com.example.ui.theme.PrimaryAccentDark
import com.example.ui.theme.PrimaryAccentLight
import com.example.ui.theme.TotalBg
import com.example.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewInvoiceScreen(viewModel: MainViewModel) {
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var expandedCustomer by remember { mutableStateOf(false) }

    // Map of product ID to quantity
    val quantities = remember { mutableStateMapOf<Int, Double>() }
    var discountPercent by remember { mutableStateOf(0.0) }

    // Calculate totals
    var subtotal = 0.0
    products.forEach { product ->
        val qty = quantities[product.id] ?: 0.0
        subtotal += qty * product.price
    }
    val discountAmount = subtotal * (discountPercent / 100.0)
    val total = subtotal - discountAmount

    Scaffold(
        topBar = {
            CustomHeader(title = "Nouveau Bon", subtitle = "Création de commande")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    // Customer Dropdown custom styled
                    ExposedDropdownMenuBox(
                        expanded = expandedCustomer,
                        onExpandedChange = { expandedCustomer = !expandedCustomer },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PrimaryAccentLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .menuAnchor(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryAccentDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                        tint = White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("CLIENT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryAccentDark.copy(alpha = 0.7f)))
                                    Text(selectedCustomer?.name ?: "Sélectionner un client", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))
                                }
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                        }
                        
                        ExposedDropdownMenu(
                            expanded = expandedCustomer,
                            onDismissRequest = { expandedCustomer = false }
                        ) {
                            if (customers.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Aucun client") },
                                    onClick = { expandedCustomer = false }
                                )
                            }
                            customers.forEach { customer ->
                                DropdownMenuItem(
                                    text = { Text(customer.name) },
                                    onClick = {
                                        selectedCustomer = customer
                                        expandedCustomer = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("PRODUIT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant))
                        Text("POIDS (KG)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }

                items(products) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = product.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = "Prix: ${product.price} DH",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedTextField(
                                value = quantities[product.id]?.let { if (it > 0) it.toString() else "" } ?: "",
                                onValueChange = { newValue ->
                                    val qty = newValue.toDoubleOrNull() ?: 0.0
                                    quantities[product.id] = qty
                                },
                                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Bold),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .width(90.dp)
                                    .background(InputBg, RoundedCornerShape(12.dp)),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                    focusedBorderColor = PrimaryAccentDark
                                )
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = if (discountPercent > 0) discountPercent.toString() else "",
                        onValueChange = { discountPercent = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Remise globale (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Summary Dark Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(TotalBg)
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TOTAL NET À PAYER", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = White.copy(alpha = 0.5f)))
                            Text("${"%.2f".format(total)} DH", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, color = White))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("REMISE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = White.copy(alpha = 0.5f)))
                            Text("- ${"%.2f".format(discountAmount)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = White))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Button(
                        onClick = {
                            if (selectedCustomer == null) {
                                Toast.makeText(context, "Veuillez sélectionner un client", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (subtotal <= 0) {
                                Toast.makeText(context, "Veuillez ajouter des quantités", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val invoiceItems = products.mapNotNull { product ->
                                val qty = quantities[product.id] ?: 0.0
                                if (qty > 0) {
                                    InvoiceItem(
                                        productName = product.name,
                                        quantity = qty,
                                        price = product.price,
                                        total = qty * product.price
                                    )
                                } else null
                            }

                            val timestamp = System.currentTimeMillis()
                            val cal = java.util.Calendar.getInstance()
                            val year = cal.get(java.util.Calendar.YEAR)
                            val invoiceNum = "BL-$year-${(1000..9999).random()}"

                            val invoice = Invoice(
                                invoiceNumber = invoiceNum,
                                date = timestamp,
                                customerName = selectedCustomer!!.name,
                                customerPhone = selectedCustomer!!.phone,
                                customerAddress = selectedCustomer!!.address,
                                subtotal = subtotal,
                                discountPercent = discountPercent,
                                total = total,
                                itemsJson = com.example.util.JsonUtil.serializeItems(invoiceItems)
                            )
                            
                            viewModel.addInvoice(invoice)
                            Toast.makeText(context, "Bon sauvegardé", Toast.LENGTH_SHORT).show()
                            
                            val logoBase64 = com.example.util.PdfUtil.getLogoBase64(context)
                            val htmlContent = com.example.util.ReceiptGenerator.generateHtml(context, invoice, logoBase64)
                            
                            val fileName = "${selectedCustomer!!.name.replace(" ", "_")}_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestamp))}.pdf"
                            
                            com.example.util.StorageUtil.savePdfSilently(
                                context,
                                htmlContent,
                                selectedCustomer!!.name,
                                fileName
                            ) { uri ->
                                if (uri != null) {
                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                        setPackage("com.whatsapp")
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    try {
                                        context.startActivity(shareIntent)
                                    } catch (e: Exception) {
                                        // WhatsApp not installed, show chooser
                                        val chooser = android.content.Intent.createChooser(
                                            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            },
                                            "Partager le Bon"
                                        )
                                        context.startActivity(chooser)
                                    }
                                } else {
                                    Toast.makeText(context, "Erreur lors de la génération du PDF. Vérifiez le dossier de stockage.", Toast.LENGTH_LONG).show()
                                }
                            }

                            selectedCustomer = null
                            quantities.clear()
                            discountPercent = 0.0
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccentLight, contentColor = PrimaryAccentDark)
                    ) {
                        Icon(androidx.compose.material.icons.Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Imprimer / PDF", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
