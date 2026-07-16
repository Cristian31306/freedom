package com.sakthisaran.freedon.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sakthisaran.freedon.FreedomApp
import com.sakthisaran.freedon.R
import timber.log.Timber

class LogsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logs)

        val tvLogs = findViewById<TextView>(R.id.tvLogs)
        val fabCopyLogs = findViewById<FloatingActionButton>(R.id.fabCopyLogs)

        val logsText = synchronized(FreedomApp.memoryLogs) {
            FreedomApp.memoryLogs.joinToString("\n")
        }
        tvLogs.text = if (logsText.isEmpty()) "No logs available yet." else logsText

        fabCopyLogs.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Freedom App Logs", tvLogs.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Logs copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        val btnSimulateCall = findViewById<android.widget.Button>(R.id.btnSimulateCall)
        btnSimulateCall.setOnClickListener {
            com.sakthisaran.freedon.ble.GlobalVar.callState = com.sakthisaran.freedon.enums.CallState.INCOMING_CALL
            com.sakthisaran.freedon.ble.GlobalVar.callerName = "Test Llamada"
            com.sakthisaran.freedon.ble.GlobalVar.callerNumber = "123456789"
            com.sakthisaran.freedon.ble.BleService.sendStatusUpdate()
            Toast.makeText(this, "Llamada Simulada Enviada a la Moto!", Toast.LENGTH_SHORT).show()
        }
    }
}
