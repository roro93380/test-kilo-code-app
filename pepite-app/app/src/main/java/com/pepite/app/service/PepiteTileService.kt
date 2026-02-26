package com.pepite.app.service

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class PepiteTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()

        if (ScreenRecordService.isRecording) {
            // Stop recording
            ScreenRecordService.stopRecording(this)
            qsTile?.state = Tile.STATE_INACTIVE
            qsTile?.label = "Pépite Scan"
            qsTile?.subtitle = "Tap pour scanner"
            qsTile?.updateTile()
        } else {
            // Start recording - need to request MediaProjection permission
            val intent = Intent(this, MediaProjectionPermissionActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTileState() {
        qsTile?.let { tile ->
            if (ScreenRecordService.isRecording) {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Pépite"
                tile.subtitle = "Scan actif 🔴"
            } else {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Pépite Scan"
                tile.subtitle = "Tap pour scanner"
            }
            tile.updateTile()
        }
    }
}
