package com.ballabotond.wearosfinances.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val initialBalance: Double = 0.0,
    val color: Long = 0xFF4CAF50, // Default green color
    val createdAt: Long = System.currentTimeMillis(),
    val isMainAccount: Boolean = false
)
