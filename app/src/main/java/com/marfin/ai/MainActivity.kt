
package com.marfin.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.content.pm.PackageManager
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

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
        subtitle.text = "JAILBREAK TOOL • APK ANALYZER V2"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER
        layout.addView(subtitle)

        val button = Button(this)
        button.text = "PILIH FILE APK"
        layout.addView(button)

        result = TextView(this)
        result.text = """
            MARFIN AI ANALYSIS V2

            Pilih APK untuk memulai
            pemeriksaan aplikasi.

            Fitur:
            • Package Name
            • App Version
            • Permissions
            • Target SDK
            • File Size
            • SHA-256
        """.trimIndent()

        result.setTextColor(Color.WHITE)
        result.textSize = 14f
        result.setPadding(8, 25, 8, 20)
        layout.addView(result)

        button.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.type = "application/vnd.android.package-archive"
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(intent, 100)
        }

        val info = TextView(this)
        info.text = "\nMARFIN AI SYSTEM\nAPK INSPECTOR • SECURITY SCANNER"
        info.setTextColor(purple)
        info.gravity = Gravity.CENTER
        layout.addView(info)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }

    @Deprecated("Legacy picker callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            analyzeApk(uri)
        }
    }

    private fun analyzeApk(uri: Uri) {
        result.text = "MARFIN AI\n\nSedang menganalisis APK..."

        try {
            val fileName = getFileName(uri)
            val file = File(cacheDir, "analysis_temp.apk")

            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Tidak bisa membaca file APK" }
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val packageInfo = packageManager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.GET_PERMISSIONS
            ) ?: throw Exception("File bukan APK valid atau tidak dapat dibaca")

            val appInfo = packageInfo.applicationInfo
            val packageName = packageInfo.packageName
            val version = packageInfo.versionName ?: "Unknown"
            val targetSdk = appInfo?.targetSdkVersion ?: -1

            val permissions = packageInfo.requestedPermissions
                ?.joinToString("\n") { "• $it" }
                ?: "Tidak ditemukan"

            val sha256 = calculateSHA256(file)
            val size = formatSize(file.length())

            result.text = """
                MARFIN AI ANALYSIS V2
                ======================

                FILE INFORMATION

                File: $fileName
                Size: $size

                APPLICATION INFORMATION

                Package: $packageName
                Version: $version
                Target SDK: $targetSdk

                PERMISSIONS

                $permissions

                SECURITY INFORMATION

                SHA-256:
                $sha256

                ANALYSIS STATUS:
                APK berhasil dibaca.

                File asli tidak diubah.
            """.trimIndent()

            file.delete()

        } catch (e: Exception) {
            result.text = """
                MARFIN AI ANALYSIS

                ANALYSIS FAILED

                ${e.message ?: "Unknown error"}

                Periksa kembali file APK.
            """.trimIndent()
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown.apk"

        contentResolver.query(
            uri, null, null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )
                if (index >= 0) {
                    name = cursor.getString(index)
                }
            }
        }

        return name
    }

    private fun calculateSHA256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")

        FileInputStream(file).use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }

        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    private fun formatSize(bytes: Long): String {
        return if (bytes < 1024 * 1024) {
            "%.2f KB".format(bytes / 1024.0)
        } else {
            "%.2f MB".format(bytes / (1024.0 * 1024.0))
        }
    }
}
