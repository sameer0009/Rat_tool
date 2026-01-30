package com.research.agent

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream

/**
 * ShellManager: Handles interactive shell sessions for authorized research.
 */
class ShellManager {

    private var currentProcess: Process? = null
    private var isRunning = false

    /**
     * Execute a command and stream output back to the server.
     * This is a non-interactive implementation for demonstration.
     */
    fun executeCommand(command: String, onOutput: (String) -> Unit, onComplete: (Int) -> Unit) {
        if (isRunning) return
        isRunning = true

        Thread {
            try {
                Log.d("ResearchAgent", "Executing SHELL: $command")
                val process = Runtime.getRuntime().exec(arrayOf("/system/bin/sh", "-c", command))
                currentProcess = process

                val reader = BufferedReader(InputStreamReader(process.inputStream))
                val errorReader = BufferedReader(InputStreamReader(process.errorStream))

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    onOutput(line!!)
                }

                while (errorReader.readLine().also { line = it } != null) {
                    onOutput("ERR: $line")
                }

                val exitCode = process.waitFor()
                onComplete(exitCode)

            } catch (e: Exception) {
                onOutput("CRITICAL ERROR: ${e.message}")
                onComplete(-1)
            } finally {
                isRunning = false
                currentProcess = null
            }
        }.start()
    }

    /**
     * Forcefully terminate an active shell session.
     * Used by the Kill-Switch.
     */
    fun killSession() {
        isRunning = false
        currentProcess?.destroy()
        Log.w("ResearchAgent", "Shell session forcefully killed.")
    }
}
