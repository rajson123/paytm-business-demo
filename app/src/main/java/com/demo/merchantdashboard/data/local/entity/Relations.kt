package com.demo.merchantdashboard.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PaymentWithDisputes(
    @Embedded val payment: PaymentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "paymentId"
    )
    val disputes: List<DisputeEntity>
)

data class DisputeWithPayment(
    @Embedded val dispute: DisputeEntity,
    @Relation(
        parentColumn = "paymentId",
        entityColumn = "id"
    )
    val payment: PaymentEntity?
)
