package com.example.data.catalog

import com.example.R
import com.example.data.model.DeliveryMode
import com.example.data.model.DeliveryQuote
import com.example.data.model.GroceryProduct
import com.example.data.model.LocalStore
import com.example.data.model.PriceComparisonGroup
import com.example.data.model.PriceOffer
import com.example.data.model.RwandaCity
import com.example.data.model.StoreCategory
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max

object RwandaGroceryCatalog {

    val cities: List<RwandaCity> = listOf(
        RwandaCity(
            id = "kigali",
            name = "Kigali",
            province = "Kigali City",
            tagline = "Kimironko, Kacyiru, Nyamirambo & Kicukiro doorstep delivery",
            baseDeliveryFeeRwf = 1500L,
            avgEtaMinutes = 35,
            sectors = listOf("Kimironko", "Kacyiru", "Remera", "Kiyovu", "Nyamirambo", "Kicukiro", "Kanombe", "Gacuriro")
        ),
        RwandaCity(
            id = "huye",
            name = "Huye",
            province = "Southern Province",
            tagline = "Fresh market baskets from Ngoma & Tumba farms",
            baseDeliveryFeeRwf = 1000L,
            avgEtaMinutes = 30,
            sectors = listOf("Ngoma", "Tumba", "Mukura", "Mbazi", "Ruhashya")
        ),
        RwandaCity(
            id = "musanze",
            name = "Musanze",
            province = "Northern Province",
            tagline = "Volcano-soil potatoes, dairy & fresh greens",
            baseDeliveryFeeRwf = 1000L,
            avgEtaMinutes = 28,
            sectors = listOf("Muhoza", "Cyuve", "Kinigi", "Kimonyi", "Busogo")
        ),
        RwandaCity(
            id = "rubavu",
            name = "Rubavu",
            province = "Western Province",
            tagline = "Lake Kivu tilapia, sambaza & lakeside produce",
            baseDeliveryFeeRwf = 1200L,
            avgEtaMinutes = 32,
            sectors = listOf("Gisenyi", "Rugerero", "Nyamyumba", "Rubavu", "Kanama")
        ),
        RwandaCity(
            id = "muhanga",
            name = "Muhanga",
            province = "Southern Province",
            tagline = "Nyamabuye central market & local co-op staples",
            baseDeliveryFeeRwf = 1000L,
            avgEtaMinutes = 30,
            sectors = listOf("Nyamabuye", "Shyogwe", "Cyeza", "Kabacuzi")
        ),
        RwandaCity(
            id = "rwamagana",
            name = "Rwamagana",
            province = "Eastern Province",
            tagline = "Ripe mangoes, matoke & Eastern valley harvests",
            baseDeliveryFeeRwf = 1200L,
            avgEtaMinutes = 35,
            sectors = listOf("Kigabiro", "Muhazi", "Mwulire", "Munyiginya")
        ),
        RwandaCity(
            id = "rusizi",
            name = "Rusizi",
            province = "Western Province",
            tagline = "Kamembe market, Kivu honey & fresh spices",
            baseDeliveryFeeRwf = 1200L,
            avgEtaMinutes = 35,
            sectors = listOf("Kamembe", "Gihundwe", "Mururu", "Nkombo")
        ),
        RwandaCity(
            id = "nyagatare",
            name = "Nyagatare",
            province = "Eastern Province",
            tagline = "Fresh Inyange savannah milk, grains & beef cuts",
            baseDeliveryFeeRwf = 1200L,
            avgEtaMinutes = 35,
            sectors = listOf("Nyagatare", "Karangazi", "Mimuri", "Rwimiyaga")
        )
    )

