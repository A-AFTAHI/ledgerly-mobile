package com.ledgerly.mobile.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.gson.Gson

/** Local cache of the user's invoices for offline browsing and search. */
class InvoiceStore(context: Context) : SQLiteOpenHelper(context, "invoices.db", null, 1) {

    private val gson = Gson()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE invoices (id TEXT PRIMARY KEY, number TEXT, customer TEXT, " +
                "total TEXT, currency TEXT, status TEXT, raw TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS invoices")
        onCreate(db)
    }

    fun cache(invoices: List<Invoice>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("invoices", null, null)
            for (inv in invoices) {
                val values = ContentValues().apply {
                    put("id", inv.id)
                    put("number", inv.number)
                    put("customer", inv.customer)
                    put("total", inv.total)
                    put("currency", inv.currency)
                    put("status", inv.status)
                    put("raw", gson.toJson(inv))
                }
                db.insert("invoices", null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun search(query: String): List<Invoice> {
        val sql = "SELECT id, number, customer, total, currency, status FROM invoices " +
            "WHERE customer LIKE '%" + query + "%' OR number LIKE '%" + query + "%'"
        val result = mutableListOf<Invoice>()
        readableDatabase.rawQuery(sql, null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Invoice(
                        id = cursor.getString(0),
                        number = cursor.getString(1),
                        customer = cursor.getString(2),
                        total = cursor.getString(3),
                        currency = cursor.getString(4),
                        status = cursor.getString(5),
                        dueDate = "",
                    )
                )
            }
        }
        return result
    }
}
