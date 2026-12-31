package com.example.overlaystandoff

object PotatoModule {
    private const val LOW_RES = "960x540"
    private const val LOW_DPI = "240"

    fun enable(): Result<String> = ShizukuHelper.exec(
        "wm size $LOW_RES; " +
        "wm density $LOW_DPI; " +
        "settings put global window_animation_scale 0; " +
        "settings put global transition_animation_scale 0; " +
        "settings put global animator_duration_scale 0"
    )

    fun disable(): Result<String> = ShizukuHelper.exec(
        "wm size reset; " +
        "wm density reset; " +
        "settings put global window_animation_scale 1; " +
        "settings put global transition_animation_scale 1; " +
        "settings put global animator_duration_scale 1"
    )
}
