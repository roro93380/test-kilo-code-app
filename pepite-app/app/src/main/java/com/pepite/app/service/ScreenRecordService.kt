package com.pepite.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.pepite.app.MainActivity
import com.pepite.app.PepiteApplication
import com.pepite.app.R
import com.pepite.app.data.local.PepiteDatabase
import com.pepite.app.data.local.PreferencesManager
import com.pepite.app.data.model.Pepite
import com.pepite.app.data.model.Scan
import com.pepite.app.data.model.ScanStatus
import com.pepite.app.data.remote.GeminiApiClient
import kotlinx.coroutines.*
import java.io.File

class ScreenRecordService : Service() {

    companion object {
        const val ACTION_START = "com.pepite.app.ACTION_START_RECORDING"
        const val ACTION_STOP = "com.pepite.app.ACTION_STOP_RECORDING"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val NOTIFICATION_ID = 1001

        var isRecording = false
            private set

        fun startRecording(context: Context, resultCode: Int, resultData: Intent) {
            val intent = Intent(context, ScreenRecordService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, resultData)
            }
            context.startForegroundService(intent)
        }

        fun stopRecording(context: Context) {
            val intent = Intent(context, ScreenRecordService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var scanId: Long = 0
    private var startTime: Long = 0

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var database: PepiteDatabase

    override fun onCreate() {
        super.onCreate()
        database = PepiteDatabase.getDatabase(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, -1)
                val resultData = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                if (resultData != null) {
                    startForeground(NOTIFICATION_ID, createRecordingNotification())
                    startRecordingInternal(resultCode, resultData)
                    // Haptic feedback - short vibration
                    vibrateShort()
                }
            }
            ACTION_STOP -> {
                // Haptic feedback - double vibration
                vibrateDouble()
                stopRecordingInternal()
            }
        }
        return START_NOT_STICKY
    }

    private fun startRecordingInternal(resultCode: Int, resultData: Intent) {
        val projectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = projectionManager.getMediaProjection(resultCode, resultData)

        val metrics = DisplayMetrics()
        val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager.defaultDisplay.getMetrics(metrics)

        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        val screenDensity = metrics.densityDpi

        // Create output file
        val recordingsDir = File(filesDir, "recordings")
        recordingsDir.mkdirs()
        outputFile = File(recordingsDir, "scan_${System.currentTimeMillis()}.mp4")

        // Setup MediaRecorder
        mediaRecorder = MediaRecorder(this).apply {
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            setVideoSize(screenWidth / 2, screenHeight / 2) // Half resolution for compression
            setVideoFrameRate(15) // Lower FPS for smaller file
            setVideoEncodingBitRate(2_000_000) // 2 Mbps
            setOutputFile(outputFile?.absolutePath)
            prepare()
        }

        // Create virtual display
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "PepiteScreenRecord",
            screenWidth / 2,
            screenHeight / 2,
            screenDensity,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            mediaRecorder?.surface,
            null,
            null
        )

        mediaRecorder?.start()
        isRecording = true
        startTime = System.currentTimeMillis()

        // Save scan to database
        serviceScope.launch {
            val scan = Scan(
                videoPath = outputFile?.absolutePath ?: "",
                status = ScanStatus.RECORDING,
            )
            scanId = database.scanDao().insertScan(scan)
        }

