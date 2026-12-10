import io.ktor.server.pebble.respondTemplate
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/**
 * Routes for the alerts feature: room changes and other notices.
 */
fun Route.alertsRoutes() {
    get("/alerts") {call.respondTemplate("alerts/list.peb", emptyMap())}
}