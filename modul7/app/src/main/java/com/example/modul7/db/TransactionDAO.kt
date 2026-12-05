package com.example.modul7.db

import android.content.ContentValues
import android.content.Context
import com.example.modul7.model.Transaction

class TransactionDAO(context: Context) {

    private val dbHelper = MyDatabaseHelper(context)

    fun insertTransaction(transaction: Transaction): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MyDatabaseHelper.COLUMN_JUDUL, transaction.judul)
            put(MyDatabaseHelper.COLUMN_NOMINAL, transaction.nominal)
            put(MyDatabaseHelper.COLUMN_KATEGORI, transaction.kategori)
            put(MyDatabaseHelper.COLUMN_TIPE, transaction.tipe)
            put(MyDatabaseHelper.COLUMN_TANGGAL, transaction.tanggal)
        }
        return db.insert(MyDatabaseHelper.TABLE_NAME, null, values)
    }

    fun getAllTransactions(): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MyDatabaseHelper.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${MyDatabaseHelper.COLUMN_ID} DESC"
        )

        cursor.use {
            val idxId = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_ID)
            val idxJudul = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_JUDUL)
            val idxNominal = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_NOMINAL)
            val idxKategori = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_KATEGORI)
            val idxTipe = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_TIPE)
            val idxTanggal = it.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_TANGGAL)

            while (it.moveToNext()) {
                list.add(
                    Transaction(
                        id = it.getInt(idxId),
                        judul = it.getString(idxJudul),
                        nominal = it.getInt(idxNominal),
                        kategori = it.getString(idxKategori),
                        tipe = it.getString(idxTipe),
                        tanggal = it.getString(idxTanggal)
                    )
                )
            }
        }
        return list
    }

    fun updateTransaction(transaction: Transaction): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MyDatabaseHelper.COLUMN_JUDUL, transaction.judul)
            put(MyDatabaseHelper.COLUMN_NOMINAL, transaction.nominal)
            put(MyDatabaseHelper.COLUMN_KATEGORI, transaction.kategori)
            put(MyDatabaseHelper.COLUMN_TIPE, transaction.tipe)
            put(MyDatabaseHelper.COLUMN_TANGGAL, transaction.tanggal)
        }
        return db.update(
            MyDatabaseHelper.TABLE_NAME,
            values,
            "${MyDatabaseHelper.COLUMN_ID}=?",
            arrayOf(transaction.id.toString())
        )
    }

    fun deleteTransaction(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            MyDatabaseHelper.TABLE_NAME,
            "${MyDatabaseHelper.COLUMN_ID}=?",
            arrayOf(id.toString())
        )
    }
}
