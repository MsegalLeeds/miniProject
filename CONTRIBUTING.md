# How we work

## Team roles

Everyone builds one feature. On top of that, each person has one shared job.

| Role | Person | What it means |
|---|---|---|
| Setup lead | | Keeps the project skeleton, shared layout and `CsvStore` working. First port of call if the build breaks. |
| Design / wiki lead | | Keeps personas, user stories and wireframes on the wiki up to date. |
| Quality lead | | Owns the README and the definition of done; checks pull requests against it. |
| Organiser | | Runs the weekly meeting, writes the notes on the wiki, keeps the task board up to date. |

## Branches

- **Never commit straight to `main`.**
- Make a branch for each piece of work, named after what it does:
  `feature/room-booking`, `fix/home-page-links`, `docs/readme-run-steps`.
- Keep branches short-lived. Merge, then delete the branch.

```bash
git checkout main
git pull
git checkout -b feature/room-booking
# ...work, commit little and often...
git push -u origin feature/room-booking
```

## Pull requests

1. Open a pull request into `main` when your work meets the
   [definition of done](docs/DEFINITION_OF_DONE.md).
2. Ask **someone else** to review it. You can't approve your own.
3. The reviewer runs it locally, checks the tests pass, and either approves or
   leaves comments.
4. Once approved, merge it and delete the branch.

## Tasks

Use GitHub Issues (and the Projects board) for tasks and bugs, not `TODO`
comments in the code. Link your pull request to its issue by writing
`Closes #12` in the description.

## Commits

Commit little and often with a message that says what changed:
`Add booking form template`, not `stuff` or `fix`. The contribution graph is
looked at, so steady commits from everyone are better than one big push at the
end.

## Adding a feature

1. **Routes:** create `src/<Feature>Routes.kt` with a `fun Route.<feature>Routes()`
   and register it in `src/Routing.kt` (one line).
2. **Templates:** put them in `resources/templates/<feature>/` and start each one
   with `{% extends "base.peb" %}`.
3. **Data:** use `CsvStore("data/<feature>.csv", listOf(...columns...))`.
4. **Home page:** add one `FeatureLink(...)` line to `src/Features.kt`.
5. **Tests:** add `test/<Feature>Test.kt` covering your routes (GET the page,
   POST the form, check the data was saved).

A minimal example:

```kotlin
// src/RoomBookingRoutes.kt
/** Routes for booking study rooms. */

import io.ktor.http.Parameters
import io.ktor.server.pebble.respondTemplate
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respondRedirect
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post

private val bookings = CsvStore("data/bookings.csv", listOf("room", "name", "time"))

/** GET /rooms shows the form and existing bookings; POST /rooms saves a booking. */
fun Route.roomBookingRoutes() {
    get("/rooms") {
        call.respondTemplate("rooms/form.peb", mapOf("bookings" to bookings.readAll()))
    }
    post("/rooms") {
        val form: Parameters = call.receiveParameters()
        bookings.append(
            mapOf(
                "room" to (form["room"] ?: ""),
                "name" to (form["name"] ?: ""),
                "time" to (form["time"] ?: ""),
            )
        )
        call.respondRedirect("/rooms")
    }
}
```
