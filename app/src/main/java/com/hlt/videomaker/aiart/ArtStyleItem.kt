package com.hlt.videomaker.aiart

data class ArtStyleItem(
    val name: String,
    val modelType: String,
    val unlockType: String,
    val originCoverFilePath: String,
    val styleCoverFilePath: String,
    val width: Int?,
    val height: Int?,
    val md5: String? = null
)