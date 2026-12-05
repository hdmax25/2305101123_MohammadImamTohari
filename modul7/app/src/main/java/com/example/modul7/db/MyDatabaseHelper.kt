package com.example.modul7.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "expense.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "transactions"

        const val COLUMN_ID = "id"
        const val COLUMN_JUDUL = "judul"
        const val COLUMN_NOMINAL = "nominal"
        const val COLUMN_KATEGORI = "kategori"
        const val COLUMN_TIPE = "tipe"
        const val COLUMN_TANGGAL = "tanggal"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_JUDUL TEXT NOT NULL,
                $COLUMN_NOMINAL INTEGER NOT NULL,
                $COLUMN_KATEGORI TEXT NOT NULL,
                $COLUMN_TIPE TEXT NOT NULL,
                $COLUMN_TANGGAL TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
