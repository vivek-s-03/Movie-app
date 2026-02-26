package com.google.vivek

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform