package com.swordfish.lemuroid.lib.library

enum class CoreID(
    val coreName: String,
    val coreDisplayName: String,
    val libretroFileName: String,
) {
    GAMBATTE(
        "gambatte",
        "Gambatte",
        "libgambatte_libretro_android.so",
    ),
    MGBA(
        "mgba",
        "mGBA",
        "libmgba_libretro_android.so",
    ),
}

fun findByName(query: String): CoreID? = CoreID.values().firstOrNull { it.coreName == query }