    val stores: List<LocalStore> = listOf(
        // Kigali
        LocalStore(
            id = "kgl_kimironko",
            name = "Kimironko Fresh Market",
            cityId = "kigali",
            cityName = "Kigali",
            sector = "Kimironko",
            category = StoreCategory.FRESH_PRODUCE,
            rating = 4.9,
            reviewCount = 412,
            etaMinutes = 32,
            deliveryFeeRwf = 1500L,
            minOrderRwf = 3000L,
            tagline = "Hand-picked farm produce, ibitoki & organic greens",
            openHours = "06:30 – 20:30",
            bannerDrawable = R.drawable.img_hero_kigali_market,
            verificationTier = "RDB & Market Verified",
            onTimeRatePercent = 98
        ),
        LocalStore(
            id = "kgl_farm_coop",
            name = "Kirehe & Kinigi Farmers Hub",
            cityId = "kigali",
            cityName = "Kigali",
            sector = "Kicukiro",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.9,
            reviewCount = 226,
            etaMinutes = 36,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3000L,
            tagline = "Direct cooperative harvest — zero middlemen, fair farm prices",
            openHours = "06:00 – 19:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 96
        ),
        LocalStore(
            id = "kgl_simba_kimihurura",
            name = "Simba Express Kimihurura",
            cityId = "kigali",
            cityName = "Kigali",
            sector = "Kacyiru",
            category = StoreCategory.SUPERMARKET,
            rating = 4.8,
            reviewCount = 298,
            etaMinutes = 35,
            deliveryFeeRwf = 1800L,
            minOrderRwf = 5000L,
            tagline = "Everyday pantry, Inyange dairy & imported essentials",
            openHours = "07:00 – 22:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Licensed Supermarket",
            onTimeRatePercent = 97
        ),
        LocalStore(
            id = "kgl_kivu_bakery",
            name = "Kivu Roasters & Bakery",
            cityId = "kigali",
            cityName = "Kigali",
            sector = "Kacyiru",
            category = StoreCategory.BAKERY_DAIRY,
            rating = 4.9,
            reviewCount = 184,
            etaMinutes = 25,
            deliveryFeeRwf = 1400L,
            minOrderRwf = 3500L,
            tagline = "Artisan sourdough, Bourbon coffee & Nyungwe honey",
            openHours = "06:00 – 20:00",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Food Safety Certified",
            onTimeRatePercent = 99
        ),
        LocalStore(
            id = "kgl_nyamirambo_butchery",
            name = "Nyamirambo Green & Grill",
            cityId = "kigali",
            cityName = "Kigali",
            sector = "Nyamirambo",
            category = StoreCategory.BUTCHERY_FISH,
            rating = 4.7,
            reviewCount = 165,
            etaMinutes = 38,
            deliveryFeeRwf = 1500L,
            minOrderRwf = 5000L,
            tagline = "Fresh Lake Kivu tilapia, prime beef & sambaza",
            openHours = "07:30 – 21:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Cold-Chain Verified",
            onTimeRatePercent = 95
        ),
        // Huye
        LocalStore(
            id = "hye_central_market",
            name = "Huye Central Market",
            cityId = "huye",
            cityName = "Huye",
            sector = "Ngoma",
            category = StoreCategory.FRESH_PRODUCE,
            rating = 4.8,
            reviewCount = 142,
            etaMinutes = 28,
            deliveryFeeRwf = 1000L,
            minOrderRwf = 2500L,
            tagline = "Southern valley avocados, beans & sweet bananas",
            openHours = "06:30 – 19:30",
            bannerDrawable = R.drawable.img_hero_kigali_market,
            verificationTier = "Market Verified",
            onTimeRatePercent = 97
        ),
        LocalStore(
            id = "hye_tumba_dairy",
            name = "Tumba Farmers & Dairy Co-op",
            cityId = "huye",
            cityName = "Huye",
            sector = "Tumba",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.9,
            reviewCount = 108,
            etaMinutes = 30,
            deliveryFeeRwf = 900L,
            minOrderRwf = 2500L,
            tagline = "Morning ikivuguto, farm-gate potatoes & fresh eggs",
            openHours = "06:30 – 20:00",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 98
        ),
        // Musanze
        LocalStore(
            id = "msz_volcano_harvest",
            name = "Musanze Volcano Farmers Co-op",
            cityId = "musanze",
            cityName = "Musanze",
            sector = "Muhoza",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.9,
            reviewCount = 210,
            etaMinutes = 25,
            deliveryFeeRwf = 1000L,
            minOrderRwf = 3000L,
            tagline = "Direct Kinigi Irish potatoes, carrots & crisp cabbage",
            openHours = "06:30 – 20:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 98
        ),
        LocalStore(
            id = "msz_virunga_dairy",
            name = "Virunga Creamery & Mart",
            cityId = "musanze",
            cityName = "Musanze",
            sector = "Cyuve",
            category = StoreCategory.BAKERY_DAIRY,
            rating = 4.8,
            reviewCount = 118,
            etaMinutes = 30,
            deliveryFeeRwf = 1000L,
            minOrderRwf = 3000L,
            tagline = "Highland milk, farm eggs & market staples",
            openHours = "07:00 – 20:30",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Licensed Store",
            onTimeRatePercent = 96
        ),
        // Rubavu
        LocalStore(
            id = "rbv_gisenyi_market",
            name = "Gisenyi Lakeside Market",
            cityId = "rubavu",
            cityName = "Rubavu",
            sector = "Gisenyi",
            category = StoreCategory.BUTCHERY_FISH,
            rating = 4.8,
            reviewCount = 176,
            etaMinutes = 30,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3500L,
            tagline = "Morning-catch Kivu sambaza, tilapia & coastal greens",
            openHours = "06:30 – 20:00",
            bannerDrawable = R.drawable.img_hero_kigali_market,
            verificationTier = "Market Verified",
            onTimeRatePercent = 97
        ),
        LocalStore(
            id = "rbv_kivu_super",
            name = "Rubavu Promenade Grocer",
            cityId = "rubavu",
            cityName = "Rubavu",
            sector = "Rugerero",
            category = StoreCategory.SUPERMARKET,
            rating = 4.7,
            reviewCount = 94,
            etaMinutes = 34,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3500L,
            tagline = "Pantry staples, chilled drinks & fresh fruit",
            openHours = "07:30 – 21:30",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Licensed Supermarket",
            onTimeRatePercent = 95
        ),
        // Muhanga
        LocalStore(
            id = "mhg_nyamabuye_market",
            name = "Nyamabuye Central Co-op",
            cityId = "muhanga",
            cityName = "Muhanga",
            sector = "Nyamabuye",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.8,
            reviewCount = 87,
            etaMinutes = 28,
            deliveryFeeRwf = 1000L,
            minOrderRwf = 2500L,
            tagline = "Sorghum flour, dried beans, fresh tomatoes & bananas",
            openHours = "06:30 – 19:30",
            bannerDrawable = R.drawable.img_hero_kigali_market,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 96
        ),
        LocalStore(
            id = "mhg_shyogwe_grocer",
            name = "Shyogwe Corner Supermarket",
            cityId = "muhanga",
            cityName = "Muhanga",
            sector = "Shyogwe",
            category = StoreCategory.SUPERMARKET,
            rating = 4.7,
            reviewCount = 63,
            etaMinutes = 32,
            deliveryFeeRwf = 1100L,
            minOrderRwf = 2500L,
            tagline = "Household pantry, Inyange milk & fresh daily produce",
            openHours = "07:00 – 21:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Licensed Store",
            onTimeRatePercent = 95
        ),
        // Rwamagana
        LocalStore(
            id = "rwm_kigabiro_orchard",
            name = "Kigabiro Orchard & Farmers",
            cityId = "rwamagana",
            cityName = "Rwamagana",
            sector = "Kigabiro",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.8,
            reviewCount = 104,
            etaMinutes = 32,
            deliveryFeeRwf = 1100L,
            minOrderRwf = 3000L,
            tagline = "Sweet Eastern pineapples, mangoes & matoke bunches",
            openHours = "06:30 – 20:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 97
        ),
        LocalStore(
            id = "rwm_muhazi_mart",
            name = "Muhazi Lakeside Pantry",
            cityId = "rwamagana",
            cityName = "Rwamagana",
            sector = "Muhazi",
            category = StoreCategory.PANTRY,
            rating = 4.7,
            reviewCount = 71,
            etaMinutes = 35,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3000L,
            tagline = "Grains, cooking oil, farm eggs & fresh bread",
            openHours = "07:00 – 20:30",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Market Verified",
            onTimeRatePercent = 94
        ),
        // Rusizi
        LocalStore(
            id = "rsz_kamembe_market",
            name = "Kamembe Spice & Market",
            cityId = "rusizi",
            cityName = "Rusizi",
            sector = "Kamembe",
            category = StoreCategory.PANTRY,
            rating = 4.7,
            reviewCount = 76,
            etaMinutes = 33,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3000L,
            tagline = "Bugarama rice, wildflower honey & fresh fish",
            openHours = "07:00 – 20:00",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Market Verified",
            onTimeRatePercent = 95
        ),
        LocalStore(
            id = "rsz_bugarama_coop",
            name = "Bugarama Growers Co-op",
            cityId = "rusizi",
            cityName = "Rusizi",
            sector = "Gihundwe",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.9,
            reviewCount = 68,
            etaMinutes = 30,
            deliveryFeeRwf = 1000L,
            minOrderRwf = 3000L,
            tagline = "Direct valley rice, green bananas & passion fruit",
            openHours = "06:30 – 19:30",
            bannerDrawable = R.drawable.img_hero_kigali_market,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 97
        ),
        // Nyagatare
        LocalStore(
            id = "nyg_savannah_dairy",
            name = "Nyagatare Savannah Dairy Co-op",
            cityId = "nyagatare",
            cityName = "Nyagatare",
            sector = "Nyagatare",
            category = StoreCategory.FARM_DIRECT,
            rating = 4.8,
            reviewCount = 92,
            etaMinutes = 32,
            deliveryFeeRwf = 1100L,
            minOrderRwf = 3000L,
            tagline = "Farm-fresh milk, prime beef & savannah grains",
            openHours = "06:30 – 20:30",
            bannerDrawable = R.drawable.img_local_bakery_dairy,
            verificationTier = "Certified Farmer Co-op",
            onTimeRatePercent = 97
        ),
        LocalStore(
            id = "nyg_karangazi_mart",
            name = "Karangazi Town Grocer",
            cityId = "nyagatare",
            cityName = "Nyagatare",
            sector = "Karangazi",
            category = StoreCategory.SUPERMARKET,
            rating = 4.7,
            reviewCount = 54,
            etaMinutes = 35,
            deliveryFeeRwf = 1200L,
            minOrderRwf = 3000L,
            tagline = "Everyday grains, fresh produce & beverages",
            openHours = "07:00 – 21:00",
            bannerDrawable = R.drawable.img_fresh_produce_card,
            verificationTier = "Licensed Store",
            onTimeRatePercent = 95
        )
    )

