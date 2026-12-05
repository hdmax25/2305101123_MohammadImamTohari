package com.example.modul7.model

data class Transaction(
    val id: Int = 0,
    val judul: String,
    val nominal: Int,
    val kategori: String,
    val tipe: String,
    val tanggal: String
) {
    companion object {
        const val TIPE_PEMASUKAN = "Pemasukan"
        const val TIPE_PENGELUARAN = "Pengeluaran"
    }
}
