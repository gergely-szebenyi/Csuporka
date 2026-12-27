package com.prekogdevs.csuporka.mobile.domain.result

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

class ResultTest {

    private data object TestError : DomainError

    private val success: Result<Int, TestError> = Result.Success(2)
    private val error: Result<Int, TestError> = Result.Error(TestError)

    @Test
    fun map_transformsTheDataOfASuccess() {
        assertThat(success.map { it * 10 }).isEqualTo(Result.Success(20))
    }

    @Test
    fun map_passesAnErrorThroughWithoutCallingTheTransform() {
        val calls = mutableListOf<Int>()

        val mapped = error.map { calls.add(it); it * 10 }

        assertThat(mapped).isEqualTo(Result.Error(TestError))
        assertThat(calls).isEmpty()
    }

    @Test
    fun onSuccess_runsForASuccessAndReturnsTheSameResult() {
        val seen = mutableListOf<Int>()

        val returned = success.onSuccess { seen.add(it) }

        assertThat(seen).containsExactly(2)
        assertThat(returned).isSameInstanceAs(success)
    }

    @Test
    fun onSuccess_doesNotRunForAnErrorAndReturnsTheSameResult() {
        val seen = mutableListOf<Int>()

        val returned = error.onSuccess { seen.add(it) }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(error)
    }

    @Test
    fun onFailure_runsForAnErrorAndReturnsTheSameResult() {
        val seen = mutableListOf<TestError>()

        val returned = error.onFailure { seen.add(it) }

        assertThat(seen).containsExactly(TestError)
        assertThat(returned).isSameInstanceAs(error)
    }

    @Test
    fun onFailure_doesNotRunForASuccessAndReturnsTheSameResult() {
        val seen = mutableListOf<TestError>()

        val returned = success.onFailure { seen.add(it) }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(success)
    }

    @Test
    fun asEmptyResult_turnsASuccessIntoASuccessWithUnit() {
        assertThat(success.asEmptyResult()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun asEmptyResult_keepsTheError() {
        assertThat(error.asEmptyResult()).isEqualTo(Result.Error(TestError))
    }
}
