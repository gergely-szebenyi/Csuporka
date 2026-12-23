package com.prekogdevs.csuporka.mobile

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
