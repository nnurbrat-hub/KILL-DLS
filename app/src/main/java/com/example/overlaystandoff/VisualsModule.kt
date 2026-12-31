package com.example.overlaystandoff

object VisualsModule {

    fun collect(): String {
        val bat = ShizukuHelper.exec("dumpsys battery | grep level")
            .getOrDefault("").trim()
            .removePrefix("level: ")
            .ifBlank { "—" }

        val pingRaw = ShizukuHelper.exec("ping -c 1 -W 1 8.8.8.8 | grep time=").getOrDefault("")
        val ping = pingRaw.substringAfter("time=", "").substringBefore(" ms", "")
            .let { if (it.isBlank()) "—" else "$it ms" }

        val frames = ShizukuHelper.exec(
            "dumpsys gfxinfo ${ShizukuHelper.PKG_STANDOFF} | grep 'Total frames rendered'"
        ).getOrDefault("").substringAfter(":").trim().ifBlank { "—" }

        return "Frames: $frames | Ping: $ping | Bat: $bat%"
    }
}
