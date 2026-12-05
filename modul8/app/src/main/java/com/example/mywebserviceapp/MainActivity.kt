package com.example.mywebserviceapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mywebserviceapp.adapter.ServisAdapter
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var etNamaPelanggan: TextInputEditText
    private lateinit var etPerangkat: TextInputEditText
    private lateinit var etKeluhan: TextInputEditText
    private lateinit var etStatusServis: TextInputEditText
    private lateinit var btnKirim: MaterialButton
    private lateinit var btnAmbil: MaterialButton
    private lateinit var cardStatus: MaterialCardView
    private lateinit var tvStatus: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var rvServis: RecyclerView

    private lateinit var apiService: ApiService
    private lateinit var servisAdapter: ServisAdapter

    companion object {
        // Emulator Android pakai http://10.0.2.2:3000/
        // Jika menggunakan HP asli, ganti ke IP lokal komputer (misalnya http://192.168.1.27:3000/)
        // dan pastikan HP serta komputer terhubung di jaringan Wi-Fi yang sama.
        private const val BASE_URL = "http://192.168.1.27:3000/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initRetrofit()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        etNamaPelanggan = findViewById(R.id.etNamaPelanggan)
        etPerangkat = findViewById(R.id.etPerangkat)
        etKeluhan = findViewById(R.id.etKeluhan)
        etStatusServis = findViewById(R.id.etStatusServis)
        btnKirim = findViewById(R.id.btnKirim)
        btnAmbil = findViewById(R.id.btnAmbil)
        cardStatus = findViewById(R.id.cardStatus)
        tvStatus = findViewById(R.id.tvStatus)
        tvEmpty = findViewById(R.id.tvEmpty)
        rvServis = findViewById(R.id.rvServis)
    }

    private fun initRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)
    }

    private fun setupRecyclerView() {
        servisAdapter = ServisAdapter(
            items = emptyList(),
            onEditClick = { item -> showEditDialog(item) },
            onDeleteClick = { item -> showDeleteConfirmDialog(item) }
        )
        rvServis.layoutManager = LinearLayoutManager(this)
        rvServis.adapter = servisAdapter
    }

    private fun setupListeners() {
        btnKirim.setOnClickListener { sendServisData() }
        btnAmbil.setOnClickListener { fetchServisData() }
    }

    private fun validateInput(
        namaPelanggan: String,
        perangkat: String,
        keluhan: String,
        statusServis: String
    ): PostRequest? {
        if (namaPelanggan.isEmpty() || perangkat.isEmpty() || keluhan.isEmpty() || statusServis.isEmpty()) {
            showStatus(getString(R.string.err_field_kosong), StatusType.ERROR)
            return null
        }

        return PostRequest(
            namaPelanggan = namaPelanggan,
            perangkat = perangkat,
            keluhan = keluhan,
            statusServis = statusServis
        )
    }

    private fun sendServisData() {
        val namaPelanggan = etNamaPelanggan.text?.toString()?.trim().orEmpty()
        val perangkat = etPerangkat.text?.toString()?.trim().orEmpty()
        val keluhan = etKeluhan.text?.toString()?.trim().orEmpty()
        val statusServis = etStatusServis.text?.toString()?.trim().orEmpty()

        val request = validateInput(namaPelanggan, perangkat, keluhan, statusServis) ?: return

        showStatus(getString(R.string.status_loading), StatusType.INFO)

        apiService.postData(request).enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    showStatus(body?.message ?: getString(R.string.status_default), StatusType.SUCCESS)
                    clearForm()
                    body?.data?.let { updateServisList(it) } ?: fetchServisData()
                } else {
                    showStatus(parseErrorMessage(response), StatusType.ERROR)
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                val msg = t.localizedMessage ?: "Unknown error"
                showStatus(getString(R.string.err_koneksi_format, msg), StatusType.ERROR)
            }
        })
    }

    private fun fetchServisData() {
        showStatus(getString(R.string.status_loading), StatusType.INFO)

        apiService.getData().enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    val list = body?.data.orEmpty()
                    updateServisList(list)
                    showStatus(body?.message ?: getString(R.string.status_default), StatusType.SUCCESS)
                } else {
                    showStatus(parseErrorMessage(response), StatusType.ERROR)
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                val msg = t.localizedMessage ?: "Unknown error"
                showStatus(getString(R.string.err_koneksi_format, msg), StatusType.ERROR)
            }
        })
    }

    private fun showEditDialog(item: ServisItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_servis, null)
        val etEditNamaPelanggan = dialogView.findViewById<TextInputEditText>(R.id.etEditNamaPelanggan)
        val etEditPerangkat = dialogView.findViewById<TextInputEditText>(R.id.etEditPerangkat)
        val etEditKeluhan = dialogView.findViewById<TextInputEditText>(R.id.etEditKeluhan)
        val etEditStatusServis = dialogView.findViewById<TextInputEditText>(R.id.etEditStatusServis)

        etEditNamaPelanggan.setText(item.namaPelanggan)
        etEditPerangkat.setText(item.perangkat)
        etEditKeluhan.setText(item.keluhan)
        etEditStatusServis.setText(item.statusServis)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_edit_title)
            .setView(dialogView)
            .setNegativeButton(R.string.dialog_batal, null)
            .setPositiveButton(R.string.dialog_edit_simpan) { _, _ ->
                val namaPelanggan = etEditNamaPelanggan.text?.toString()?.trim().orEmpty()
                val perangkat = etEditPerangkat.text?.toString()?.trim().orEmpty()
                val keluhan = etEditKeluhan.text?.toString()?.trim().orEmpty()
                val statusServis = etEditStatusServis.text?.toString()?.trim().orEmpty()

                val request = validateInput(namaPelanggan, perangkat, keluhan, statusServis)
                    ?: return@setPositiveButton
                updateServisItem(item.id, request)
            }
            .show()
    }

    private fun updateServisItem(id: Int, request: PostRequest) {
        showStatus(getString(R.string.status_loading), StatusType.INFO)

        apiService.updateData(id, request).enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    showStatus(body?.message ?: getString(R.string.status_default), StatusType.SUCCESS)
                    fetchServisData()
                } else {
                    showStatus(parseErrorMessage(response), StatusType.ERROR)
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                val msg = t.localizedMessage ?: "Unknown error"
                showStatus(getString(R.string.err_koneksi_format, msg), StatusType.ERROR)
            }
        })
    }

    private fun showDeleteConfirmDialog(item: ServisItem) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_hapus_title)
            .setMessage(getString(R.string.dialog_hapus_pesan, item.perangkat, item.namaPelanggan))
            .setNegativeButton(R.string.dialog_batal, null)
            .setPositiveButton(R.string.dialog_hapus_ya) { _, _ ->
                deleteServisItem(item.id)
            }
            .show()
    }

    private fun deleteServisItem(id: Int) {
        showStatus(getString(R.string.status_loading), StatusType.INFO)

        apiService.deleteData(id).enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    showStatus(body?.message ?: getString(R.string.status_default), StatusType.SUCCESS)
                    fetchServisData()
                } else {
                    showStatus(parseErrorMessage(response), StatusType.ERROR)
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                val msg = t.localizedMessage ?: "Unknown error"
                showStatus(getString(R.string.err_koneksi_format, msg), StatusType.ERROR)
            }
        })
    }

    private fun updateServisList(items: List<ServisItem>) {
        servisAdapter.updateList(items)
        tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun clearForm() {
        etNamaPelanggan.text?.clear()
        etPerangkat.text?.clear()
        etKeluhan.text?.clear()
        etStatusServis.text?.clear()
        etNamaPelanggan.requestFocus()
    }

    private fun parseErrorMessage(response: Response<*>): String {
        val rawError = response.errorBody()?.string()
        val parsedMsg = try {
            if (!rawError.isNullOrBlank()) {
                JSONObject(rawError).optString("message", response.message())
            } else {
                response.message()
            }
        } catch (e: Exception) {
            response.message()
        }
        return getString(R.string.err_http_format, response.code(), parsedMsg)
    }

    private fun showStatus(message: String, type: StatusType) {
        tvStatus.text = message
        val (bgColor, textColor) = when (type) {
            StatusType.SUCCESS -> R.color.status_success_bg to R.color.status_success_text
            StatusType.ERROR -> R.color.status_error_bg to R.color.status_error_text
            StatusType.INFO -> R.color.status_info_bg to R.color.status_info_text
        }
        cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, bgColor))
        tvStatus.setTextColor(ContextCompat.getColor(this, textColor))
    }

    private enum class StatusType {
        SUCCESS,
        ERROR,
        INFO
    }
}
