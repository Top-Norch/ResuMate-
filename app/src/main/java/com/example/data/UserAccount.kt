package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "user_accounts")
@JsonClass(generateAdapter = true)
data class UserAccount(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val email: String,
    val professionalTitle: String = "",
    val avatarInitials: String = ""
)
