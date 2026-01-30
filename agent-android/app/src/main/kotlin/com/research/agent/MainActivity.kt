package com.research.agent

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity: The local user interface for the security agent.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStop = findViewById<Button>(R.id.btnStop)
        val statusLabel = findViewById<TextView>(R.id.statusLabel)
        val auditTrail = findViewById<TextView>(R.id.auditTrail)

        // Automatically start the research service on launch
        startAgentService()

        btnStop.setOnClickListener {
            stopAgentService()
            statusLabel.text = "Status: Disabled / Consent Revoked"
            statusLabel.setTextColor(0xFFD32F2F.toInt())
            auditTrail.append("\n[${System.currentTimeMillis()}] User manually stopped service.")
        }
    }

    private fun startAgentService() {
        val serviceIntent = Intent(this, RemoteAgentService::class.java)
        startForegroundService(serviceIntent)
    }

    private fun stopAgentService() {
        val serviceIntent = Intent(this, RemoteAgentService::class.java).apply {
            action = "STOP_AGENT"
        }
        startService(serviceIntent)
    }
}
