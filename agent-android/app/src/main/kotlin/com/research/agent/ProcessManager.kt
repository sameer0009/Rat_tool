package com.research.agent

import android.app.ActivityManager
import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

/**
 * ProcessManager: Enumerates running processes for authorized environment analysis.
 */
class ProcessManager(private val context: Context) {

    /**
     * Get a list of running app processes as a JSON string.
     * Note: Access to other app processes is restricted on modern Android versions (Oreo+)
     * unless the agent has specific system-level privileges or is running on a rooted device.
     */
    fun getProcessList(): String {
        Log.d("ResearchAgent", "Enumerating processes...")
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningProcesses = activityManager.runningAppProcesses ?: return JSONObject().put("error", "Failed to retrieve processes").toString()

        val processArray = JSONArray()
        for (process in runningProcesses) {
            val item = JSONObject()
            item.put("name", process.processName)
            item.put("pid", process.pid)
            item.put("uid", process.uid)
            item.put("importance", process.importance)
            processArray.put(item)
        }

        return JSONObject()
            .put("timestamp", System.currentTimeMillis())
            .put("processes", processArray)
            .toString()
    }
}
