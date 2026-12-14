import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.security.MessageDigest
import com.password4j.Password
import io.ktor.server.auth.UserPasswordCredential

const val MAX_VARCHAR_LENGTH = 30

object CredentialsTable : IntIdTable() { // creates the credentials table with username and password
    val username = varchar("username", MAX_VARCHAR_LENGTH).uniqueIndex() 
    val hashedPassword = varchar("hashedPassword", 255)
}

fun addUser(cred: UserPasswordCredential) {

    require(Regex("[A-Za-z0-9_]{4,30}").matches(cred.name)) { // puts requirements in place for username
        "Username must be 4–30 letters, digits or underscores"
    }
    require(cred.password.length >= 8 && cred.password.none { it.isWhitespace() }) {  // puts requirements in place for password
    "Password must be at least 8 characters with no spaces"
    }

    transaction (CredentialsDatabase.db){

        val taken = CredentialsTable.selectAll().where { CredentialsTable.username eq cred.name }.count() > 0 // selects all current users with the same username
        require(taken == false) { "That username is already taken" } // ensures that each username is unique


        CredentialsTable.insert { // inserts credentials into database but hashes the password
            it[username] = cred.name
            it[hashedPassword] = Password.hash(cred.password).addRandomSalt(8).withScrypt().result
        } 
    }
}

fun checkUser(cred: UserPasswordCredential): Boolean = transaction(CredentialsDatabase.db) {
    val row = CredentialsTable.selectAll()
        .where { CredentialsTable.username eq cred.name } // selects row where username matches
        .singleOrNull() ?: return@transaction false // checks if 1 or exists or not, if not then return false
    Password.check(cred.password, row[CredentialsTable.hashedPassword]).withScrypt() // checks stored hash vs newly generated hash
}
