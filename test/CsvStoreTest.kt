/**
 * Tests for the shared CSV storage helper.
 */

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow
import java.io.File
import java.nio.file.Files

@Suppress("Unused")
class CsvStoreTest : FreeSpec({
    /** Makes a store backed by a fresh file in a temporary folder. */
    fun newStore(): CsvStore {
        val dir = Files.createTempDirectory("csvstore").toFile()
        return CsvStore(File(dir, "data/test.csv").path, listOf("id", "name", "note"))
    }

    "readAll on a missing file returns no records" {
        newStore().readAll().shouldBeEmpty()
    }

    "append then readAll returns the record" {
        val store = newStore()
        store.append(mapOf("id" to "1", "name" to "Bragg 2.05", "note" to "lab"))
        store.readAll() shouldBe listOf(mapOf("id" to "1", "name" to "Bragg 2.05", "note" to "lab"))
    }

    "missing columns are stored as empty strings" {
        val store = newStore()
        store.append(mapOf("id" to "1"))
        store.readAll().single() shouldBe mapOf("id" to "1", "name" to "", "note" to "")
    }

    "values with commas, quotes and line breaks survive a round trip" {
        val store = newStore()
        val awkward = "Hello, \"world\"\nsecond line"
        store.append(mapOf("id" to "1", "name" to "x", "note" to awkward))
        store.readAll().single()["note"] shouldBe awkward
    }

    "append works on a hand-written file with no line break at the end" {
        val dir = Files.createTempDirectory("csvstore").toFile()
        val file = File(dir, "test.csv")
        file.writeText("id,name,note\n1,a,first")
        val store = CsvStore(file.path, listOf("id", "name", "note"))
        store.append(mapOf("id" to "2", "name" to "b", "note" to "second"))
        store.readAll().map { it["name"] } shouldBe listOf("a", "b")
    }

    "find returns only matching records" {
        val store = newStore()
        store.append(mapOf("id" to "1", "name" to "a"))
        store.append(mapOf("id" to "2", "name" to "b"))
        store.find { it["name"] == "b" }.map { it["id"] } shouldBe listOf("2")
    }

    "writeAll replaces the contents" {
        val store = newStore()
        store.append(mapOf("id" to "1", "name" to "old"))
        store.writeAll(listOf(mapOf("id" to "2", "name" to "new")))
        store.readAll().map { it["name"] } shouldBe listOf("new")
    }

    "an unknown column is rejected" {
        shouldThrow<IllegalArgumentException> {
            newStore().append(mapOf("nmae" to "typo"))
        }
    }
})