    private data class ItemTemplate(
        val name: String,
        val localName: String,
        val unit: String,
        val basePriceRwf: Long,
        val category: StoreCategory,
        val farmerSource: String?,
        val organic: Boolean
    )

    private val produceTemplates = listOf(
        ItemTemplate("Ripe Hass Avocados", "Avoka Zihiye", "1 kg (4–5 pcs)", 1800L, StoreCategory.FRESH_PRODUCE, "Kirehe Growers Co-op", true),
        ItemTemplate("Kinigi Irish Potatoes", "Ibirayi bya Kinigi", "5 kg bag", 4200L, StoreCategory.FRESH_PRODUCE, "Musanze Kinigi Farmers Co-op", true),
        ItemTemplate("Green Cooking Bananas", "Ibitoki Byiza", "1 bunch (~3 kg)", 2800L, StoreCategory.FRESH_PRODUCE, "Rwamagana Banana Co-op", true),
        ItemTemplate("Crushed Cassava Leaves", "Isombe Yateguwe", "1 kg pack", 1500L, StoreCategory.FRESH_PRODUCE, "Huye Women's Agro Co-op", true),
        ItemTemplate("Vine Red Tomatoes", "Inyanya Zitukura", "1 kg basket", 1600L, StoreCategory.FRESH_PRODUCE, "Bugesera Valley Farms", true),
        ItemTemplate("Sweet Passion Fruit", "Maracuja", "1 kg net", 2400L, StoreCategory.FRESH_PRODUCE, "Gakenke Fruit Growers", true),
        ItemTemplate("Red Onions", "Ibitunguru Bitukura", "1 kg", 1900L, StoreCategory.FRESH_PRODUCE, "Rubavu Highland Co-op", false),
        ItemTemplate("Akabanga Chili Oil", "Urusenda rwa Akabanga", "100 ml bottle", 2200L, StoreCategory.PANTRY, "Rwanda Chili Producers", false)
    )

