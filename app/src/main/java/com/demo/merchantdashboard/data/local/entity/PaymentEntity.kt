package com.demo.merchantdashboard.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val paymentAmount: Double,
    val settledAmount: Double,
    val dateText: String,
    val timeText: String,
    val dateGroupLabel: String,
    val paymentMethod: String,
    val paymentAppLabel: String,
    val upiIdMasked: String,
    val orderId: String,
    val transactionId: String,
    val rrn: String,
    val counterName: String,
    val settlementDate: String,
    val settlementReference: String,
    val settledVia: String,
    val comment: String,
    val responseCode: String,
    val status: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
