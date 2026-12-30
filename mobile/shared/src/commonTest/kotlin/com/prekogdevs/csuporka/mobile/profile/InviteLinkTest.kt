package com.prekogdevs.csuporka.mobile.profile

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import kotlin.test.Test

class InviteLinkTest {

    @Test
    fun theTextOfAnInvite_isReadBack() {
        assertThat(InviteCode("abc123").toQrText()).isEqualTo("csuporka://invite/abc123")
        assertThat(inviteCodeOf(" csuporka://invite/abc123\n")).isEqualTo(InviteCode("abc123"))
    }

    @Test
    fun otherTexts_areNoInvites() {
        listOf("", "abc123", "https://example.com", "csuporka://invite/", "csuporka://recipe/abc123").forEach {
            assertThat(inviteCodeOf(it), it).isNull()
        }
    }
}
