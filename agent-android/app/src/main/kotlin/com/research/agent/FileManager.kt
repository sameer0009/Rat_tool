package com.research.agent

import android.util.Log
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * FileManager: Provides remote access to authorized file systems.
 */
class FileManager {

    /**
     * List files in a directory and return as a JSON summary.
     */
    fun listDirectory(path: String): String {
        val dir = File(path)
        if (!dir.exists() || !dir.isDirectory) {
            return JSONObject().put("error", "Directory not found").toString()
        }

        val fileList = JSONArray()
        dir.listFiles()?.forEach { file ->
            val item = JSONObject()
            item.put("name", file.name)
            item.put("isDir", file.isDirectory)
            item.put("size", file.length())
            item.put("lastModified", file.lastModified())
            fileList.put(item)
        }

        return JSONObject()
            .put("path", path)
            .put("files", fileList)
            .toString()
    }

    /**
     * Read the content of a file (Base64 or Plaintext depending on type).
     * In a production system, this would have strict path whitelisting.
     */
    fun readFile(path: String): String {
        val file = File(path)
        if (!file.exists() || !file.isFile) {
            return JSONObject().put("error", "File not found").toString()
        }

        return try {
            val content = file.readText()
            JSONObject()
                .put("path", path)
                .put("content", content)
                .toString()
        } catch (e: Exception) {
            JSONObject().put("error", "Access Denied: ${e.message}").toString()
        }
    }

    /**
     * Retrieve raw file content for transfer.
     */
    fun getFileContent(path: String): ByteArray? {
        val file = File(path)
        return if (file.exists() && file.isFile) {
            file.readBytes()
        } else {
            null
        }
    }
}
