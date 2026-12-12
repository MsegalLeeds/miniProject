/**
 * Top-level routing. Shared pages live here; each feature keeps its own
 * routes in its own file and is registered below.
 */

import io.ktor.server.application.Application
import io.ktor.server.application.log               // application.log
import io.ktor.server.auth.UserPasswordCredential   // from ktor-server-auth
import io.ktor.server.auth.authenticate             // authenticate() { }
import io.ktor.server.pebble.respondTemplate
import io.ktor.server.request.receiveParameters     // reading form data
import io.ktor.server.response.respondRedirect
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.util.getOrFail                // formParams.getOrFail()

/** Registers the home page and every feature's routes. */
fun Application.configureRouting() {
    routing {
        get("/") { call.homePage() }
        get("/register") { call.registrationPage() }
        post("/register") { call.registerUser() }
        get("/login") { call.loginPage() }
        authenticate("auth-form") {
            post("/login") { call.login() }
        }
        authenticate("auth-session") {
            get("/private") { call.privatePage() }
            get("/logout") { call.logout() }
        }
    }
}

suspend fun RoutingCall.homePage() {
    respondTemplate("home.peb", model = mapOf("users" to CredentialsTable.size))
}

suspend fun RoutingCall.registrationPage() {
    respondTemplate("register.peb", model = emptyMap())
}

suspend fun RoutingCall.registerUser() {
    val credentials = getCredentials()
    val result = runCatching {
        addUser(credentials)
    }
    if (result.isSuccess) {
        application.log.info("User ${credentials.name} registered")
        respondRedirect("/")
    }
    else {
        val error = result.exceptionOrNull()?.message ?: ""
        respondTemplate("register.peb", model = mapOf("error" to error))
    }
}

suspend fun RoutingCall.getCredentials(): UserPasswordCredential {
    val formParams = receiveParameters()
    val username = formParams.getOrFail("username")
    val password = formParams.getOrFail("password")
    return UserPasswordCredential(username, password)
}


suspend fun RoutingCall.loginPage() {
    respondTemplate("login.peb", model = emptyMap())
}


suspend fun ApplicationCall.login() {
    val username = principal<UserIdPrincipal>()?.name.toString()
    application.log.info("User $username logged in")
    sessions.set(UserSession(username, 1))
    respondRedirect("/private")
}

suspend fun RoutingCall.private() {
    respondTemplate("private.peb", model = emptyMap())
}


suspend fun RoutingCall.logout() {
    sessions.clear<UserSession>()
    respondRedirect("/")
}

/** GET / shows the home page with a card for every feature in [FEATURES]. */
// fun Route.homeRoutes() {
//     get("/") {
//         call.respondTemplate("home.peb", mapOf("features" to FEATURES))
//     }
// }
