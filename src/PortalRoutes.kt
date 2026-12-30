import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.response.respondText
import io.ktor.server.pebble.respondTemplate

data class Service(val name: String, val url:String)
 
val minerva=Service("Minerva","https://minerva.leeds.ac.uk")
val studentServices=Service("Student Services","https://studentservices.leeds.ac.uk")
val leedsUniversityUnion=Service("Leeds University Union","https://www.luu.ac.uk")
val gradescope=Service("Gradescope","https://www.gradescope.com/login")
val outlook=Service("Outlook","https://outlook.office.com/mail")
val library=Service("Library","https://library.leeds.ac.uk")
val myCareer=Service("MyCareer","https://mycareer.leeds.ac.uk")
val itSupport=Service("IT Support","https://it.leeds.ac.uk")

val serviceList: List<Service> = listOf(
    minerva,
    studentServices,
    leedsUniversityUnion,
    gradescope,
    outlook,
    library,
    myCareer,
    itSupport,
)

fun Route.portalRoutes(){
    get("/portal"){
        call.respondTemplate("portal/portal.peb",mapOf("services" to serviceList))
    }

}
