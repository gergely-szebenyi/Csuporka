package com.prekogdevs.csuporka.backend.identity.api

import com.prekogdevs.csuporka.backend.common.security.CurrentUser
import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.service.ProfileService
import com.prekogdevs.csuporka.contract.profile.ProfileDto
import com.prekogdevs.csuporka.contract.profile.ProfilePaths
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/** The profile endpoint of the contract's [ProfilePaths]. */
@RestController
class ProfileController(
    private val profiles: ProfileService,
) {

    @GetMapping(ProfilePaths.PROFILE)
    fun profile(@AuthenticationPrincipal currentUser: CurrentUser): ProfileDto =
        profiles.profileOf(currentUser.userId).toProfileDto()

    private fun User.toProfileDto() = ProfileDto(name = name, email = email, provider = provider)
}
