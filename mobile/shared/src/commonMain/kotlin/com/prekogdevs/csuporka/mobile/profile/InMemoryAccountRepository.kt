package com.prekogdevs.csuporka.mobile.profile

import com.prekogdevs.csuporka.mobile.domain.household.Household
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdId
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdInfo
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdMember
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.household.InvitedHousehold
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.user.Profile
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlin.uuid.Uuid

/**
 * Stands in for the backend so that the profile can be tried: the user starts on their own, any
 * invite leads to the same sample household, and a deleted account starts again. It does not move
 * recipes. `app-household-connect` replaces it with the real repositories and deletes it.
 */
internal class InMemoryAccountRepository : ProfileRepository, HouseholdRepository {

    private val profile = Profile("Teszt Elek", "teszt.elek@example.com", SignInProvider.GOOGLE)
    private val user = HouseholdMember(profile.name, isCurrentUser = true)
    private val invited = InvitedHousehold("Teszt család", listOf(HouseholdMember("Teszt Anna"), HouseholdMember("Teszt Márk")))
    private var info = onTheirOwn()

    override suspend fun getProfile(): Result<Profile, DataError> = Result.Success(profile)

    override suspend fun deleteAccount(): EmptyResult<DataError> {
        info = onTheirOwn()
        return Result.Success(Unit)
    }

    override suspend fun getHousehold(): Result<HouseholdInfo, DataError> = Result.Success(info)

    override suspend fun createHousehold(name: String): EmptyResult<DataError> {
        if (info.household is Household.Shared) return Result.Error(DataError.Conflict)
        info = info.copy(household = Household.Shared(info.household.id, name))
        return Result.Success(Unit)
    }

    override suspend fun getInviteCode(): Result<InviteCode, DataError> = when (info.household) {
        is Household.Personal -> Result.Error(DataError.NotFound)
        is Household.Shared -> Result.Success(InviteCode(info.household.id.value.toString()))
    }

    override suspend fun getInvitedHousehold(code: InviteCode): Result<InvitedHousehold, DataError> =
        Result.Success(invited)

    override suspend fun join(code: InviteCode): EmptyResult<DataError> {
        if (info.household is Household.Shared) return Result.Error(DataError.Conflict)
        info = HouseholdInfo(
            household = Household.Shared(HouseholdId(Uuid.random()), invited.name),
            members = listOf(user) + invited.members,
        )
        return Result.Success(Unit)
    }

    private fun onTheirOwn() = HouseholdInfo(Household.Personal(HouseholdId(Uuid.random())), listOf(user))
}
