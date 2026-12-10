/**
 * Pebble template setup. Templates live in resources/templates.
 */

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.pebble.Pebble
import io.pebbletemplates.pebble.loader.ClasspathLoader

/** Installs Pebble so routes can call respondTemplate("name.peb", model). */
fun Application.configureTemplates() {
    install(Pebble) {
        loader(ClasspathLoader().apply {
            prefix = "templates"
        })
    }
}
