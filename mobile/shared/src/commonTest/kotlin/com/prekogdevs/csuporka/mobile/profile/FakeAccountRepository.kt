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
import kotlinx.coroutines.CompletableDeferred

/** Answers with the results it is given. While [hold] is set, each call waits for it. */
internal class FakeAccountRepository : ProfileRepository, HouseholdRepository {

    var profile: Result<Profile, DataError> = Result.Success(testProfile)
    var household: Result<HouseholdInfo, DataError> = Result.Success(personalHousehold)
    var inviteCode: Result<InviteCode, DataError> = Result.Success(InviteCode("abc123"))
    var invited: Result<InvitedHousehold, DataError> = Result.Success(invitedHousehold)
    var change: EmptyResult<DataError> = Result.Success(Unit)
    var hold: CompletableDeferred<Unit>? = null

    var deletions = 0
        private set
    val created = mutableListOf<String>()
    val looked = mutableListOf<InviteCode>()
    val joined = mutableListOf<InviteCode>()

    override suspend fun getProfile() = answer(profile)

    override suspend fun deleteAccount(): EmptyResult<DataError> {
        deletions++
        return answer(change)
    }

    override suspend fun getHousehold() = answer(household)

    override suspend fun createHousehold(name: String): EmptyResult<DataError> {
        created += name
        return answer(change)
    }

    override suspend fun getInviteCode() = answer(inviteCode)

    override suspend fun getInvitedHousehold(code: InviteCode): Result<InvitedHousehold, DataError> {
        looked += code
        return answer(invited)
    }

    override suspend fun join(code: InviteCode): EmptyResult<DataError> {
        joined += code
        return answer(change)
    }

    private suspend fun <T> answer(result: T): T {
        hold?.await()
        return result
    }
}

private val householdId = HouseholdId(Uuid.parse("00000000-0000-0000-0000-000000000001"))
private val user = HouseholdMember("Teszt Elek", isCurrentUser = true)
internal val testProfile = Profile("Teszt Elek", "teszt.elek@example.com", SignInProvider.GOOGLE)
internal val personalHousehold = HouseholdInfo(Household.Personal(householdId), listOf(user))
internal val sharedHousehold = HouseholdInfo(
    Household.Shared(householdId, "Teszt család"),
    listOf(user, HouseholdMember("Teszt Anna"), HouseholdMember("Teszt Márk")),
)
internal val invitedHousehold = InvitedHousehold("Teszt család", listOf(HouseholdMember("Teszt Anna"), HouseholdMember("Teszt Márk")))
