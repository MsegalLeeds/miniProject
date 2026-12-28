import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


object CredentialsDatabase { // basic creation of DB 
    const val URL = "jdbc:h2:./credentials"
    const val DRIVER = "org.h2.Driver"

    val db by lazy {
        Database.connect(URL, DRIVER).also {
            transaction(it) {SchemaUtils.create(CredentialsTable)}
        }
    }
}