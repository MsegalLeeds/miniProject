import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.sessions.*
import io.ktor.server.response.respondRedirect
import kotlinx.serialization.Serializable
import io.ktor.util.hex

const val KEYS_FILENAME = "session_keys.txt"

@Serializable
data class UserSession(val username: String, val count: Int)

/** Line 1 of the file is the encryption key, line 2 is the signing key (both hex). */
fun readKeys(filename: String): Pair<ByteArray, ByteArray> {
    val (encryptKey, signKey) = java.io.File(filename).readLines()
    return hex(encryptKey) to hex(signKey)
}

fun Application.configureAuthentication() {
    val (encryptKey, signKey) = readKeys(KEYS_FILENAME) // uses readKeys function to store the 2 keys needed to create a session
    install(Sessions) {
        cookie<UserSession>("user_session") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 60*10 // sets cookie session for 10 mins 
            transform(SessionTransportTransformerEncrypt(encryptKey, signKey)) // encrypts the cookie so user cannot read and edit
        }
    }

    install(Authentication) {
        form("auth-form") {
            userParamName = "username"
            passwordParamName = "password"
            validate { credentials ->
                if (checkUser(credentials)) UserIdPrincipal(credentials.name) else null // checks entered credentials against DB and returns null if not the same
            }
            challenge {
                call.respondRedirect("/login?error=true") // if null then challenge is used and error is set as true
            }
    }

        session<UserSession>("auth-session") {
            validate { session -> session } // validates the cookie equals the expected cookie therefore session is valid
            challenge {
                call.respondRedirect("/login") // if session not valid then user prompted to log in
            }
        }
}
}