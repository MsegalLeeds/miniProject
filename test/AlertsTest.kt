/**
 * Tests for the alerts feature (AlertsRoutes.kt).
 * Each test uses its own temporary CSV file, so the real data/alerts.csv
 * is never touched.
 */

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import java.io.File
import java.nio.file.Files

@Suppress("Unused")
class AlertsTest : FreeSpec({
    /** Makes an empty alerts store backed by a fresh temporary file. */
    fun tempStore(): CsvStore {
        val dir = Files.createTempDirectory("alerts").toFile()
        return CsvStore(File(dir, "alerts.csv").path, ALERT_COLUMNS)
    }

    "POST /alerts saves a new alert and redirects to the list" {
        val store = tempStore()

        testApplication {
            // Run just the alerts routes, using the temporary store
            application {
                configureTemplates()
                routing { alertsRoutes(store) }
            }

            // Send the form, exactly as the browser would
            val response = client.post("/alerts") {
                setBody(
                    FormDataContent(
                        Parameters.build {
                            append("module", "COMP2850")
                            append("lectureTime", "2026-12-14T10:00")
                            append("oldRoom", "Bragg 2.05")
                            append("newRoom", "Roger Stevens LT 20")
                        }
                    )
                )
            }

            // The app should redirect back to the list...
            response.status shouldBe HttpStatusCode.Found
            response.headers["Location"] shouldBe "/alerts"

            // ...and the alert should be saved, with the T replaced by a space
            val saved = store.readAll().single()
            saved["module"] shouldBe "COMP2850"
            saved["lectureTime"] shouldBe "2026-12-14 10:00"
            saved["newRoom"] shouldBe "Roger Stevens LT 20"
        }
    }
})