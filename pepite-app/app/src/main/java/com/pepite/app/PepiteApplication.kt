package com.pepite.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class PepiteApplication : Application() {

    companion object {
        const val CHANNEL_RECORDING = "recording_channel"
        const val CHANNEL_RESULTS = "results_channel"
        const val CHANNEL_BUBBLE = "bubble_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val recordingChannel = NotificationChannel(
            CHANNEL_RECORDING,
            getString(R.string.channel_recording),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_recording_desc)
            setShowBadge(false)
        }

        val resultsChannel = NotificationChannel(
            CHANNEL_RESULTS,
            getString(R.string.channel_results),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.channel_results_desc)
            enableVibration(true)
        }

        val bubbleChannel = NotificationChannel(
            CHANNEL_BUBBLE,
            getString(R.string.channel_bubble),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_bubble_desc)
            setShowBadge(false)
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(recordingChannel, resultsChannel, bubbleChannel)
        )
    }
}
