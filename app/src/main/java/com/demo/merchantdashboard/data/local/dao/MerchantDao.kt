package com.demo.merchantdashboard.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import kotlinx.coroutines.flow.Flow

@Dao
interface MerchantDao {

    @Query("SELECT * FROM owner_profile WHERE id = 1")
    fun observeOwnerProfile(): Flow<OwnerProfileEntity?>

    @Query("SELECT * FROM owner_profile WHERE id = 1")
    suspend fun getOwnerProfileOnce(): OwnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnerProfile(profile: OwnerProfileEntity)

    @Transaction
    @Query("SELECT * FROM payments ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllPaymentsWithDisputes(): Flow<List<PaymentWithDisputes>>

    @Transaction
    @Query("SELECT * FROM payments WHERE id = :paymentId")
    fun observePaymentWithDisputes(paymentId: Long): Flow<PaymentWithDisputes?>

    @Query("SELECT * FROM payments ORDER BY createdAtMillis DESC, id DESC")
    suspend fun getAllPaymentsOnce(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Transaction
    @Query("SELECT * FROM disputes ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllDisputesWithPayment(): Flow<List<DisputeWithPayment>>

    @Transaction
    @Query("SELECT * FROM disputes WHERE id = :disputeId")
    fun observeDisputeWithPayment(disputeId: Long): Flow<DisputeWithPayment?>

    @Query("SELECT * FROM disputes ORDER BY createdAtMillis DESC, id DESC")
    suspend fun getAllDisputesOnce(): List<DisputeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDispute(dispute: DisputeEntity): Long

    @Update
    suspend fun updateDispute(dispute: DisputeEntity)

    @Delete
    suspend fun deleteDispute(dispute: DisputeEntity)

    @Query("DELETE FROM disputes WHERE id = :disputeId")
    suspend fun deleteDisputeById(disputeId: Long)

    @Query("SELECT * FROM customers ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY createdAtMillis DESC, id DESC")
    suspend fun getAllCustomersOnce(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteCustomerById(customerId: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAllCustomers()

    @Query("DELETE FROM disputes")
    suspend fun deleteAllDisputes()

    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()

    @Query("DELETE FROM owner_profile")
    suspend fun deleteOwnerProfile()

    @Transaction
    suspend fun replaceAllData(
        profile: OwnerProfileEntity?,
        payments: List<PaymentEntity>,
        disputes: List<DisputeEntity>,
        customers: List<CustomerEntity> = emptyList()
    ) {
        deleteAllDisputes()
        deleteAllPayments()
        deleteAllCustomers()
        deleteOwnerProfile()
        if (profile != null) {
            upsertOwnerProfile(profile)
        }
        customers.forEach { insertCustomer(it) }
        payments.forEach { insertPayment(it) }
        disputes.forEach { insertDispute(it) }
    }
}