    private val dairyBakeryTemplates = listOf(
        ItemTemplate("Inyange Whole Milk", "Amata ya Inyange", "1 L carton", 1400L, StoreCategory.BAKERY_DAIRY, "Nyagatare Dairy Farmers", false),
        ItemTemplate("Traditional Ikivuguto", "Ikivuguto Cyiza", "1 L bottle", 1800L, StoreCategory.BAKERY_DAIRY, "Gishwati Highland Dairy", true),
        ItemTemplate("Free-Range Farm Eggs", "Amagi y'Umwimerere", "Tray of 15", 3200L, StoreCategory.BAKERY_DAIRY, "Tumba Poultry Co-op", true),
        ItemTemplate("Artisan Sourdough Loaf", "Umugati w'Ingano", "650 g loaf", 2800L, StoreCategory.BAKERY_DAIRY, null, false),
        ItemTemplate("Bourbon Lake Kivu Coffee", "Ikawa ya Kivu", "250 g ground", 5500L, StoreCategory.BAKERY_DAIRY, "Lake Kivu Coffee Growers", true),
        ItemTemplate("Nyungwe Forest Honey", "Ubuki bwa Nyungwe", "500 g jar", 4800L, StoreCategory.BAKERY_DAIRY, "Nyungwe Beekeepers Union", true)
    )

