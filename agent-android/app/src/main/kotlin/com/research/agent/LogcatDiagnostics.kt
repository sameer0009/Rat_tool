package com.research.agent

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * LogcatDiagnostics: Facilitates reading and filtering system logs.
 */
class LogcatDiagnostics(private val filterTag: String? = null) {

    private var isCapturing = false

    /**
     * Start capturing logs and stream them to the provided callback.
     * This requires the READ_LOGS permission.
     */
    fun startCapture(onLogReceived: (String) -> Unit) {
        if (isCapturing) return
        isCapturing = true

        Thread {
            try {
                // Command to read logcat. We filter by tag if provided.
                val cmd = if (filterTag != null) {
                    arrayOf("logcat", "-s", filterTag)
                } else {
                    arrayOf("logcat", "*:V")
                }

                val process = Runtime.getRuntime().exec(cmd)
                val reader = BufferedReader(InputStreamReader(process.inputStream))

                Log.d("ResearchAgent", "Logcat capture started.")

                while (isCapturing) {
                    val line = reader.readLine()
                    if (line != null) {
                        onLogReceived(line)
                    } else {
                        break
                    }
                }
            } catch (e: Exception) {
                Log.e("ResearchAgent", "Error capturing logcat: ${e.message}")
            } finally {
                stopCapture()
            }
        }.start()
    }

    fun stopCapture() {
        isCapturing = false
        Log.d("ResearchAgent", "Logcat capture stopped.")
    }
}
