package com.example.data.model

import androidx.annotation.DrawableRes

data class RwandaCity(
    val id: String,
    val name: String,
    val province: String,
    val tagline: String,
    val baseDeliveryFeeRwf: Long,
    val avgEtaMinutes: Int,
    val sectors: List<String>
)

enum class StoreCategory(val label: String) {
    ALL("All Stores"),
    FARM_DIRECT("Farm Direct"),
    FRESH_PRODUCE("Fresh Markets"),
    SUPERMARKET("Supermarkets"),
    BAKERY_DAIRY("Dairy & Bakery"),
    BUTCHERY_FISH("Fish & Meat"),
    PANTRY("Pantry & Grains")
}

data class LocalStore(
    val id: String,
    val name: String,
    val cityId: String,
    val cityName: String,
    val sector: String,
    val category: StoreCategory,
    val rating: Double,
    val reviewCount: Int,
    val etaMinutes: Int,
    val deliveryFeeRwf: Long,
    val minOrderRwf: Long,
    val tagline: String,
    val openHours: String,
    @DrawableRes val bannerDrawable: Int,
    val verifiedLocal: Boolean = true,
    val verificationTier: String = "Market Verified",
    val onTimeRatePercent: Int = 97
)

data class GroceryProduct(
    val id: String,
    val storeId: String,
    val name: String,
    val localName: String,
    val unit: String,
    val priceRwf: Long,
    val category: StoreCategory,
    val description: String,
    val organic: Boolean = false,
    val badgeText: String? = null,
    val stockCount: Int = 18,
    val farmerSource: String? = null,
    val rescueDiscountPercent: Int? = null,
    val originalPriceRwf: Long? = null,
    val rescueReason: String? = null
) {
    val isRescueDeal: Boolean get() = rescueDiscountPercent != null && originalPriceRwf != null
}

data class CartLine(
    val product: GroceryProduct,
    val quantity: Int
) {
    val lineTotalRwf: Long get() = product.priceRwf * quantity
}

data class PriceOffer(
    val store: LocalStore,
    val product: GroceryProduct,
    val availableStock: Int
)

data class PriceComparisonGroup(
    val stapleName: String,
    val localName: String,
    val unit: String,
    val offers: List<PriceOffer>,
    val lowestPriceRwf: Long,
    val highestPriceRwf: Long
) {
    val maxSavingsRwf: Long get() = (highestPriceRwf - lowestPriceRwf).coerceAtLeast(0L)
}

data class DeliveryQuote(
    val mode: DeliveryMode,
    val baseFeeRwf: Long,
    val netFeeRwf: Long,
    val discountRwf: Long,
    val etaMinutes: Int,
    val optimizationNote: String?
)

enum class DeliveryMode(val title: String, val subtitle: String) {
    EXPRESS("Express Moto", "Direct solo trip to your door"),
    GROUPED("Grouped Route", "Paired with nearby sector orders • Save 500 RWF");

    companion object {
        fun fromRaw(raw: String): DeliveryMode =
            entries.firstOrNull { it.name == raw } ?: EXPRESS
    }
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    MTN_MOMO("MTN MoMo", "Pay via *182# mobile money prompt"),
    AIRTEL_MONEY("Airtel Money", "Pay instantly with Airtel Money"),
    CARD_ON_DELIVERY("Card on Delivery", "Tap Visa/Mastercard at your door"),
    CASH_ON_DELIVERY("Cash on Delivery", "Pay RWF cash to your moto rider");

    companion object {
        fun fromRaw(raw: String): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: MTN_MOMO
    }
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    PLACED("Order Placed", 0),
    PACKING("Packing at Store", 1),
    ON_THE_WAY("Rider En Route", 2),
    DELIVERED("Delivered", 3),
    CANCELLED("Cancelled", -1);

    val isTerminal: Boolean
        get() = this == DELIVERED || this == CANCELLED

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PLACED
    }
}
