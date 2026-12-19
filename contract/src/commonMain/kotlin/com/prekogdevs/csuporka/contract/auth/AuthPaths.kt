package com.prekogdevs.csuporka.contract.auth

/**
 * The paths of the auth endpoints. The KDoc of each path states its method, its body and its
 * success status; the backend's mapping must match it.
 */
public object AuthPaths {
    /** `POST`, public. Body: [SignInRequestDto]. 200: [TokenPairDto]. */
    public const val SIGN_IN: String = "/api/auth/sign-in"

    /** `POST`, public. Body: [RefreshRequestDto]. 200: [TokenPairDto]. */
    public const val REFRESH: String = "/api/auth/refresh"

    /** `POST`, no body. Ends the session named by the access token. 204. */
    public const val LOGOUT: String = "/api/auth/logout"
}
