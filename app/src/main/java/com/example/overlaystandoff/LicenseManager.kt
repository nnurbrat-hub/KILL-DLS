package com.example.overlaystandoff

import android.content.Context
import android.content.SharedPreferences

object LicenseManager {

    private const val PREF = "lic"
    private const val FIELD = "key"

    // "Ghy_why7d" XOR 0x5A
    private const val MASK = 0x5A
    private val ENCODED = intArrayOf(
        0x1D, 0x32, 0x23, 0x05, 0x2D, 0x32, 0x23, 0x6D, 0x3E
    )

    private fun expected(): ByteArray {
        val out = ByteArray(ENCODED.size)
        for (i in ENCODED.indices) out[i] = (ENCODED[i] xor MASK).toByte()
        return out
    }

    fun validate(input: String): Boolean {
        val a = input.trim().toByteArray(Charsets.UTF_8)
        val b = expected()
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }

    private fun prefs(c: Context): SharedPreferences =
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun save(c: Context, key: String) {
        prefs(c).edit().putString(FIELD, key.trim()).apply()
    }

    fun stored(c: Context): String = prefs(c).getString(FIELD, "") ?: ""

    fun isActivated(c: Context): Boolean {
        val s = stored(c)
        return s.isNotEmpty() && validate(s)
    }
}
