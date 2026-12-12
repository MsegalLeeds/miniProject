import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.security.MessageDigest
import com.password4j.Password

const val MAX_VARCHAR_LENGTH = 30

object CredentialsTable : IntIdTable() {
    val username = varchar("username", MAX_VARCHAR_LENGTH).uniqueIndex()
    val hashedPassword = varchar("hashedPassword", 255)
}

fun addUser(cred: UserPasswordCredential) {
    transaction (CredentialsDatabase.db){
        CredentialsTable.insert {
            it[username] = cred.name
            it[hashedPassword] = Password.hash(cred.password).addRandomSalt(8).withScrypt().result()
        }
    }
}

fun checkUser(cred: UserPasswordCredential): Boolean = transaction(CredentialsDatabase.db) {
    val row = CredentialsTable.selectAll()
        .where { CredentialsTable.username eq cred.name }
        .singleOrNull() ?: return@transaction false
    Password.check(cred.password, row[CredentialsTable.hashedPassword]).withScrypt()
}
