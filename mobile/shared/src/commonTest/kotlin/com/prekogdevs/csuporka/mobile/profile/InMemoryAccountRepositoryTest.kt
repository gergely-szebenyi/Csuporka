package com.prekogdevs.csuporka.mobile.profile

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.prekogdevs.csuporka.mobile.domain.household.Household
import com.prekogdevs.csuporka.mobile.domain.household.HouseholdInfo
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class InMemoryAccountRepositoryTest {

    private val repository = InMemoryAccountRepository()

    private suspend fun info(): HouseholdInfo = (repository.getHousehold() as Result.Success).data

    @Test
    fun creating_keepsTheHouseholdAndNamesIt() = runTest {
        val id = info().household.id
        assertThat(repository.getInviteCode()).isEqualTo(Result.Error(DataError.NotFound))
        assertThat(repository.createHousehold("Teszt család")).isEqualTo(Result.Success(Unit))
        assertThat(info().household).isEqualTo(Household.Shared(id, "Teszt család"))
        assertThat(repository.getInviteCode()).isInstanceOf<Result.Success<InviteCode>>()
        assertThat(repository.createHousehold("Másik")).isEqualTo(Result.Error(DataError.Conflict))
        assertThat(info().household).isEqualTo(Household.Shared(id, "Teszt család"))
    }

    @Test
    fun joining_addsTheUserToTheMembers_andOnlyOnce() = runTest {
        val invited = (repository.getInvitedHousehold(InviteCode("abc123")) as Result.Success).data
        assertThat(repository.join(InviteCode("abc123"))).isEqualTo(Result.Success(Unit))
        assertThat((info().household as Household.Shared).name).isEqualTo(invited.name)
        assertThat(info().members.map { it.name to it.isCurrentUser })
            .isEqualTo(listOf("Teszt Elek" to true, "Teszt Anna" to false, "Teszt Márk" to false))
        assertThat(repository.join(InviteCode("abc123"))).isEqualTo(Result.Error(DataError.Conflict))
    }

    @Test
    fun profile_hasTheNameOfTheMember() = runTest {
        val profile = (repository.getProfile() as Result.Success).data
        assertThat(profile.name).isEqualTo(info().members.single().name)
        assertThat(profile.email).isEqualTo("teszt.elek@example.com")
    }

    @Test
    fun deletingTheAccount_startsAgain() = runTest {
        repository.createHousehold("Teszt család")
        assertThat(repository.deleteAccount()).isEqualTo(Result.Success(Unit))
        assertThat(info().household).isInstanceOf<Household.Personal>()
    }
}
