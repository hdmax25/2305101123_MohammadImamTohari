package com.example.modul7.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.modul7.model.Transaction

@Dao
interface TransactionDao {

    @Insert
    fun insertTransaction(transaction: Transaction): Long

    @Query("SELECT * FROM transactions ORDER BY id DESC")
    fun getAllTransactions(): List<Transaction>

    @Update
    fun updateTransaction(transaction: Transaction): Int

    @Delete
    fun deleteTransaction(transaction: Transaction): Int
}
