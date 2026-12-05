package com.example.modul7.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performBlocking
import androidx.sqlite.SQLiteStatement
import com.example.modul7.model.Transaction
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TransactionDao_Impl(
  __db: RoomDatabase,
) : TransactionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTransaction: EntityInsertAdapter<Transaction>

  private val __deleteAdapterOfTransaction: EntityDeleteOrUpdateAdapter<Transaction>

  private val __updateAdapterOfTransaction: EntityDeleteOrUpdateAdapter<Transaction>
  init {
    this.__db = __db
    this.__insertAdapterOfTransaction = object : EntityInsertAdapter<Transaction>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `transactions` (`id`,`judul`,`nominal`,`kategori`,`tipe`,`tanggal`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Transaction) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.judul)
        statement.bindLong(3, entity.nominal.toLong())
        statement.bindText(4, entity.kategori)
        statement.bindText(5, entity.tipe)
        statement.bindText(6, entity.tanggal)
      }
    }
    this.__deleteAdapterOfTransaction = object : EntityDeleteOrUpdateAdapter<Transaction>() {
      protected override fun createQuery(): String = "DELETE FROM `transactions` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Transaction) {
        statement.bindLong(1, entity.id.toLong())
      }
    }
    this.__updateAdapterOfTransaction = object : EntityDeleteOrUpdateAdapter<Transaction>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `transactions` SET `id` = ?,`judul` = ?,`nominal` = ?,`kategori` = ?,`tipe` = ?,`tanggal` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Transaction) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.judul)
        statement.bindLong(3, entity.nominal.toLong())
        statement.bindText(4, entity.kategori)
        statement.bindText(5, entity.tipe)
        statement.bindText(6, entity.tanggal)
        statement.bindLong(7, entity.id.toLong())
      }
    }
  }

  public override fun insertTransaction(transaction: Transaction): Long = performBlocking(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfTransaction.insertAndReturnId(_connection, transaction)
    _result
  }

  public override fun deleteTransaction(transaction: Transaction): Int = performBlocking(__db,
      false, true) { _connection ->
    var _result: Int = 0
    _result += __deleteAdapterOfTransaction.handle(_connection, transaction)
    _result
  }

  public override fun updateTransaction(transaction: Transaction): Int = performBlocking(__db,
      false, true) { _connection ->
    var _result: Int = 0
    _result += __updateAdapterOfTransaction.handle(_connection, transaction)
    _result
  }

  public override fun getAllTransactions(): List<Transaction> {
    val _sql: String = "SELECT * FROM transactions ORDER BY id DESC"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfJudul: Int = getColumnIndexOrThrow(_stmt, "judul")
        val _columnIndexOfNominal: Int = getColumnIndexOrThrow(_stmt, "nominal")
        val _columnIndexOfKategori: Int = getColumnIndexOrThrow(_stmt, "kategori")
        val _columnIndexOfTipe: Int = getColumnIndexOrThrow(_stmt, "tipe")
        val _columnIndexOfTanggal: Int = getColumnIndexOrThrow(_stmt, "tanggal")
        val _result: MutableList<Transaction> = mutableListOf()
        while (_stmt.step()) {
          val _item: Transaction
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpJudul: String
          _tmpJudul = _stmt.getText(_columnIndexOfJudul)
          val _tmpNominal: Int
          _tmpNominal = _stmt.getLong(_columnIndexOfNominal).toInt()
          val _tmpKategori: String
          _tmpKategori = _stmt.getText(_columnIndexOfKategori)
          val _tmpTipe: String
          _tmpTipe = _stmt.getText(_columnIndexOfTipe)
          val _tmpTanggal: String
          _tmpTanggal = _stmt.getText(_columnIndexOfTanggal)
          _item = Transaction(_tmpId,_tmpJudul,_tmpNominal,_tmpKategori,_tmpTipe,_tmpTanggal)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
