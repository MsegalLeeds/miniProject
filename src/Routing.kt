    /**
     * Top-level routing. Shared pages live here; each feature keeps its own
     * routes in its own file and is registered below.
     */

    import io.ktor.server.application.Application
    import io.ktor.server.pebble.respondTemplate
    import io.ktor.server.routing.Route
    import io.ktor.server.routing.get
    import io.ktor.server.routing.routing

    /** Registers the home page and every feature's routes. */
    fun Application.configureRouting() {
        routing {
            homeRoutes()
            alertsRoutes()

            // Register each feature's routes here, one line per feature, e.g.
            // roomBookingRoutes()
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
