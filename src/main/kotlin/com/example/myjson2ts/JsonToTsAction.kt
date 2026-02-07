package com.example.myjson2ts

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ide.CopyPasteManager
import org.json.JSONArray
import org.json.JSONObject
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection

class JsonToTsAction : AnAction("JSON → TypeScript") {

    override fun actionPerformed(e: AnActionEvent) {
        val clipboard = CopyPasteManager.getInstance()
        val content = clipboard.getContents(DataFlavor.stringFlavor) as? String ?: return

        try {
            val json = JSONObject(content)
            val ts = "type Root = ${resolveType(json)}"
            clipboard.setContents(StringSelection(ts))
        } catch (_: Exception) {
        }
    }

    private fun resolveType(value: Any): String {
        return when (value) {
            is JSONObject -> objectToTs(value)
            is JSONArray -> arrayToTs(value)
            is String -> "string"
            is Int, is Long, is Double -> "number"
            is Boolean -> "boolean"
            else -> "any"
        }
    }

    private fun objectToTs(obj: JSONObject): String {
        val sb = StringBuilder("{\n")
        for (key in obj.keys()) {
            val value = obj.get(key)
            sb.append("  $key: ${resolveType(value)};\n")
        }
        sb.append("}")
        return sb.toString()
    }

    private fun arrayToTs(arr: JSONArray): String {
        if (arr.length() == 0) return "any[]"
        val first = arr.get(0)
        return "${resolveType(first)}[]"
    }
}
