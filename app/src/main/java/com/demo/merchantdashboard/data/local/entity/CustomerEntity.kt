package com.demo.merchantdashboard.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val shortName: String,
    val upiIdMasked: String,
    val phoneNumber: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
