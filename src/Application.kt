/**
 * Entry point for the UniLeeds replacement web app.
 *
 * Ktor reads resources/application.yaml, which tells it to call [module]
 * to set up the app.
 */

import io.ktor.server.application.Application

/** Sets up templates, authentication and routes. Called by Ktor when the server starts. */
fun Application.module() {
    configureTemplates()
    configureAuthentication()
    configureRouting()
}

/** Starts the Netty server using the settings in application.yaml. */
fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}
