package com.artem.glasswidgets.model

enum class WidgetStyle(val label: String) {
    ONE_UI("One UI"),
    LIQUID_GLASS("Liquid Glass"),
    MATERIAL_YOU("Material You"),
    NOTHING("Nothing OS")
}

enum class HapticStrength(val label: String) {
    NONE("None"),
    LIGHT("Light"),
    STRONG("Strong")
}

enum class PreviewWidgetType(val label: String) {
    DIGITAL_CLOCK("Digital Clock"),
    ANALOG_CLOCK("Analog Clock"),
    CALENDAR("Calendar"),
    MUSIC("Music Player"),
    BATTERY("Battery"),
    FAVORITE_APPS("Favorite Apps")
}

data class WidgetConfig(
    val style: WidgetStyle = WidgetStyle.LIQUID_GLASS,
    val accentColor: Long = 0xFF38BDF8,
    val textColor: Long = 0xFFFFFFFF,
    val opacity: Float = 0.35f,
    val edgeHighlight: Float = 0.75f,
    val hapticStrength: HapticStrength = HapticStrength.LIGHT,
    val favoritePackages: List<String> = emptyList()
)

