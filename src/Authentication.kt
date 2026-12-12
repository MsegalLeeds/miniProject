import io.ktor.server.application.*
import io.ktor.server.auth.Authentication
const val KEYS_FILENAME = "session_keys.txt"

data class UserSession(val username: String, val count: Int)

fun Application.configureAuthentication() {
    install(Sessions) {
        cookie<UserSession>("user_session") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 60
            cookie.httpOnly = true
        }
    }

    install(Authentication) {
        form("auth-form") {
            userParamName = "username"
            passwordParamName = "password"
            validate { credentials ->
                if (checkUser(credentials)) UserIdPrincipal(credentials.name) else null
            }
            challenge {
                // Indicate how to respond to failure here
                // (e.g., redisplay form but add an error message)
                call.respondRedirect("/login?error=true")
            }
    }
}

    session<UserSession>("auth-session") {
        validate { session -> session }
        challenge {
            call.respondRedirect("/login")
        }
    }
}