package com.anindra.messages.data

/** App-wide backdrop pipeline. Texture remains the validated default. */
enum class BackdropBlurEngine(val storageValue: String) {
    TEXTURE("texture"),
    PLATFORM("platform"),
    HAZE_BLUR("haze_blur"),
    LIQUID_GLASS("liquid_glass");

    companion object {
        fun fromStorage(value: String?): BackdropBlurEngine =
            entries.firstOrNull { it.storageValue == value } ?: TEXTURE
    }
}
