package com.prekogdevs.csuporka.mobile.profile

import com.prekogdevs.csuporka.mobile.domain.household.HouseholdInfo
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.household.InvitedHousehold
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result

/** The longest name of a household (`openspec/specs/contract/domain-household/spec.md`). */
internal const val HOUSEHOLD_NAME_MAX_LENGTH = 50

/** The user's household. No function throws; every failure is a [DataError]. */
internal interface HouseholdRepository {

    suspend fun getHousehold(): Result<HouseholdInfo, DataError>

    /** Makes the user's personal household a shared one called [name]. Its data stays in it. */
    suspend fun createHousehold(name: String): EmptyResult<DataError>

    /** The code that others join the user's shared household with. */
    suspend fun getInviteCode(): Result<InviteCode, DataError>

    /** The household that [code] invites to, or [DataError.NotFound] when there is no such invite. */
    suspend fun getInvitedHousehold(code: InviteCode): Result<InvitedHousehold, DataError>

    /** Moves the user and their household's data into the household that [code] invites to. */
    suspend fun join(code: InviteCode): EmptyResult<DataError>
}
