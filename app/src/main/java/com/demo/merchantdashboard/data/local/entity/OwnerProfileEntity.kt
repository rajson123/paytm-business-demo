package com.demo.merchantdashboard.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "owner_profile")
data class OwnerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val ownerName: String,
    val businessName: String,
    val shopAddress: String,
    val mobileNumber: String,
    val cashbackAmount: Double = 200.0,
    val bankSettlementName: String = "DEMO BANK",
    val bankAccountLast4: String = "7857",
    val defaultCounterName: String = "DEMO_POS"
)
