package com.example.data.auth

/**
 * Local credential verifier for Nicole's personal Advent Calendar gift.
 *
 * SECURITY NOTICE:
 * Because this is an offline personal gift application with no external backend,
 * credentials are verified locally on-device. Hardcoded credentials inside an APK
 * are NOT secure against APK decompilation or reverse-engineering inspection.
 * Credentials are never transmitted to any external server.
 */
object LocalAuthVerifier {
    private const val EXPECTED_USERNAME = "Nicole Ganda"
    private const val EXPECTED_PASSWORD = "Ang Ganda Ko Talaga"

    fun verify(username: String, password: String): Boolean {
        return username == EXPECTED_USERNAME && password == EXPECTED_PASSWORD
    }
}
