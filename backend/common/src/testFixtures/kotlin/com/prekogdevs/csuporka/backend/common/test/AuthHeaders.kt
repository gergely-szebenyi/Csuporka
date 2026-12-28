package com.prekogdevs.csuporka.backend.common.test

import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.client.RestTestClient

/** Sends [token] as `Authorization: Bearer <token>`. */
fun <S : RestTestClient.RequestHeadersSpec<S>> S.bearer(token: String): S =
    header(HttpHeaders.AUTHORIZATION, "Bearer $token")