    private val pantryTemplates = listOf(
        ItemTemplate("Bugarama Basmati Rice", "Umuceri wa Bugarama", "2 kg bag", 3600L, StoreCategory.PANTRY, "Bugarama Rice Co-op, Rusizi", false),
        ItemTemplate("Red Kidney Beans", "Ibishyimbo Bitukura", "2 kg bag", 2600L, StoreCategory.PANTRY, "Muhanga Bean Growers", false),
        ItemTemplate("Sunflower Cooking Oil", "Amavuta yo Guteka", "1 L bottle", 3100L, StoreCategory.PANTRY, null, false),
        ItemTemplate("Sorghum Flour", "Ifu y'Amasaka", "2 kg pack", 2400L, StoreCategory.PANTRY, "Nyamabuye Grain Millers", false),
        ItemTemplate("Inyange Passion Juice", "Umutobe wa Maracuja", "1 L pack", 1900L, StoreCategory.PANTRY, "Masaka Agro-Processing", false),
        ItemTemplate("Roasted Macadamia Nuts", "Macadamia Zikaranze", "200 g pouch", 3900L, StoreCategory.PANTRY, "Kayonza Nut Growers", true)
    )

    private val fishMeatTemplates = listOf(
        ItemTemplate("Lake Kivu Fresh Tilapia", "Ifi ya Tilapia", "1 kg cleaned", 6500L, StoreCategory.BUTCHERY_FISH, "Kivu Fisher Cooperative", false),
        ItemTemplate("Sun-Dried Kivu Sambaza", "Isambaza za Kivu", "500 g pack", 4200L, StoreCategory.BUTCHERY_FISH, "Rubavu Fisher Women Co-op", false),
        ItemTemplate("Tender Beef Stew Cuts", "Inyama y'Inka", "1 kg fresh", 5800L, StoreCategory.BUTCHERY_FISH, "Eastern Savannah Ranchers", false),
        ItemTemplate("Free-Range Chicken Pieces", "Inyama y'Inkoko", "1 kg pack", 5200L, StoreCategory.BUTCHERY_FISH, "Rwamagana Poultry Farm", false)
    )

