package com.prekogdevs.csuporka.contract.profile

/**
 * The path of the profile endpoint. Its KDoc states the method, the body and the success status;
 * the backend's mapping must match it.
 */
public object ProfilePaths {
    /** `GET`, no body. The signed-in user's own profile. 200: [ProfileDto]. */
    public const val PROFILE: String = "/api/profile"
}
