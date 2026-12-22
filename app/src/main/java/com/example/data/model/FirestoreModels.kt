package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val city: String = "",
    val sector: String = "",
    val streetLandmark: String = "",
    val phoneNumber: String = "",
    val deliveryNote: String? = null,
    val primaryAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun formattedLine(): String = "$sector, $streetLandmark, $city"

    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "label" to label.trim(),
            "city" to city.trim(),
            "sector" to sector.trim(),
            "streetLandmark" to streetLandmark.trim(),
            "phoneNumber" to phoneNumber.trim(),
            "deliveryNote" to deliveryNote?.trim()?.takeIf { it.isNotEmpty() },
            "primaryAddress" to primaryAddress,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class GroceryOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val storeId: String = "",
    val storeName: String = "",
    val city: String = "",
    val deliveryAddressText: String = "",
    val recipientPhone: String = "",
    val paymentMethod: String = PaymentMethod.MTN_MOMO.name,
    val deliveryMode: String = DeliveryMode.EXPRESS.name,
    val status: String = OrderStatus.PLACED.name,
    val subtotalRwf: Long = 0L,
    val deliveryFeeRwf: Long = 0L,
    val deliveryDiscountRwf: Long = 0L,
    val totalRwf: Long = 0L,
    val itemCount: Long = 1L,
    val itemsSummary: List<String> = emptyList(),
    val riderName: String = "",
    val etaMinutes: Long = 35L,
    val deliveryNote: String? = null,
    val ratingStars: Long? = null,
    val reviewComment: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: OrderStatus get() = OrderStatus.fromRaw(status)
    val parsedPayment: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val parsedDeliveryMode: DeliveryMode get() = DeliveryMode.fromRaw(deliveryMode)

    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "orderNumber" to orderNumber.trim(),
            "storeId" to storeId.trim(),
            "storeName" to storeName.trim(),
            "city" to city.trim(),
            "deliveryAddressText" to deliveryAddressText.trim(),
            "recipientPhone" to recipientPhone.trim(),
            "paymentMethod" to paymentMethod,
            "deliveryMode" to deliveryMode,
            "status" to OrderStatus.PLACED.name,
            "subtotalRwf" to subtotalRwf,
            "deliveryFeeRwf" to deliveryFeeRwf,
            "deliveryDiscountRwf" to deliveryDiscountRwf,
            "totalRwf" to (subtotalRwf + deliveryFeeRwf),
            "itemCount" to itemCount,
            "itemsSummary" to itemsSummary,
            "riderName" to riderName.trim(),
            "etaMinutes" to etaMinutes,
            "deliveryNote" to deliveryNote?.trim()?.takeIf { it.isNotEmpty() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
