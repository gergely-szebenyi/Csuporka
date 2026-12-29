package com.prekogdevs.csuporka.backend.identity.service

import com.prekogdevs.csuporka.backend.identity.domain.SessionRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import kotlin.time.toKotlinInstant

/** Deletes, once a day, the sessions that can no longer be refreshed. */
@Component
class ExpiredSessionCleanup(
    private val sessions: SessionRepository,
    private val clock: Clock,
) {

    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    @Transactional
    fun deleteExpiredSessions() = sessions.deleteExpired(clock.instant().toKotlinInstant())
}
