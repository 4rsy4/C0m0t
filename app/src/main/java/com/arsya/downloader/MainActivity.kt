package com.arsya.downloader

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var urlInput: EditText
    private lateinit var logText: TextView
    private lateinit var engineStatus: TextView
    private lateinit var btnDownload: Button
    private lateinit var modeAudio: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        urlInput = findViewById(R.id.urlInput)
        logText = findViewById(R.id.logText)
        engineStatus = findViewById(R.id.engineStatus)
        btnDownload = findViewById(R.id.btnDownload)
        modeAudio = findViewById(R.id.modeAudio)

        handleSharedIntent(intent)
        initAndAutoUpdateEngine()

        btnDownload.setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (url.isEmpty()) {
                logText.text = "Tempel link terlebih dahulu."
                return@setOnClickListener
            }
            startDownload(url, modeAudio.isChecked)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleSharedIntent(it) }
    }

    private fun handleSharedIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { sharedText ->
                val urlRegex = "(https?://\\S+)".toRegex()
                val foundUrl = urlRegex.find(sharedText)?.value
                if (foundUrl != null) {
                    urlInput.setText(foundUrl)
                }
            }
        }
    }

    private fun initAndAutoUpdateEngine() {
        btnDownload.isEnabled = false
        CoroutineScope(Dispatchers.IO).launch {
            try {
                YoutubeDL.getInstance().init(applicationContext)
                FFmpeg.getInstance().init(applicationContext)
                Aria2c.getInstance().init(applicationContext)

                withContext(Dispatchers.Main) {
                    engineStatus.text = "Engine siap • Mengecek update otomatis..."
                    btnDownload.isEnabled = true
                }

                val status = YoutubeDL.getInstance().updateYoutubeDL(
                    applicationContext,
                    YoutubeDL.UpdateChannel.STABLE
                )
                withContext(Dispatchers.Main) {
                    engineStatus.text = "Engine aktif & terbaru (${status?.name ?: "UP_TO_DATE"})"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    engineStatus.text = "Engine siap (Mode Offline)"
                    logText.text = "Catatan init/update: ${e.message}"
                    btnDownload.isEnabled = true
                }
            }
        }
    }

    private fun startDownload(url: String, isAudioOnly: Boolean) {
        btnDownload.isEnabled = false
        logText.text = "Memproses link..."

        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadDir.exists()) downloadDir.mkdirs()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = YoutubeDLRequest(url)

                request.addOption("--downloader", "libaria2c.so")
                request.addOption("--downloader-args", "aria2c:-x 8 -s 8 -k 1M")
                request.addOption("--no-check-certificate")
                request.addOption("--no-mtime")
                request.addOption("-o", "${downloadDir.absolutePath}/%(title).100s.%(ext)s")

                if (isAudioOnly) {
                    request.addOption("-x")
                    request.addOption("--audio-format", "mp3")
                    request.addOption("--audio-quality", "0")
                } else {
                    request.addOption("-f", "bv*+ba/b")
                    request.addOption("--merge-output-format", "mp4")
                }

                YoutubeDL.getInstance().execute(request) { progress, _, line ->
                    runOnUiThread {
                        logText.text = "Progress: ${String.format("%.1f", progress)}%\n\n$line"
                    }
                }

                withContext(Dispatchers.Main) {
                    logText.text = "SELESAI!\nTersimpan di folder: Download"
                    btnDownload.isEnabled = true
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    logText.text = "Gagal mengunduh:\n${e.message}"
                    btnDownload.isEnabled = true
                }
            }
        }
    }
}