        // Start floating bubble
        val bubbleIntent = Intent(this, FloatingBubbleService::class.java)
        startService(bubbleIntent)
    }

    private fun stopRecordingInternal() {
        isRecording = false
        val duration = System.currentTimeMillis() - startTime

        try {
            mediaRecorder?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaRecorder?.release()
        mediaRecorder = null

        virtualDisplay?.release()
        virtualDisplay = null

        mediaProjection?.stop()
        mediaProjection = null

        // Stop floating bubble
        val bubbleIntent = Intent(this, FloatingBubbleService::class.java)
        stopService(bubbleIntent)

        // Update notification
        val notification = createAnalyzingNotification()
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NOTIFICATION_ID, notification)

        // Update scan status and analyze
        serviceScope.launch {
            database.scanDao().updateScan(
                database.scanDao().getScanById(scanId)?.copy(
                    status = ScanStatus.COMPRESSING,
                    duration = duration,
                ) ?: return@launch
            )

            // Analyze with Gemini
            analyzeRecording()
        }
    }

    private suspend fun analyzeRecording() {
        val file = outputFile ?: return

        try {
            // Update status to analyzing
            database.scanDao().updateScan(
                database.scanDao().getScanById(scanId)?.copy(
                    status = ScanStatus.ANALYZING,
                ) ?: return
            )

            val apiKey = com.pepite.app.BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                throw Exception("Gemini API key not configured")
            }

            val client = GeminiApiClient(apiKey)
            val result = client.analyzeVideo(file)
            client.close()

            result.fold(
                onSuccess = { analysisResult ->
                    // Save pepites to database
                    val pepites = analysisResult.items.map { item ->
                        Pepite(
                            scanId = scanId,
                            title = item.title,
                            description = item.description,
                            imageUrl = item.imageUrl,
                            sellerPrice = item.sellerPrice,
                            estimatedValue = item.estimatedValue,
                            profit = item.profit,
                            sourcePlatform = item.sourcePlatform,
                            sourceUrl = item.sourceUrl,
                            category = item.category,
                            condition = item.condition,
                            confidenceScore = item.confidenceScore,
                        )
                    }
                    database.pepiteDao().insertPepites(pepites)

                    val totalProfit = pepites.sumOf { it.profit }

                    // Update scan
                    database.scanDao().updateScan(
                        database.scanDao().getScanById(scanId)?.copy(
                            status = ScanStatus.COMPLETED,
                            pepiteCount = pepites.size,
                            totalProfit = totalProfit,
                        ) ?: return
                    )

                    // Show results notification
                    showResultsNotification(pepites.size, totalProfit)
                },
                onFailure = { error ->
                    database.scanDao().updateScan(
                        database.scanDao().getScanById(scanId)?.copy(
                            status = ScanStatus.FAILED,
                        ) ?: return
                    )
                    showErrorNotification(error.message ?: "Erreur inconnue")
                }
            )
        } catch (e: Exception) {
            database.scanDao().updateScan(
                database.scanDao().getScanById(scanId)?.copy(
                    status = ScanStatus.FAILED,
                ) ?: return
            )
            showErrorNotification(e.message ?: "Erreur inconnue")
        } finally {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun createRecordingNotification(): Notification {
        val stopIntent = Intent(this, ScreenRecordService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, PepiteApplication.CHANNEL_RECORDING)
            .setContentTitle("Scan en cours… 🔴")
            .setContentText("Enregistrement de l'écran actif")
            .setSmallIcon(R.drawable.ic_tile_pepite)
            .setOngoing(true)
            .setColor(0xFFFFD700.toInt())
            .addAction(
                android.R.drawable.ic_media_pause,
                "Arrêter",
                stopPendingIntent
            )
            .build()
    }

    private fun createAnalyzingNotification(): Notification {
        return NotificationCompat.Builder(this, PepiteApplication.CHANNEL_RECORDING)
            .setContentTitle("Analyse en cours… 🔍")
            .setContentText("Compression et envoi à l'IA")
            .setSmallIcon(R.drawable.ic_tile_pepite)
            .setOngoing(true)
            .setColor(0xFFFFD700.toInt())
            .setProgress(0, 0, true)
            .build()
    }

    private fun showResultsNotification(count: Int, totalProfit: Double) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "results")
            putExtra("scan_id", scanId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, PepiteApplication.CHANNEL_RESULTS)
            .setContentTitle("Scan terminé 💎")
            .setContentText("$count Pépites détectées ! (+${String.format("%.0f", totalProfit)}€ potentiels)")
            .setSmallIcon(R.drawable.ic_tile_pepite)
            .setAutoCancel(true)
            .setColor(0xFFFFD700.toInt())
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_view,
                "Voir les résultats",
                pendingIntent
            )
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(2001, notification)
    }

    private fun showErrorNotification(message: String) {
        val notification = NotificationCompat.Builder(this, PepiteApplication.CHANNEL_RESULTS)
            .setContentTitle("Erreur d'analyse ❌")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_tile_pepite)
            .setAutoCancel(true)
            .setColor(0xFFFF5252.toInt())
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(2002, notification)
    }

    private fun vibrateShort() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    private fun vibrateDouble() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 50, 100, 50), -1)
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        isRecording = false
    }
}
