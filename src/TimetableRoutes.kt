import io.ktor.server.application.*
import io.ktor.server.pebble.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.DayOfWeek
//extra
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter



// harding

data class Lectures(val lecTitle: String, val lecName: String, val time: String, val room: String, val day: DayOfWeek)

val lectures = listOf(
    Lectures("Software Engineering", "James Smith", "12:00-14:00", "Chemistry LT A (2.15)", DayOfWeek.MONDAY),
    Lectures("Theoret Found of Comp Sci II", "Michael Buxton", "09:00-11:00", "Worsley Medical LT (7.35)", DayOfWeek.FRIDAY),
    Lectures("Web Development", "Sarah Patel", "14:00-15:00", "Roger Stevens LT 20 (10.20)", DayOfWeek.WEDNESDAY),
    Lectures("Databases", "Tom Hughes", "09:00-10:00", "Bragg LT 1 (1.08)", DayOfWeek.WEDNESDAY),
    Lectures("Algorithms II", "Emma Clarke", "11:00-12:00", "Chemistry LT B (2.16)", DayOfWeek.WEDNESDAY),
    Lectures("Computer Architecture", "David Lee", "10:00-12:00", "Roger Stevens LT 14 (10.14)", DayOfWeek.TUESDAY),
    Lectures("User Interfaces", "Laura Green", "13:00-14:00", "Bragg LT 2 (1.09)", DayOfWeek.THURSDAY)
)




fun Route.timetableRoutes() {
    get("/timetable") {
        val today = LocalDate.now(ZoneId.of("Europe/London")).format(DateTimeFormatter.ofPattern("EEEE d MMMM"))
        val currentDay = LocalDate.now(ZoneId.of("Europe/London")).dayOfWeek
        val sortDay = lectures.filter { it.day == currentDay }.sortedBy { it.time }
        call.respondTemplate("timetable/lectures.peb", mapOf("today" to today, "lectures" to sortDay))
    }
}
        // routes here





