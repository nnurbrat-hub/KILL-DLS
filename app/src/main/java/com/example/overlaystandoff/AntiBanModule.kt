package com.example.overlaystandoff

object AntiBanModule {
    fun hideSelf(pkg: String): Result<String> =
        ShizukuHelper.exec("pm hide --user 0 $pkg")

    fun unhideSelf(pkg: String): Result<String> =
        ShizukuHelper.exec("pm unhide --user 0 $pkg")
}
