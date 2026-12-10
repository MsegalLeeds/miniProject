/**
 * Tests for the shared parts of the app (home page, layout).
 * Put tests for your feature in its own file, e.g. test/RoomBookingTest.kt.
 */

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication

@Suppress("Unused")
class ApplicationTest : FreeSpec({
    "GET / returns the home page" {
        testApplication {
            configure()
            val response = client.get("/")
            response.status shouldBe HttpStatusCode.OK
            response.headers["Content-Type"]?.shouldContain("text/html")
            response.bodyAsText() shouldContain "UniLeeds+"
        }
    }

    "Every feature on the home page has a working link" {
        testApplication {
            configure()
            for (feature in FEATURES) {
                client.get(feature.path).status shouldBe HttpStatusCode.OK
            }
        }
    }
})
