package com.prekogdevs.csuporka.backend.probe

import com.prekogdevs.csuporka.backend.common.error.ErrorCatalog
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient

/** The exact problem body the backend sends for [code], with only the contract's five fields. */
fun problemJson(code: ErrorCode, fieldErrors: String = "[]"): String {
    val entry = ErrorCatalog.entry(code)
    return """{"status":${entry.status.value()},"code":"$code","title":"${entry.title}",""" +
        """"detail":"${entry.detail}","fieldErrors":$fieldErrors}"""
}

/** Checks status, content type and the exact problem body. */
fun RestTestClient.ResponseSpec.expectProblem(code: ErrorCode, fieldErrors: String = "[]") {
    expectStatus().isEqualTo(ErrorCatalog.entry(code).status.value())
    expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
    expectBody().json(problemJson(code, fieldErrors), JsonCompareMode.STRICT)
}
