package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val address: String
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val date: Long,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val subtotal: Double,
    val discountPercent: Double,
    val total: Double,
    val pdfUri: String? = null,
    val itemsJson: String // Serialized items
)

// Data class to represent items inside itemsJson
data class InvoiceItem(
    val productName: String,
    val quantity: Double,
    val price: Double,
    val total: Double
)
