/**
 * Tests for the alerts feature (AlertsRoutes.kt).
 * Each test uses its own temporary CSV file, so the real data/alerts.csv
 * is never touched.
 */

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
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

    "A blank field shows the error and saves nothing" {
        val store = tempStore()

        testApplication {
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
                            append("newRoom", "")
                        }
                    )
                )
            }

            // The form should come back with the error message...
            response.status shouldBe HttpStatusCode.OK
            response.bodyAsText() shouldContain "Please fill in every field"

            // ...and nothing should be saved
            store.readAll().shouldBeEmpty()
        }
    }

    "GET /alerts shows the newest alert first" {
        val store = tempStore()
        // Older alert added first, so the file is oldest-first
        store.append(mapOf("id" to "1", "module" to "COMP2870", "lectureTime" to "2026-12-14 13:00",
            "oldRoom" to "Bragg LT 1", "newRoom" to "Clarendon SR 1.06", "postedAt" to "2026-12-10 09:00"))
        store.append(mapOf("id" to "2", "module" to "COMP2850", "lectureTime" to "2026-12-14 10:00",
            "oldRoom" to "Bragg 2.05", "newRoom" to "Roger Stevens LT 20", "postedAt" to "2026-12-10 17:00"))

        testApplication {
            application {
                configureTemplates()
                routing { alertsRoutes(store) }
            }

            val body = client.get("/alerts").bodyAsText()

            // The newer alert (COMP2850) should appear before the older one (COMP2870)
            (body.indexOf("COMP2850") < body.indexOf("COMP2870")) shouldBe true
        }
    }

    "GET /alerts with no alerts says there are no room changes" {
        val store = tempStore()

        testApplication {
            application {
                configureTemplates()
                routing { alertsRoutes(store) }
            }

            // An empty store should show the "no room changes" message
            val response = client.get("/alerts")
            response.status shouldBe HttpStatusCode.OK
            response.bodyAsText() shouldContain "There are no room changes"
        }
    }
})