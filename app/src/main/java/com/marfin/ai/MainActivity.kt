package com.marfin.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.util.zip.ZipFile

class MainActivity : Activity() {

    private val purple = Color.rgb(170, 100, 255)
    private val dark = Color.rgb(15, 10, 22)
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDashboard()
    }

    private fun showDashboard() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 30, 24, 24)
        layout.setBackgroundColor(dark)

        val title = TextView(this)
        title.text = "MARFIN AI"
        title.textSize = 30f
        title.setTextColor(purple)
        title.gravity = Gravity.CENTER
        layout.addView(title)

        val subtitle = TextView(this)
        subtitle.text = "JAILBREAK TOOL • APK ANALYZER"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER
        layout.addView(subtitle)

        val button = Button(this)
        button.text = "PILIH FILE APK"
        layout.addView(button)

        result = TextView(this)
        result.text = "Silakan pilih APK untuk dianalisis."
        result.setTextColor(Color.WHITE)
        result.textSize = 15f
        result.setPadding(8, 30, 8, 8)
        layout.addView(result)

        button.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.type = "application/vnd.android.package-archive"
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(intent, 100)
        }

        val info = TextView(this)
        info.text = "\nMARFIN AI SYSTEM\nAPK Inspector • Manifest • Security"
        info.setTextColor(purple)
        info.gravity = Gravity.CENTER
        layout.addView(info)

        setContentView(layout)
    }

    @Deprecated("Legacy picker callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            analyzeApk(uri)
        }
    }

    private fun analyzeApk(uri: Uri) {
        try {
            val name = getFileName(uri)
            val type = contentResolver.getType(uri)

            result.text = """
                MARFIN AI ANALYSIS

                File: $name
                MIME: ${type ?: "Unknown"}

                Status: File berhasil dipilih.

                Analisis dasar selesai.
                File asli tidak diubah.
            """.trimIndent()

        } catch (e: Exception) {
            result.text = "ERROR: ${e.message}"
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown.apk"

        contentResolver.query(uri, null, null, null, null)?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) name = it.getString(index)
            }
        }

        return name
    }
}
