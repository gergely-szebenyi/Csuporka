package com.prekogdevs.csuporka.mobile.domain.result

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import kotlin.test.Test
import com.prekogdevs.csuporka.contract.error.FieldErrorCode as ContractFieldErrorCode

class FieldErrorMappingTest {

    @Test
    fun toDomain_mapsEveryCodeToTheOneWithTheSameName() {
        ContractFieldErrorCode.entries.forEach { code ->
            val error = FieldErrorDto(field = "name", code = code, min = null, max = null).toDomain()

            assertThat(error.code.name).isEqualTo(code.name)
        }
    }

    @Test
    fun toDomain_keepsTheFieldAndItsLimits() {
        val dto = FieldErrorDto(
            field = "ingredients[2].name",
            code = ContractFieldErrorCode.TOO_LONG,
            min = 1,
            max = 80,
        )

        assertThat(dto.toDomain()).isEqualTo(
            FieldError(
                field = "ingredients[2].name",
                code = FieldErrorCode.TOO_LONG,
                min = 1,
                max = 80,
            ),
        )
    }
}
