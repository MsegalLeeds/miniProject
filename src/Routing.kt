import io.ktor.server.application.Application
import io.ktor.server.application.log
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.UserPasswordCredential
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.pebble.respondTemplate
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respondRedirect
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.sessions.*
import io.ktor.server.util.getOrFail

// configures the application routing
fun Application.configureRouting() {
    routing {
        homeRoutes()
        authRoutes()
        authenticate("auth-session") { // everything in here needs a logged-in session
            alertsRoutes()
        }
    }
}

/**
 * GET / shows the home page: the latest alert (if any) and a card for
 * every feature in [FEATURES].
 */
fun Route.homeRoutes() {
    get("/") {
        val latestAlert = newestFirst(ALERTS_STORE.readAll()).firstOrNull()
        val model = mutableMapOf<String, Any>("features" to FEATURES)
        if (latestAlert != null) {
            model["latestAlert"] = latestAlert
        }
        call.respondTemplate("home.peb", model)
    }
}

/**
 * Registration, login and logout, plus the private page that needs a
 * logged-in session.
 */
fun Route.authRoutes() {
    get("/register") { call.registrationPage() }
    post("/register") { call.registerUser() }
    get("/login") { call.loginPage() }
    authenticate("auth-form") { // runs authentication.kt -> auth-form which checks details against DB
        post("/login") { call.login() } // then allows user to log in
    }
    authenticate("auth-session") {
        get("/private") { call.privatePage() }
        get("/logout") { call.logout() }
    }
}

suspend fun RoutingCall.registrationPage() {
    respondTemplate("register.peb", model = emptyMap()) // loads the registration pebble page
}

suspend fun RoutingCall.registerUser() {
    val credentials = getCredentials() // gets username and password from the submitted form
    val result = runCatching {  // runCatching catches any errors that come from function below
        addUser(credentials) // attempts to add params to DB, addUser function checks for requirements
    }
    if (result.isSuccess) { // if no errors thrown
        application.log.info("User ${credentials.name} registered") // prints to terminal
        respondRedirect("/") // brings user back to homepage to show registration has been approved
    }
    else {
        val error = result.exceptionOrNull()?.message ?: "" // creates error message
        respondTemplate("register.peb", model = mapOf("error" to error)) // prints error message onto webpage
    }
}

suspend fun RoutingCall.getCredentials(): UserPasswordCredential {
    val formParams = receiveParameters() // uses built in ktor function to extract body from post request
    val username = formParams.getOrFail("username") // extracts username, getorfail means it only succeeds if it exists
    val password = formParams.getOrFail("password") // extracts password
    return UserPasswordCredential(username, password)
}


suspend fun RoutingCall.loginPage() {
    val error = if (request.queryParameters["error"] != null) "Invalid username or password" else "" // creates error message
    respondTemplate("login.peb", model = mapOf("error" to error)) // prints error message onto webpage
}


suspend fun RoutingCall.login() {
    val username = principal<UserIdPrincipal>()?.name ?: return respondRedirect("/login") // get username from UserIdPrincipal
    application.log.info("User $username logged in") // prints login message to terminal
    sessions.set(UserSession(username, 1)) // creates the session for the user
    respondRedirect("/private")
}

suspend fun RoutingCall.privatePage() {
    respondTemplate("privatePage.peb", model = emptyMap()) // loads private page
}


suspend fun RoutingCall.logout() {
    sessions.clear<UserSession>() // clears user session if log out button is pressed
    respondRedirect("/") // returns user to home page
}
