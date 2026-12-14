package tn.transportitn.app.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import tn.transportitn.app.domain.models.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val displayName: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long,
    val role: String = "CLIENT"
)

fun UserEntity.toUser(): User = User(email = email, displayName = displayName, role = role)
