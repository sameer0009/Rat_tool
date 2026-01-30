package com.research.agent

import android.os.Build
import android.util.Log
import org.json.JSONObject

/**
 * SystemAuditor: Collects hardware and firmware environment metadata.
 */
object SystemAuditor {

    /**
     * Returns a JSON string of system build info.
     */
    fun getEnvironmentInfo(): String {
        Log.d("ResearchAgent", "Collecting system audit...")
        val info = JSONObject()
        
        info.put("manufacturer", Build.MANUFACTURER)
        info.put("model", Build.MODEL)
        info.put("androidVersion", Build.VERSION.RELEASE)
        info.put("sdkInt", Build.VERSION.SDK_INT)
        info.put("securityPatch", Build.VERSION.SECURITY_PATCH)
        info.put("board", Build.BOARD)
        info.put("fingerprint", Build.FINGERPRINT)
        info.put("supportedAbis", Build.SUPPORTED_ABIS.joinToString())
        info.put("time", System.currentTimeMillis())

        return info.toString()
    }
}
