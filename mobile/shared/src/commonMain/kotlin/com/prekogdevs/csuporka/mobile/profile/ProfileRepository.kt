package com.prekogdevs.csuporka.mobile.profile

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.user.Profile

/** The signed-in user's account. No function throws; every failure is a [DataError]. */
internal interface ProfileRepository {

    suspend fun getProfile(): Result<Profile, DataError>

    /** Deletes the account for good, and with the household's last member the household's data too. */
    suspend fun deleteAccount(): EmptyResult<DataError>
}
