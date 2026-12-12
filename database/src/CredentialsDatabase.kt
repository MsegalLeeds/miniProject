import org.jetbrains.exposed.v1.jdbc.Database


object CredentialsDatabase {
    const val URL = "jdbc:h2:./credentials"
    const val DRIVER = "org.h2.Driver"

    val db by lazy {
        Database.connect(URL, DRIVER)
    }
}