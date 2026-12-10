/**
 * Routes for the alerts feature: room changes and other notices.
 */

import io.ktor.server.pebble.respondTemplate
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respondRedirect
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Column names for data/alerts.csv. */
val ALERT_COLUMNS = listOf("id", "module", "lectureTime", "oldRoom", "newRoom", "postedAt")

/** The CSV file alerts are read from and saved to. */
val ALERTS_STORE = CsvStore("data/alerts.csv", ALERT_COLUMNS)

/** Returns [alerts] sorted so the most recently posted comes first. */
fun newestFirst(alerts: List<Map<String, String>>) =
    alerts.sortedByDescending { it["postedAt"] }

/**
 * Alerts routes:
 * - GET /alerts lists every alert in [store]
 * - GET /alerts/new shows the form for posting a room change
 * - POST /alerts saves a new alert and redirects to the list
 */
fun Route.alertsRoutes(store: CsvStore = ALERTS_STORE) {
    get("/alerts") {
        val alerts = newestFirst(store.readAll())
        call.respondTemplate("alerts/list.peb", mapOf("alerts" to alerts))
    }
    get("/alerts/new") {
        call.respondTemplate("alerts/form.peb", emptyMap())
    }
    post("/alerts") {
        // 1. Read what was typed into the form
        val form = call.receiveParameters()
        val module = form["module"]
        val lectureTime = form["lectureTime"]
        val oldRoom = form["oldRoom"]
        val newRoom = form["newRoom"]

        // 2. If anything is missing or blank, show the form again with an error
        if (module.isNullOrBlank() || lectureTime.isNullOrBlank() ||
            oldRoom.isNullOrBlank() || newRoom.isNullOrBlank()) {
            call.respondTemplate("alerts/form.peb", mapOf("error" to "Please fill in every field."))
            return@post
        }

        // 3. Work out the values the form doesn't give us
        val id = (store.readAll().size + 1).toString()
        val postedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))

        // 4. Save the new alert
        store.append(
            mapOf(
                "id" to id,
                "module" to module,
                "lectureTime" to lectureTime.replace("T", " "),
                "oldRoom" to oldRoom,
                "newRoom" to newRoom,
                "postedAt" to postedAt,
            )
        )

        // 5. Go back to the list, which now includes the new alert
        call.respondRedirect("/alerts")
    }
}