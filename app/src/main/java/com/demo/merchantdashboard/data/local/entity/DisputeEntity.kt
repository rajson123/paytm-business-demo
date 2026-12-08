package com.demo.merchantdashboard.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "disputes",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["paymentId"])]
)
data class DisputeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val paymentId: Long,
    val customerName: String,
    val customerFullName: String,
    val disputeAmount: Double,
    val disputeDate: String,
    val disputeTime: String,
    val paymentDate: String,
    val disputeIdCode: String,
    val transactionIdRef: String,
    val dueDate: String,
    val dueDateDisplay: String,
    val status: String,
    val comment: String,
    val invoiceFileName: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
