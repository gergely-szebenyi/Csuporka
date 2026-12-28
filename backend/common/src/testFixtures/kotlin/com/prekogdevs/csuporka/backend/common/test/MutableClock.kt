package com.prekogdevs.csuporka.backend.common.test

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** A UTC clock that tests set or move; starts at the real time. */
class MutableClock(
    @Volatile private var now: Instant = Instant.now(),
) : Clock() {

    fun set(instant: Instant) {
        now = instant
    }

    fun advanceBy(duration: Duration) {
        now = now.plus(duration)
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = Clock.fixed(now, zone)
}
