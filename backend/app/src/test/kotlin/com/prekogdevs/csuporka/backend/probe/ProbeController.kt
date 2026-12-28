package com.prekogdevs.csuporka.backend.probe

import com.prekogdevs.csuporka.backend.common.error.ConflictException
import com.prekogdevs.csuporka.backend.common.error.FieldValidationException
import com.prekogdevs.csuporka.backend.common.error.NotFoundException
import com.prekogdevs.csuporka.backend.common.openapi.ApiErrors
import com.prekogdevs.csuporka.backend.common.security.CurrentUser
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import com.prekogdevs.csuporka.contract.recipe.RecipeRequestDto
import com.prekogdevs.csuporka.contract.recipe.validateRecipe
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/**
 * Endpoints that exist only on the test classpath, so the end-to-end tests can check the JSON
 * settings and the error handling of `:common` before any feature endpoint exists.
 */
@RestController
@RequestMapping("/api/probe")
class ProbeController {

    @PostMapping("/echo")
    fun echo(@RequestBody body: ProbeBody): ProbeBody = body

    @GetMapping("/items/{id}")
    fun item(@PathVariable id: Uuid): ProbeItem = ProbeItem(id)

    @GetMapping("/days")
    fun days(@RequestParam from: LocalDate): ProbeDays = ProbeDays(from)

    @PostMapping("/recipes")
    @ApiErrors(ErrorCode.VALIDATION_FAILED)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun recipe(@RequestBody request: RecipeRequestDto) {
        val fieldErrors = validateRecipe(request)
        if (fieldErrors.isNotEmpty()) throw FieldValidationException(fieldErrors)
    }

    /** The sample protected endpoint: who the token belongs to and their household right now. */
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal currentUser: CurrentUser): ProbeMe =
        ProbeMe(currentUser.userId, currentUser.householdId, currentUser.sessionId)

    @GetMapping("/missing")
    @ApiErrors(ErrorCode.NOT_FOUND)
    fun missing(): Nothing = throw NotFoundException()

    @GetMapping("/conflict")
    @ApiErrors(ErrorCode.CONFLICT, ErrorCode.DAY_ALREADY_PLANNED)
    fun conflict(): Nothing = throw ConflictException()

    @GetMapping("/day-planned")
    @ApiErrors(ErrorCode.CONFLICT, ErrorCode.DAY_ALREADY_PLANNED)
    fun dayPlanned(): Nothing = throw ConflictException(ErrorCode.DAY_ALREADY_PLANNED)

    @GetMapping("/failure")
    fun failure(): Nothing = throw IllegalStateException(FAILURE_MESSAGE)

    companion object {
        /** An exception message full of internal details that must never reach a response. */
        const val FAILURE_MESSAGE = "SELECT secret FROM households failed on db.internal:5432 in /srv/app/Probe.kt"
    }
}

data class ProbeItem(val id: Uuid)

data class ProbeMe(val userId: Uuid, val householdId: Uuid, val sessionId: Uuid)

data class ProbeDays(val from: LocalDate)

/** A body shaped like the contract's types: one field of each kind the wire format defines. */
data class ProbeBody(
    val id: Uuid,
    val createdAt: Instant,
    val day: LocalDate,
    val time: LocalTime,
    val category: Category,
    val unit: MeasurementUnit,
    val isShared: Boolean,
    val note: String?,
    val count: Int,
    val tags: List<String>,
)
