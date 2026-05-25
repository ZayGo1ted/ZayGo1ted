package com.example.util

import com.example.data.InvoiceItem
import org.json.JSONArray
import org.json.JSONObject

object JsonUtil {
    fun serializeItems(items: List<InvoiceItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("productName", item.productName)
            obj.put("quantity", item.quantity)
            obj.put("price", item.price)
            obj.put("total", item.total)
            array.put(obj)
        }
        return array.toString()
    }

    fun deserializeItems(json: String): List<InvoiceItem> {
        val items = mutableListOf<InvoiceItem>()
        if (json.isNotEmpty()) {
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    items.add(
                        InvoiceItem(
                            productName = obj.getString("productName"),
                            quantity = obj.getDouble("quantity"),
                            price = obj.getDouble("price"),
                            total = obj.getDouble("total")
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return items
    }
}
