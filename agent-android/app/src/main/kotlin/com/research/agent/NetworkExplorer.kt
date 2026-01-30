package com.research.agent

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.net.NetworkInterface

/**
 * NetworkExplorer: Facilitates authorized network diagnostics.
 */
class NetworkExplorer(private val context: Context) {

    /**
     * Get a summary of the current network state.
     */
    fun getNetworkState(): String {
        Log.d("ResearchAgent", "Auditing network state...")
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(activeNetwork)

        val result = JSONObject()
        result.put("connected", activeNetwork != null)
        result.put("isWifi", caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ?: false)
        result.put("isCellular", caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ?: false)
        result.put("isVPN", caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) ?: false)

        // Interfaces
        val interfacesArray = JSONArray()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val ni = interfaces.nextElement()
                val item = JSONObject()
                item.put("name", ni.name)
                item.put("isUp", ni.isUp)
                item.put("hwAddress", ni.hardwareAddress?.joinToString(":") { "%02x".format(it) } ?: "N/A")
                interfacesArray.put(item)
            }
        } catch (e: Exception) {
            Log.e("ResearchAgent", "Error listing interfaces: ${e.message}")
        }
        result.put("interfaces", interfacesArray)

        return result.toString()
    }
}