    val products: List<GroceryProduct> = buildList {
        stores.forEachIndexed { storeIdx, store ->
            val storeItems = when (store.category) {
                StoreCategory.FARM_DIRECT -> produceTemplates + pantryTemplates.take(3) + dairyBakeryTemplates.take(2)
                StoreCategory.FRESH_PRODUCE -> produceTemplates + pantryTemplates.take(3)
                StoreCategory.BAKERY_DAIRY -> dairyBakeryTemplates + produceTemplates.take(4)
                StoreCategory.BUTCHERY_FISH -> fishMeatTemplates + produceTemplates.take(4)
                StoreCategory.SUPERMARKET -> pantryTemplates + dairyBakeryTemplates.take(4) + produceTemplates.take(4)
                StoreCategory.PANTRY -> pantryTemplates + produceTemplates.take(4) + dairyBakeryTemplates.take(2)
                StoreCategory.ALL -> produceTemplates
            }

            storeItems.forEachIndexed { idx, tpl ->
                // Realistic price variation across stores so Smart Price Comparison shows real savings:
                // Farm Direct is usually 10-15% cheaper; Supermarkets slightly higher; Markets balanced.
                val storeMultiplier = when (store.category) {
                    StoreCategory.FARM_DIRECT -> 0.86
                    StoreCategory.FRESH_PRODUCE -> 0.94
                    StoreCategory.PANTRY -> 0.97
                    StoreCategory.BAKERY_DAIRY -> 1.03
                    StoreCategory.BUTCHERY_FISH -> 1.02
                    StoreCategory.SUPERMARKET -> 1.09
                    StoreCategory.ALL -> 1.0
                }
                val itemJitter = (((storeIdx + idx) % 3) - 1) * 100L
                val standardPrice = (((tpl.basePriceRwf * storeMultiplier).toLong() + itemJitter) / 100L) * 100L

                // Food Rescue Discount on 2 items per store (e.g., index 1 and 5)
                val isRescue = (idx == 1 || idx == 5) && tpl.category != StoreCategory.PANTRY
                val rescuePercent = if (isRescue) (if (idx == 1) 35 else 25) else null
                val finalPrice = if (rescuePercent != null) {
                    (((standardPrice * (100 - rescuePercent)) / 100L) / 100L) * 100L
                } else {
                    standardPrice
                }

                // Realistic stock: mostly in stock, one low-stock item, one out-of-stock item per store
                val stockCount = when {
                    idx == storeItems.lastIndex -> 0 // Out of stock demo item
                    isRescue -> 3 + ((storeIdx + idx) % 3) // Limited surplus batch (3-5 left)
                    idx == 2 -> 4 // Low stock
                    else -> 14 + ((storeIdx * 3 + idx * 5) % 16)
                }

                val rescueReason = when {
                    !isRescue -> null
                    tpl.category == StoreCategory.BAKERY_DAIRY -> "Fresh today • End-of-day batch"
                    else -> "Surplus farm harvest • Save $rescuePercent%"
                }

                add(
                    GroceryProduct(
                        id = "${store.id}_p_$idx",
                        storeId = store.id,
                        name = tpl.name,
                        localName = tpl.localName,
                        unit = tpl.unit,
                        priceRwf = finalPrice,
                        category = tpl.category,
                        description = "Freshly stocked for ${store.cityName} households at ${store.name}.",
                        organic = tpl.organic,
                        badgeText = when {
                            isRescue -> "Rescue -$rescuePercent%"
                            store.category == StoreCategory.FARM_DIRECT && tpl.farmerSource != null -> "Farm Direct"
                            idx == 0 -> "Popular"
                            else -> null
                        },
                        stockCount = stockCount,
                        farmerSource = tpl.farmerSource,
                        rescueDiscountPercent = rescuePercent,
                        originalPriceRwf = if (isRescue) standardPrice else null,
                        rescueReason = rescueReason
                    )
                )
            }
        }
    }

    val riderPool: List<String> = listOf(
        "Jean-Paul Habimana",
        "Diane Uwimana",
        "Eric Ndayishimiye",
        "Clarisse Mukamana",
        "Patrick Mugisha"
    )

    fun formatRwf(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "${formatter.format(amount)} RWF"
    }

    fun getCityById(cityId: String): RwandaCity =
        cities.firstOrNull { it.id == cityId } ?: cities.first()

