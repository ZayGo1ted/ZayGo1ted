package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allCustomers: Flow<List<Customer>> = appDao.getAllCustomers()
    val allProducts: Flow<List<Product>> = appDao.getAllProducts()
    val allInvoices: Flow<List<Invoice>> = appDao.getAllInvoices()

    suspend fun insertCustomer(customer: Customer) {
        appDao.insertCustomer(customer)
    }
    
    suspend fun updateCustomer(customer: Customer) {
        appDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        appDao.deleteCustomer(customer)
    }

    suspend fun insertProduct(product: Product) {
        appDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        appDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        appDao.deleteProduct(product)
    }

    suspend fun insertInvoice(invoice: Invoice) {
        appDao.insertInvoice(invoice)
    }
}
