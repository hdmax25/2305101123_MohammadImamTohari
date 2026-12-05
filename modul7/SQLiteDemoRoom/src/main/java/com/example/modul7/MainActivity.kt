package com.example.modul7

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modul7.adapter.TransactionAdapter
import com.example.modul7.db.AppDatabase
import com.example.modul7.db.TransactionDao
import com.example.modul7.model.Transaction
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var dao: TransactionDao
    private lateinit var adapter: TransactionAdapter
    private val transactionList = mutableListOf<Transaction>()
    private val dbExecutor = Executors.newSingleThreadExecutor()

    private lateinit var tvTotalSaldo: TextView
    private lateinit var tvTotalPemasukan: TextView
    private lateinit var tvTotalPengeluaran: TextView
    private lateinit var tvEmptyState: TextView

    private lateinit var toggleTipe: MaterialButtonToggleGroup
    private lateinit var etJudul: TextInputEditText
    private lateinit var etNominal: TextInputEditText
    private lateinit var actvKategori: AutoCompleteTextView
    private lateinit var etTanggal: TextInputEditText
    private lateinit var btnSimpan: MaterialButton
    private lateinit var rvTransactions: RecyclerView

    private val rupiahFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("in", "ID"))
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupCategoryDropdown(actvKategori)
        setDefaultDate(etTanggal)

        dao = AppDatabase.getInstance(this).transactionDao()
        adapter = TransactionAdapter(
            transactions = transactionList,
            onEdit = { transaction -> showEditDialog(transaction) },
            onDelete = { transaction -> confirmDelete(transaction) }
        )

        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter

        etTanggal.setOnClickListener { showDatePicker(etTanggal) }
        btnSimpan.setOnClickListener { saveTransaction() }

        loadTransactions()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbExecutor.shutdown()
    }

    private fun initViews() {
        tvTotalSaldo = findViewById(R.id.tvTotalSaldo)
        tvTotalPemasukan = findViewById(R.id.tvTotalPemasukan)
        tvTotalPengeluaran = findViewById(R.id.tvTotalPengeluaran)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        toggleTipe = findViewById(R.id.toggleTipe)
        etJudul = findViewById(R.id.etJudul)
        etNominal = findViewById(R.id.etNominal)
        actvKategori = findViewById(R.id.actvKategori)
        etTanggal = findViewById(R.id.etTanggal)
        btnSimpan = findViewById(R.id.btnSimpan)
        rvTransactions = findViewById(R.id.rvTransactions)
    }

    private fun setupCategoryDropdown(view: AutoCompleteTextView, initialValue: String? = null) {
        val categories = resources.getStringArray(R.array.kategori_transaksi)
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        view.setAdapter(arrayAdapter)
        if (initialValue != null) {
            view.setText(initialValue, false)
        } else if (categories.isNotEmpty()) {
            view.setText(categories[0], false)
        }
    }

    private fun setDefaultDate(target: TextInputEditText) {
        target.setText(dateFormat.format(Calendar.getInstance().time))
    }

    private fun showDatePicker(target: TextInputEditText) {
        val cal = Calendar.getInstance()
        val currentText = target.text?.toString()?.trim()
        if (!currentText.isNullOrEmpty()) {
            runCatching {
                dateFormat.parse(currentText)?.let { cal.time = it }
            }
        }
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                cal.set(year, month, dayOfMonth)
                target.setText(dateFormat.format(cal.time))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTransaction() {
        val judul = etJudul.text?.toString()?.trim().orEmpty()
        val nominalText = etNominal.text?.toString()?.trim().orEmpty()
        val kategori = actvKategori.text?.toString()?.trim().orEmpty()
        val tanggal = etTanggal.text?.toString()?.trim().orEmpty()
        val tipe = if (toggleTipe.checkedButtonId == R.id.btnTipePemasukan) {
            Transaction.TIPE_PEMASUKAN
        } else {
            Transaction.TIPE_PENGELUARAN
        }

        val validated = validateInput(judul, nominalText, kategori, tanggal) ?: return

        val transaction = Transaction(
            judul = judul,
            nominal = validated,
            kategori = kategori,
            tipe = tipe,
            tanggal = tanggal
        )

        dbExecutor.execute {
            val insertedId = dao.insertTransaction(transaction)
            runOnUiThread {
                if (insertedId > 0) {
                    clearForm()
                    loadTransactions()
                    Toast.makeText(this, R.string.msg_insert_success, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.msg_insert_failed, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun validateInput(
        judul: String,
        nominalText: String,
        kategori: String,
        tanggal: String
    ): Int? {
        if (judul.isEmpty()) {
            Toast.makeText(this, R.string.err_judul_kosong, Toast.LENGTH_SHORT).show()
            return null
        }
        val nominal = nominalText.toIntOrNull()
        if (nominal == null || nominal <= 0) {
            Toast.makeText(this, R.string.err_nominal_kosong, Toast.LENGTH_SHORT).show()
            return null
        }
        if (kategori.isEmpty()) {
            Toast.makeText(this, R.string.err_kategori_kosong, Toast.LENGTH_SHORT).show()
            return null
        }
        if (tanggal.isEmpty()) {
            Toast.makeText(this, R.string.err_tanggal_kosong, Toast.LENGTH_SHORT).show()
            return null
        }
        return nominal
    }

    private fun clearForm() {
        etJudul.text?.clear()
        etNominal.text?.clear()
        setDefaultDate(etTanggal)
        toggleTipe.check(R.id.btnTipePengeluaran)
        etJudul.clearFocus()
        etNominal.clearFocus()
    }

    private fun loadTransactions() {
        dbExecutor.execute {
            val list = dao.getAllTransactions()
            runOnUiThread {
                adapter.updateData(list)
                tvEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                updateSummary(list)
            }
        }
    }

    private fun updateSummary(list: List<Transaction>) {
        var totalPemasukan = 0L
        var totalPengeluaran = 0L

        for (item in list) {
            if (item.tipe == Transaction.TIPE_PEMASUKAN) {
                totalPemasukan += item.nominal
            } else {
                totalPengeluaran += item.nominal
            }
        }

        val saldo = totalPemasukan - totalPengeluaran
        val saldoPrefix = if (saldo < 0) "- Rp " else "Rp "
        tvTotalSaldo.text = "$saldoPrefix${rupiahFormat.format(kotlin.math.abs(saldo))}"
        tvTotalSaldo.setTextColor(
            ContextCompat.getColor(
                this,
                if (saldo < 0) R.color.expense_red else R.color.text_primary
            )
        )
        tvTotalPemasukan.text = "Rp ${rupiahFormat.format(totalPemasukan)}"
        tvTotalPengeluaran.text = "Rp ${rupiahFormat.format(totalPengeluaran)}"
    }

    private fun showEditDialog(transaction: Transaction) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_edit_transaction, null)

        val toggleEditTipe = dialogView.findViewById<MaterialButtonToggleGroup>(R.id.toggleEditTipe)
        val etEditJudul = dialogView.findViewById<TextInputEditText>(R.id.etEditJudul)
        val etEditNominal = dialogView.findViewById<TextInputEditText>(R.id.etEditNominal)
        val actvEditKategori = dialogView.findViewById<AutoCompleteTextView>(R.id.actvEditKategori)
        val etEditTanggal = dialogView.findViewById<TextInputEditText>(R.id.etEditTanggal)

        if (transaction.tipe == Transaction.TIPE_PEMASUKAN) {
            toggleEditTipe.check(R.id.btnEditPemasukan)
        } else {
            toggleEditTipe.check(R.id.btnEditPengeluaran)
        }
        etEditJudul.setText(transaction.judul)
        etEditNominal.setText(transaction.nominal.toString())
        setupCategoryDropdown(actvEditKategori, transaction.kategori)
        etEditTanggal.setText(transaction.tanggal)
        etEditTanggal.setOnClickListener { showDatePicker(etEditTanggal) }

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.dialog_edit_title)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_update, null)
            .setNegativeButton(R.string.btn_batal, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val judul = etEditJudul.text?.toString()?.trim().orEmpty()
                val nominalText = etEditNominal.text?.toString()?.trim().orEmpty()
                val kategori = actvEditKategori.text?.toString()?.trim().orEmpty()
                val tanggal = etEditTanggal.text?.toString()?.trim().orEmpty()
                val tipe = if (toggleEditTipe.checkedButtonId == R.id.btnEditPemasukan) {
                    Transaction.TIPE_PEMASUKAN
                } else {
                    Transaction.TIPE_PENGELUARAN
                }

                val nominal = validateInput(judul, nominalText, kategori, tanggal) ?: return@setOnClickListener

                val updated = transaction.copy(
                    judul = judul,
                    nominal = nominal,
                    kategori = kategori,
                    tipe = tipe,
                    tanggal = tanggal
                )
                dbExecutor.execute {
                    dao.updateTransaction(updated)
                    runOnUiThread {
                        loadTransactions()
                        Toast.makeText(this, R.string.msg_update_success, Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            }
        }
        dialog.show()
    }

    private fun confirmDelete(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, transaction.judul))
            .setPositiveButton(R.string.btn_ya_hapus) { _, _ ->
                dbExecutor.execute {
                    dao.deleteTransaction(transaction)
                    runOnUiThread {
                        loadTransactions()
                        Toast.makeText(this, R.string.msg_delete_success, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.btn_batal, null)
            .show()
    }
}