    fun getCityByName(cityName: String): RwandaCity =
        cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) } ?: cities.first()

    fun getStoresForCity(cityId: String, category: StoreCategory = StoreCategory.ALL): List<LocalStore> {
        val cityStores = stores.filter { it.cityId == cityId }
        return if (category == StoreCategory.ALL) cityStores else cityStores.filter { it.category == category }
    }

    fun getStoreById(storeId: String): LocalStore? =
        stores.firstOrNull { it.id == storeId }

    fun getProductsForStore(storeId: String): List<GroceryProduct> =
        products.filter { it.storeId == storeId }

    fun getFoodRescueDealsForCity(cityId: String): List<Pair<LocalStore, GroceryProduct>> {
        val cityStores = stores.filter { it.cityId == cityId }.associateBy { it.id }
        return products.mapNotNull { product ->
            val store = cityStores[product.storeId] ?: return@mapNotNull null
            if (product.isRescueDeal) store to product else null
        }.sortedByDescending { it.second.rescueDiscountPercent ?: 0 }
    }

    fun getFarmDirectProductsForCity(cityId: String): List<Pair<LocalStore, GroceryProduct>> {
        val cityStores = stores.filter { it.cityId == cityId }.associateBy { it.id }
        return products.mapNotNull { product ->
            val store = cityStores[product.storeId] ?: return@mapNotNull null
            if (product.farmerSource != null && store.category == StoreCategory.FARM_DIRECT) {
                store to product
            } else null
        }.take(8)
    }

    fun getPriceComparisonsForCity(
        cityId: String,
        availableStockLookup: (GroceryProduct) -> Int
    ): List<PriceComparisonGroup> {
        val cityStores = stores.filter { it.cityId == cityId }.associateBy { it.id }
        val inCityProducts = products.mapNotNull { product ->
            val store = cityStores[product.storeId] ?: return@mapNotNull null
            val stock = availableStockLookup(product)
            if (stock > 0) PriceOffer(store, product, stock) else null
        }

        return inCityProducts
            .groupBy { it.product.name }
            .values
            .filter { offers -> offers.size >= 2 }
            .map { offers ->
                val sorted = offers.sortedBy { it.product.priceRwf }
                val first = sorted.first().product
                PriceComparisonGroup(
                    stapleName = first.name,
                    localName = first.localName,
                    unit = first.unit,
                    offers = sorted,
                    lowestPriceRwf = sorted.first().product.priceRwf,
                    highestPriceRwf = sorted.last().product.priceRwf
                )
            }
            .sortedByDescending { it.maxSavingsRwf }
    }

    fun calculateDeliveryQuote(
        store: LocalStore,
        customerSector: String,
        mode: DeliveryMode
    ): DeliveryQuote {
        val sameSector = store.sector.equals(customerSector.trim(), ignoreCase = true)
        val sameSectorDiscount = if (sameSector) 300L else 0L
        val groupedDiscount = if (mode == DeliveryMode.GROUPED) 500L else 0L
        val totalDiscount = sameSectorDiscount + groupedDiscount
        val netFee = max(500L, store.deliveryFeeRwf - totalDiscount)
        val actualDiscount = (store.deliveryFeeRwf - netFee).coerceAtLeast(0L)
        val eta = when {
            mode == DeliveryMode.GROUPED -> store.etaMinutes + 12
            sameSector -> (store.etaMinutes - 6).coerceAtLeast(15)
            else -> store.etaMinutes
        }
        val note = when {
            sameSector && mode == DeliveryMode.GROUPED ->
                "Same-sector (${store.sector}) + grouped route applied"
            mode == DeliveryMode.GROUPED ->
                "Paired with nearby ${store.cityName} deliveries to cut cost"
            sameSector ->
                "Same-sector fast dispatch in ${store.sector}"
            else -> null
        }
        return DeliveryQuote(
            mode = mode,
            baseFeeRwf = store.deliveryFeeRwf,
            netFeeRwf = netFee,
            discountRwf = actualDiscount,
            etaMinutes = eta,
            optimizationNote = note
        )
    }
}
