package com.demo.merchantdashboard.data.backup

import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val profile: OwnerProfileEntity?,
    val payments: List<PaymentEntity>,
    val disputes: List<DisputeEntity>,
    val customers: List<CustomerEntity> = emptyList()
)

object BackupManager {

    private const val FORMAT_VERSION = 2

    fun exportToJson(
        profile: OwnerProfileEntity?,
        payments: List<PaymentEntity>,
        disputes: List<DisputeEntity>,
        customers: List<CustomerEntity> = emptyList()
    ): String {
        val root = JSONObject()
        root.put("formatVersion", FORMAT_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())
        root.put("appMarker", "PAYTM_BUSINESS_EDUCATIONAL_DEMO")

        if (profile != null) {
            val pObj = JSONObject().apply {
                put("id", profile.id)
                put("ownerName", profile.ownerName)
                put("businessName", profile.businessName)
                put("shopAddress", profile.shopAddress)
                put("mobileNumber", profile.mobileNumber)
                put("cashbackAmount", profile.cashbackAmount)
                put("bankSettlementName", profile.bankSettlementName)
                put("bankAccountLast4", profile.bankAccountLast4)
                put("defaultCounterName", profile.defaultCounterName)
            }
            root.put("profile", pObj)
        }

        val customersArr = JSONArray()
        customers.forEach { c ->
            customersArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("fullName", c.fullName)
                    put("shortName", c.shortName)
                    put("upiIdMasked", c.upiIdMasked)
                    put("phoneNumber", c.phoneNumber)
                    put("notes", c.notes)
                    put("createdAtMillis", c.createdAtMillis)
                }
            )
        }
        root.put("customers", customersArr)

        val paymentsArr = JSONArray()
        payments.forEach { p ->
            paymentsArr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("customerName", p.customerName)
                    put("paymentAmount", p.paymentAmount)
                    put("settledAmount", p.settledAmount)
                    put("dateText", p.dateText)
                    put("timeText", p.timeText)
                    put("dateGroupLabel", p.dateGroupLabel)
                    put("paymentMethod", p.paymentMethod)
                    put("paymentAppLabel", p.paymentAppLabel)
                    put("upiIdMasked", p.upiIdMasked)
                    put("orderId", p.orderId)
                    put("transactionId", p.transactionId)
                    put("rrn", p.rrn)
                    put("counterName", p.counterName)
                    put("settlementDate", p.settlementDate)
                    put("settlementReference", p.settlementReference)
                    put("settledVia", p.settledVia)
                    put("comment", p.comment)
                    put("responseCode", p.responseCode)
                    put("status", p.status)
                    put("createdAtMillis", p.createdAtMillis)
                }
            )
        }
        root.put("payments", paymentsArr)

        val disputesArr = JSONArray()
        disputes.forEach { d ->
            disputesArr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("paymentId", d.paymentId)
                    put("customerName", d.customerName)
                    put("customerFullName", d.customerFullName)
                    put("disputeAmount", d.disputeAmount)
                    put("disputeDate", d.disputeDate)
                    put("disputeTime", d.disputeTime)
                    put("paymentDate", d.paymentDate)
                    put("disputeIdCode", d.disputeIdCode)
                    put("transactionIdRef", d.transactionIdRef)
                    put("dueDate", d.dueDate)
                    put("dueDateDisplay", d.dueDateDisplay)
                    put("status", d.status)
                    put("comment", d.comment)
                    put("invoiceFileName", d.invoiceFileName ?: JSONObject.NULL)
                    put("createdAtMillis", d.createdAtMillis)
                }
            )
        }
        root.put("disputes", disputesArr)

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): BackupPayload {
        val root = JSONObject(jsonString)
        val profile = if (root.has("profile") && !root.isNull("profile")) {
            val pObj = root.getJSONObject("profile")
            OwnerProfileEntity(
                id = pObj.optInt("id", 1),
                ownerName = pObj.optString("ownerName", ""),
                businessName = pObj.optString("businessName", ""),
                shopAddress = pObj.optString("shopAddress", ""),
                mobileNumber = pObj.optString("mobileNumber", ""),
                cashbackAmount = pObj.optDouble("cashbackAmount", 0.0),
                bankSettlementName = pObj.optString("bankSettlementName", "DEMO BANK"),
                bankAccountLast4 = pObj.optString("bankAccountLast4", "0000"),
                defaultCounterName = pObj.optString("defaultCounterName", "DEMO_POS")
            )
        } else null

        val customers = mutableListOf<CustomerEntity>()
        val cArr = root.optJSONArray("customers") ?: JSONArray()
        for (i in 0 until cArr.length()) {
            val o = cArr.getJSONObject(i)
            customers.add(
                CustomerEntity(
                    id = o.optLong("id", 0L),
                    fullName = o.optString("fullName", "Demo Customer"),
                    shortName = o.optString("shortName", o.optString("fullName", "Demo Customer")),
                    upiIdMasked = o.optString("upiIdMasked", "demo@upi"),
                    phoneNumber = o.optString("phoneNumber", "9800000000"),
                    notes = o.optString("notes", ""),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }

        val payments = mutableListOf<PaymentEntity>()
        val pArr = root.optJSONArray("payments") ?: JSONArray()
        for (i in 0 until pArr.length()) {
            val o = pArr.getJSONObject(i)
            payments.add(
                PaymentEntity(
                    id = o.getLong("id"),
                    customerName = o.getString("customerName"),
                    paymentAmount = o.getDouble("paymentAmount"),
                    settledAmount = o.getDouble("settledAmount"),
                    dateText = o.getString("dateText"),
                    timeText = o.getString("timeText"),
                    dateGroupLabel = o.optString("dateGroupLabel", o.getString("dateText")),
                    paymentMethod = o.getString("paymentMethod"),
                    paymentAppLabel = o.optString("paymentAppLabel", "Demo UPI App"),
                    upiIdMasked = o.optString("upiIdMasked", ""),
                    orderId = o.optString("orderId", ""),
                    transactionId = o.optString("transactionId", ""),
                    rrn = o.optString("rrn", ""),
                    counterName = o.optString("counterName", "DEMO_POS"),
                    settlementDate = o.optString("settlementDate", ""),
                    settlementReference = o.optString("settlementReference", ""),
                    settledVia = o.optString("settledVia", "Demo Settlement"),
                    comment = o.optString("comment", ""),
                    responseCode = o.optString("responseCode", "01"),
                    status = o.optString("status", "Settled"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }

        val disputes = mutableListOf<DisputeEntity>()
        val dArr = root.optJSONArray("disputes") ?: JSONArray()
        for (i in 0 until dArr.length()) {
            val o = dArr.getJSONObject(i)
            val inv = if (o.isNull("invoiceFileName")) null else o.optString("invoiceFileName")
            disputes.add(
                DisputeEntity(
                    id = o.getLong("id"),
                    paymentId = o.getLong("paymentId"),
                    customerName = o.getString("customerName"),
                    customerFullName = o.optString("customerFullName", o.getString("customerName")),
                    disputeAmount = o.getDouble("disputeAmount"),
                    disputeDate = o.getString("disputeDate"),
                    disputeTime = o.optString("disputeTime", "11:23 am"),
                    paymentDate = o.optString("paymentDate", ""),
                    disputeIdCode = o.optString("disputeIdCode", ""),
                    transactionIdRef = o.optString("transactionIdRef", ""),
                    dueDate = o.optString("dueDate", ""),
                    dueDateDisplay = o.optString("dueDateDisplay", ""),
                    status = o.optString("status", "New Dispute"),
                    comment = o.optString("comment", ""),
                    invoiceFileName = inv,
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }

        return BackupPayload(
            profile = profile,
            payments = payments,
            disputes = disputes,
            customers = customers
        )
    }
}
