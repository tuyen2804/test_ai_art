package com.hlt.videomaker.aiart

import android.content.Context
import org.json.JSONObject

object ArtStyleConfigLoader {
    fun loadStyles(context: Context): List<ArtStyleItem> {
        val styles = mutableListOf<ArtStyleItem>()
        try {
            val jsonString = context.assets.open("AiArt/ArtStyleConfig.json").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val dataArray = jsonObject.getJSONArray("data")
            for (i in 0 until dataArray.length()) {
                val itemObj = dataArray.getJSONObject(i)
                val name = itemObj.getString("name")
                val modelType = itemObj.getString("modelType")
                val unlockType = itemObj.getString("unlockType")
                val originCoverFilePath = itemObj.getString("originCoverFilePath")
                val styleCoverFilePath = itemObj.getString("styleCoverFilePath")
                val width = if (itemObj.has("width")) itemObj.getInt("width") else null
                val height = if (itemObj.has("height")) itemObj.getInt("height") else null
                val md5 = if (itemObj.has("md5")) itemObj.getString("md5") else null
                styles.add(
                    ArtStyleItem(
                        name, modelType, unlockType,
                        originCoverFilePath, styleCoverFilePath, width, height, md5
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return styles
    }
}