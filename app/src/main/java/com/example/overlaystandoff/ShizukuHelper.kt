package com.example.overlaystandoff

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuHelper {

    const val PKG_STANDOFF = "com.axlebolt.standoff2"

    fun isReady(): Boolean =
        Shizuku.pingBinder() &&
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    fun exec(cmd: String): Result<String> = runCatching {
        require(Shizuku.pingBinder()) { "Shizuku не запущен" }
        require(Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) { "Нет разрешения Shizuku" }
        val p = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
        val out = p.inputStream.bufferedReader().readText().trim()
        val err = p.errorStream.bufferedReader().readText().trim()
        val code = p.waitFor()
        if (code == 0) out else "exit=$code $err".trim()
    }
}
