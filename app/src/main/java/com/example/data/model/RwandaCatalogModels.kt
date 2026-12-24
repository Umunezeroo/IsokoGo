package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

data class RwandaCity(
    val id: String,
    val name: String,
    val province: String,
    @param:StringRes val provinceRes: Int,
    val tagline: String,
    @param:StringRes val taglineRes: Int,
    val baseDeliveryFeeRwf: Long,
    val avgEtaMinutes: Int,
    val sectors: List<String>
)

enum class StoreCategory(
    val label: String,
    @param:StringRes val labelRes: Int
) {
    ALL("All Stores", R.string.cat_all),
    FARM_DIRECT("Farm Direct", R.string.cat_farm_direct),
    FRESH_PRODUCE("Fresh Markets", R.string.cat_fresh_produce),
    SUPERMARKET("Supermarkets", R.string.cat_supermarket),
    BAKERY_DAIRY("Dairy & Bakery", R.string.cat_bakery_dairy),
    BUTCHERY_FISH("Fish & Meat", R.string.cat_butchery_fish),
    PANTRY("Pantry & Grains", R.string.cat_pantry)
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
    @param:StringRes val taglineRes: Int,
    val openHours: String,
    @param:DrawableRes val bannerDrawable: Int,
    val verifiedLocal: Boolean = true,
    val verificationTier: String = "Market Verified",
    @param:StringRes val verificationTierRes: Int = R.string.tier_market_verified,
    val onTimeRatePercent: Int = 97
)

data class GroceryProduct(
    val id: String,
    val storeId: String,
    val name: String,
    @param:StringRes val nameRes: Int,
    val localName: String,
    val unit: String,
    @param:StringRes val unitRes: Int,
    val priceRwf: Long,
    val category: StoreCategory,
    val description: String,
    val organic: Boolean = false,
    val badgeText: String? = null,
    val stockCount: Int = 18,
    val farmerSource: String? = null,
    @param:StringRes val farmerSourceRes: Int? = null,
    val rescueDiscountPercent: Int? = null,
    val originalPriceRwf: Long? = null,
    val rescueReason: String? = null,
    @param:StringRes val rescueReasonRes: Int? = null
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
    @param:StringRes val stapleNameRes: Int,
    val localName: String,
    val unit: String,
    @param:StringRes val unitRes: Int,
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
    val optimizationNote: String?,
    @param:StringRes val optimizationNoteRes: Int? = null,
    val optimizationNoteArg: String? = null
)

enum class DeliveryMode(
    val title: String,
    val subtitle: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int
) {
    EXPRESS(
        "Express Moto",
        "Direct solo trip to your door",
        R.string.delivery_express_title,
        R.string.delivery_express_subtitle
    ),
    GROUPED(
        "Grouped Route",
        "Paired with nearby sector orders • Save 500 RWF",
        R.string.delivery_grouped_title,
        R.string.delivery_grouped_subtitle
    );

    companion object {
        fun fromRaw(raw: String): DeliveryMode =
            entries.firstOrNull { it.name == raw } ?: EXPRESS
    }
}

enum class PaymentMethod(
    val title: String,
    val subtitle: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int
) {
    MTN_MOMO(
        "MTN MoMo",
        "Pay via *182# mobile money prompt",
        R.string.pay_mtn_title,
        R.string.pay_mtn_subtitle
    ),
    AIRTEL_MONEY(
        "Airtel Money",
        "Pay instantly with Airtel Money",
        R.string.pay_airtel_title,
        R.string.pay_airtel_subtitle
    ),
    CARD_ON_DELIVERY(
        "Card on Delivery",
        "Tap Visa/Mastercard at your door",
        R.string.pay_card_title,
        R.string.pay_card_subtitle
    ),
    CASH_ON_DELIVERY(
        "Cash on Delivery",
        "Pay RWF cash to your moto rider",
        R.string.pay_cash_title,
        R.string.pay_cash_subtitle
    );

    companion object {
        fun fromRaw(raw: String): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: MTN_MOMO
    }
}

enum class OrderStatus(
    val label: String,
    val stepIndex: Int,
    @param:StringRes val labelRes: Int
) {
    PLACED("Order Placed", 0, R.string.status_placed),
    PACKING("Packing at Store", 1, R.string.status_packing),
    ON_THE_WAY("Rider En Route", 2, R.string.status_on_the_way),
    DELIVERED("Delivered", 3, R.string.status_delivered),
    CANCELLED("Cancelled", -1, R.string.status_cancelled);

    val isTerminal: Boolean
        get() = this == DELIVERED || this == CANCELLED

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PLACED
    }
}
