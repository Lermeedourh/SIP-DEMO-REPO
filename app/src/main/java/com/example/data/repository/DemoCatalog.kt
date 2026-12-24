package com.example.data.repository

import com.example.domain.model.Address
import com.example.domain.model.Category
import com.example.domain.model.CustomizationGroup
import com.example.domain.model.CustomizationOption
import com.example.domain.model.Merchant
import com.example.domain.model.MerchantBranch
import com.example.domain.model.Product
import com.example.domain.model.PromoBanner
import com.example.domain.model.PromoCode
import com.example.domain.model.ReferralRecord
import com.example.domain.model.RewardItem

/**
 * Structured Kano, Nigeria demonstration catalog.
 * Note: Merchants such as Jay Sip and Jay Shawarma are prospective demo listings only.
 * Prices are strictly expressed in integer kobo (1 Naira = 100 kobo).
 */
object DemoCatalog {

    val kanoAreas = listOf(
        "Nassarawa GRA, Kano",
        "Tarauni, Kano",
        "Ahmadu Bello Way, Kano",
        "Zoo Road, Kano",
        "Kundila Estate, Kano",
        "Hotoro GRA, Kano",
        "Bompai, Kano"
    )

    val categories = listOf(
        Category("coffee", "Coffee", "coffee", "prod_coffee"),
        Category("iced_coffee", "Iced Coffee", "ac_unit", "banner_coffee"),
        Category("slush", "Slush", "icecream", "prod_slush"),
        Category("smoothies", "Smoothies", "blender", "prod_smoothie"),
        Category("milkshakes", "Milkshakes", "local_bar", "prod_milkshake"),
        Category("fresh_juice", "Fresh Juice", "eco", "prod_juice"),
        Category("tea", "Tea", "emoji_food_beverage", "prod_iced_tea"),
        Category("soft_drinks", "Soft Drinks", "local_drink", "banner_slush"),
        Category("shawarma", "Shawarma", "lunch_dining", "shawarma_feast"),
        Category("snacks", "Snacks", "bakery_dining", "shawarma_feast")
    )

    val merchants = listOf(
        Merchant(
            id = "jay-sip",
            name = "Jay Sip",
            tagline = "Signature iced lattes, slush & artisan refreshers",
            description = "Prospective Kano beverage partner serving house-crafted iced coffees, frozen fruit slushies, and creamy milkshakes made fresh to order.",
            coverImageKey = "banner_slush",
            logoInitials = "JS",
            brandAccentHex = 0xFF087F8C,
            rating = 4.8,
            reviewCount = 342,
            prepTimeMinutes = "8–12 min",
            deliveryFeeKobo = 70000L, // ₦700
            deliveryEtaMinutes = "20–30 min",
            deliveryAvailable = true,
            pickupAvailable = true,
            inStoreQrAvailable = true,
            isOpen = true,
            isFeatured = true,
            isDemoPartner = true,
            categories = listOf("coffee", "iced_coffee", "slush", "milkshakes", "tea"),
            branch = MerchantBranch(
                id = "tarauni",
                merchantId = "jay-sip",
                name = "Jay Sip — Tarauni Flagship",
                address = "14 Maiduguri Road, Opposite Tarauni Market",
                area = "Tarauni, Kano",
                distanceKm = 1.4,
                isOpen = true,
                openingHours = "8:00 AM – 10:30 PM"
            )
        ),
        Merchant(
            id = "jay-shawarma",
            name = "Jay Shawarma",
            tagline = "Flame-grilled wraps & chilled house coolers",
            description = "Prospective Kano quick-service partner famous for loaded chicken & beef shawarma, crispy toasted wraps, spicy suya snacks, and icy citrus drinks.",
            coverImageKey = "shawarma_feast",
            logoInitials = "JW",
            brandAccentHex = 0xFFF2A65A,
            rating = 4.7,
            reviewCount = 518,
            prepTimeMinutes = "10–15 min",
            deliveryFeeKobo = 80000L, // ₦800
            deliveryEtaMinutes = "25–35 min",
            deliveryAvailable = true,
            pickupAvailable = true,
            inStoreQrAvailable = true,
            isOpen = true,
            isFeatured = true,
            isDemoPartner = true,
            categories = listOf("shawarma", "snacks", "soft_drinks", "fresh_juice"),
            branch = MerchantBranch(
                id = "abw",
                merchantId = "jay-shawarma",
                name = "Jay Shawarma — Ahmadu Bello Way",
                address = "28 Ahmadu Bello Way, Near Central Roundabout",
                area = "Ahmadu Bello Way, Kano",
                distanceKm = 2.1,
                isOpen = true,
                openingHours = "10:00 AM – 11:30 PM"
            )
        ),
        Merchant(
            id = "coffee-house",
            name = "SipPort Coffee House",
            tagline = "Small-batch espresso & cold brew demo lounge",
            description = "Demonstration specialty coffee house showcasing customizable espresso drinks, alternative milks, and quiet QR table ordering.",
            coverImageKey = "banner_coffee",
            logoInitials = "SC",
            brandAccentHex = 0xFF142B3B,
            rating = 4.9,
            reviewCount = 186,
            prepTimeMinutes = "6–10 min",
            deliveryFeeKobo = 60000L, // ₦600
            deliveryEtaMinutes = "18–25 min",
            deliveryAvailable = true,
            pickupAvailable = true,
            inStoreQrAvailable = true,
            isOpen = true,
            isFeatured = true,
            isDemoPartner = true,
            categories = listOf("coffee", "iced_coffee", "tea", "snacks"),
            branch = MerchantBranch(
                id = "gra",
                merchantId = "coffee-house",
                name = "SipPort Coffee House — Nassarawa GRA",
                address = "7 Lodge Road, Nassarawa GRA",
                area = "Nassarawa GRA, Kano",
                distanceKm = 0.8,
                isOpen = true,
                openingHours = "7:30 AM – 9:30 PM"
            )
        ),
        Merchant(
            id = "fresh-blend",
            name = "Fresh Blend",
            tagline = "Cold-pressed juices & tropical smoothies",
            description = "Demonstration smoothie and juice bar blending ripe local mangoes, hibiscus zobo, ginger, and vitamin-rich greens with zero added preservatives.",
            coverImageKey = "milkshake_tea",
            logoInitials = "FB",
            brandAccentHex = 0xFF21865A,
            rating = 4.6,
            reviewCount = 214,
            prepTimeMinutes = "7–10 min",
            deliveryFeeKobo = 75000L, // ₦750
            deliveryEtaMinutes = "22–32 min",
            deliveryAvailable = false,
            pickupAvailable = true,
            inStoreQrAvailable = true,
            isOpen = false, // Demonstrates closed/unavailable status filter & QR closed state
            isFeatured = false,
            isDemoPartner = true,
            categories = listOf("smoothies", "fresh_juice", "slush", "tea", "soft_drinks"),
            branch = MerchantBranch(
                id = "zoo",
                merchantId = "fresh-blend",
                name = "Fresh Blend — Zoo Road Kiosk",
                address = "42 Zoo Road Plaza, Ground Floor",
                area = "Zoo Road, Kano",
                distanceKm = 3.2,
                isOpen = false,
                openingHours = "9:00 AM – 8:00 PM (Opens tomorrow)"
            )
        )
    )

    // Reusable configurable customization groups driven entirely from product data
    private val drinkSizeGroup = CustomizationGroup(
        id = "size",
        name = "Cup Size",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("sz_reg", "Regular (12oz)", 0L, isDefault = true),
            CustomizationOption("sz_lrg", "Large (16oz)", 60000L) // +₦600
        )
    )

    private val tempGroup = CustomizationGroup(
        id = "temp",
        name = "Temperature",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("tmp_iced", "Iced", 0L, isDefault = true),
            CustomizationOption("tmp_hot", "Hot", 0L)
        )
    )

    private val milkGroup = CustomizationGroup(
        id = "milk",
        name = "Milk Preference",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("mlk_whole", "Full Cream Milk", 0L, isDefault = true),
            CustomizationOption("mlk_skim", "Low-Fat Milk", 0L),
            CustomizationOption("mlk_oat", "Oat Milk", 40000L),
            CustomizationOption("mlk_almond", "Almond Milk", 45000L)
        )
    )

    private val sugarGroup = CustomizationGroup(
        id = "sugar",
        name = "Sugar Level",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("sug_0", "No Sugar (0%)", 0L),
            CustomizationOption("sug_50", "Less Sweet (50%)", 0L),
            CustomizationOption("sug_100", "Regular (100%)", 0L, isDefault = true),
            CustomizationOption("sug_125", "Extra Sweet", 0L)
        )
    )

    private val flavourGroup = CustomizationGroup(
        id = "flavour",
        name = "Syrup Flavour",
        isRequired = false,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("flv_caramel", "Salted Caramel", 25000L),
            CustomizationOption("flv_vanilla", "Madagascar Vanilla", 25000L),
            CustomizationOption("flv_hazelnut", "Roasted Hazelnut", 30000L)
        )
    )

    private val coffeeAddonsGroup = CustomizationGroup(
        id = "coffee_addons",
        name = "Extra Espresso & Toppings",
        isRequired = false,
        maxSelections = 3,
        options = listOf(
            CustomizationOption("add_shot", "Extra Espresso Shot", 50000L),
            CustomizationOption("add_whip", "Whipped Cream", 30000L),
            CustomizationOption("add_drizzle", "Caramel Drizzle", 20000L),
            CustomizationOption("add_boba", "Brown Sugar Boba", 45000L)
        )
    )

    private val slushToppingsGroup = CustomizationGroup(
        id = "slush_toppings",
        name = "Add-ons & Boosters",
        isRequired = false,
        maxSelections = 2,
        options = listOf(
            CustomizationOption("sl_pop", "Mango Popping Boba", 40000L),
            CustomizationOption("sl_mint", "Fresh Mint Sprig", 15000L),
            CustomizationOption("sl_ginger", "Zesty Ginger Shot", 25000L),
            CustomizationOption("sl_chia", "Chia Seeds", 30000L)
        )
    )

    private val shawarmaSizeGroup = CustomizationGroup(
        id = "wrap_size",
        name = "Wrap Size",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("wrp_single", "Regular Wrap", 0L, isDefault = true),
            CustomizationOption("wrp_jumbo", "Jumbo Double Sausage", 90000L)
        )
    )

    private val spiceLevelGroup = CustomizationGroup(
        id = "spice",
        name = "Spice Level",
        isRequired = true,
        maxSelections = 1,
        options = listOf(
            CustomizationOption("sp_mild", "Mild & Creamy", 0L),
            CustomizationOption("sp_med", "Medium Pepper", 0L, isDefault = true),
            CustomizationOption("sp_hot", "Extra Hot Yaji", 0L)
        )
    )

    private val shawarmaExtrasGroup = CustomizationGroup(
        id = "wrap_extras",
        name = "Extra Fillings",
        isRequired = false,
        maxSelections = 3,
        options = listOf(
            CustomizationOption("ex_cheese", "Melted Cheddar Cheese", 40000L),
            CustomizationOption("ex_sausage", "Extra Grilled Sausage", 50000L),
            CustomizationOption("ex_garlic", "Double Garlic Sauce", 25000L)
        )
    )

    val products = listOf(
        // --- Jay Sip (6 products) ---
        Product(
            id = "p-js-1", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "iced_coffee", name = "Iced Caramel Latte",
            description = "Double espresso poured over chilled milk, ice, and ribbons of golden salted caramel.",
            imageKey = "prod_coffee", basePriceKobo = 300000L, // ₦3,000 exact example from spec
            rating = 4.9, popularityScore = 99, isPopular = true, isRecommended = true, prepMinutes = 7,
            customizationGroups = listOf(drinkSizeGroup, tempGroup, milkGroup, sugarGroup, flavourGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-js-2", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "slush", name = "Citrus Passion Slush",
            description = "Crushed ice blended with fresh orange zest, tangy passion fruit puree, and mint.",
            imageKey = "prod_slush", basePriceKobo = 220000L,
            rating = 4.8, popularityScore = 94, isPopular = true, isRecommended = true, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-js-3", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "milkshakes", name = "Caramel Choco Shake",
            description = "Thick velvety chocolate gelato milkshake swirled with salted caramel and whipped cream.",
            imageKey = "prod_milkshake", basePriceKobo = 350000L,
            rating = 4.9, popularityScore = 96, isPopular = true, isRecommended = false, prepMinutes = 8,
            customizationGroups = listOf(drinkSizeGroup, milkGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-js-4", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "slush", name = "Ruby Berry Breeze Slush",
            description = "Icy crimson slush packed with hibiscus notes, wild berries, and crisp lime.",
            imageKey = "prod_juice", basePriceKobo = 240000L,
            rating = 4.7, popularityScore = 88, isPopular = false, isRecommended = true, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-js-5", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "tea", name = "Spiced Hibiscus Zobo Tea",
            description = "Slow-brewed Kano zobo infused with pineapple peel, cloves, ginger, and fresh mint.",
            imageKey = "prod_iced_tea", basePriceKobo = 150000L,
            rating = 4.8, popularityScore = 92, isPopular = true, isRecommended = true, prepMinutes = 5,
            customizationGroups = listOf(drinkSizeGroup, tempGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-js-6", merchantId = "jay-sip", merchantName = "Jay Sip",
            categoryId = "coffee", name = "Velvet Flat White",
            description = "Silky micro-foamed milk folded over a rich double ristretto shot.",
            imageKey = "banner_coffee", basePriceKobo = 260000L,
            rating = 4.7, popularityScore = 82, isPopular = false, isRecommended = false, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, milkGroup, sugarGroup, coffeeAddonsGroup)
        ),

        // --- Jay Shawarma (6 products) ---
        Product(
            id = "p-jw-1", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "shawarma", name = "Classic Chicken Shawarma",
            description = "Char-grilled spiced chicken strips wrapped in warm flatbread with slaw and garlic cream.",
            imageKey = "shawarma_feast", basePriceKobo = 320000L,
            rating = 4.8, popularityScore = 98, isPopular = true, isRecommended = true, prepMinutes = 12,
            customizationGroups = listOf(shawarmaSizeGroup, spiceLevelGroup, shawarmaExtrasGroup)
        ),
        Product(
            id = "p-jw-2", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "shawarma", name = "Special Beef Shawarma",
            description = "Tender marinated beef, crisp lettuce, tomatoes, roasted onions, and smoky yaji sauce.",
            imageKey = "shawarma_feast", basePriceKobo = 350000L,
            rating = 4.9, popularityScore = 95, isPopular = true, isRecommended = true, prepMinutes = 12,
            customizationGroups = listOf(shawarmaSizeGroup, spiceLevelGroup, shawarmaExtrasGroup)
        ),
        Product(
            id = "p-jw-3", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "shawarma", name = "Chicken & Beef Combo Box",
            description = "Half chicken, half beef toasted wrap paired with a chilled citrus lime cooler.",
            imageKey = "shawarma_feast", basePriceKobo = 480000L,
            rating = 4.9, popularityScore = 93, isPopular = true, isRecommended = false, prepMinutes = 14,
            customizationGroups = listOf(spiceLevelGroup, shawarmaExtrasGroup)
        ),
        Product(
            id = "p-jw-4", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "soft_drinks", name = "Fresh Lime Mint Cooler",
            description = "Sparkling soda over crushed ice, freshly squeezed lime wheels, and garden mint.",
            imageKey = "prod_iced_tea", basePriceKobo = 140000L,
            rating = 4.6, popularityScore = 85, isPopular = false, isRecommended = true, prepMinutes = 4,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup)
        ),
        Product(
            id = "p-jw-5", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "snacks", name = "Loaded Spicy Chicken Bites",
            description = "Golden crispy chicken poppers tossed in Kano pepper spice with creamy garlic dip.",
            imageKey = "shawarma_feast", basePriceKobo = 280000L,
            rating = 4.7, popularityScore = 87, isPopular = false, isRecommended = false, prepMinutes = 10,
            customizationGroups = listOf(spiceLevelGroup, shawarmaExtrasGroup)
        ),
        Product(
            id = "p-jw-6", merchantId = "jay-shawarma", merchantName = "Jay Shawarma",
            categoryId = "fresh_juice", name = "Chilled Pineapple Ginger",
            description = "Sweet sun-ripened pineapple pressed with warm ginger root for a bold kick.",
            imageKey = "prod_smoothie", basePriceKobo = 180000L,
            rating = 4.8, popularityScore = 84, isPopular = false, isRecommended = false, prepMinutes = 5,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup)
        ),

        // --- SipPort Coffee House (6 products) ---
        Product(
            id = "p-sc-1", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "iced_coffee", name = "Cold Brew Vanilla Cream",
            description = "18-hour steeped cold brew topped with lightly sweetened Madagascar vanilla cream foam.",
            imageKey = "prod_coffee", basePriceKobo = 320000L,
            rating = 4.9, popularityScore = 97, isPopular = true, isRecommended = true, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, milkGroup, sugarGroup, flavourGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-sc-2", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "coffee", name = "Artisan Cappuccino",
            description = "Balanced espresso, steamed silky milk, and rich cocoa-dusted foam.",
            imageKey = "banner_coffee", basePriceKobo = 250000L,
            rating = 4.8, popularityScore = 90, isPopular = false, isRecommended = true, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, milkGroup, sugarGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-sc-3", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "coffee", name = "Double Espresso Tonic",
            description = "Crisp tonic water poured over ice and crowned with bright citrus espresso.",
            imageKey = "prod_coffee", basePriceKobo = 290000L,
            rating = 4.7, popularityScore = 81, isPopular = false, isRecommended = false, prepMinutes = 5,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-sc-4", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "tea", name = "Spiced Chai Latte",
            description = "Aromatic black tea steeped with cardamom, cinnamon, and steamed oat or cream milk.",
            imageKey = "milkshake_tea", basePriceKobo = 240000L,
            rating = 4.8, popularityScore = 86, isPopular = false, isRecommended = true, prepMinutes = 7,
            customizationGroups = listOf(drinkSizeGroup, tempGroup, milkGroup, sugarGroup)
        ),
        Product(
            id = "p-sc-5", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "iced_coffee", name = "Hazelnut Iced Mocha",
            description = "Rich dark cocoa, double espresso, chilled milk, and roasted hazelnut syrup.",
            imageKey = "prod_milkshake", basePriceKobo = 340000L,
            rating = 4.9, popularityScore = 91, isPopular = true, isRecommended = false, prepMinutes = 7,
            customizationGroups = listOf(drinkSizeGroup, tempGroup, milkGroup, sugarGroup, coffeeAddonsGroup)
        ),
        Product(
            id = "p-sc-6", merchantId = "coffee-house", merchantName = "SipPort Coffee House",
            categoryId = "snacks", name = "Warm Butter Croissant",
            description = "Flaky golden French-style pastry baked fresh every morning for coffee pairing.",
            imageKey = "banner_coffee", basePriceKobo = 180000L,
            rating = 4.8, popularityScore = 80, isPopular = false, isRecommended = false, prepMinutes = 4,
            customizationGroups = emptyList()
        ),

        // --- Fresh Blend (6 products) ---
        Product(
            id = "p-fb-1", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "smoothies", name = "Kano Mango Gold Smoothie",
            description = "Thick tropical blend of ripe mangoes, Greek yogurt, honey, and fresh mint.",
            imageKey = "prod_smoothie", basePriceKobo = 270000L,
            rating = 4.9, popularityScore = 94, isPopular = true, isRecommended = true, prepMinutes = 7,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-fb-2", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "fresh_juice", name = "Hibiscus Berry Cold Press",
            description = "Cold-pressed hibiscus petals, strawberries, lime, and chilled mineral water.",
            imageKey = "prod_juice", basePriceKobo = 210000L,
            rating = 4.7, popularityScore = 88, isPopular = false, isRecommended = true, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-fb-3", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "slush", name = "Orange Sunrise Slush",
            description = "Refreshing frozen orange crush layered with tangy lemon zest.",
            imageKey = "prod_slush", basePriceKobo = 200000L,
            rating = 4.6, popularityScore = 83, isPopular = false, isRecommended = false, prepMinutes = 6,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup, slushToppingsGroup)
        ),
        Product(
            id = "p-fb-4", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "smoothies", name = "Banana Peanut Power",
            description = "Creamy ripe bananas, roasted Nigerian groundnut butter, oats, and chilled milk.",
            imageKey = "prod_milkshake", basePriceKobo = 290000L,
            rating = 4.8, popularityScore = 89, isPopular = false, isRecommended = false, prepMinutes = 8,
            customizationGroups = listOf(drinkSizeGroup, milkGroup, sugarGroup)
        ),
        Product(
            id = "p-fb-5", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "tea", name = "Iced Mint Citrus Infusion",
            description = "Chilled green tea leaf infusion muddled with crushed mint and sweet lime.",
            imageKey = "prod_iced_tea", basePriceKobo = 170000L,
            rating = 4.6, popularityScore = 76, isPopular = false, isRecommended = false, prepMinutes = 5,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup)
        ),
        Product(
            id = "p-fb-6", merchantId = "fresh-blend", merchantName = "Fresh Blend",
            categoryId = "soft_drinks", name = "Sparkling Ginger Fizz",
            description = "Fizzy house-brewed ginger soda topped with crushed ice and citrus peel.",
            imageKey = "banner_slush", basePriceKobo = 150000L,
            rating = 4.7, popularityScore = 79, isPopular = false, isRecommended = false, prepMinutes = 4,
            customizationGroups = listOf(drinkSizeGroup, sugarGroup)
        )
    )

    val promoBanners = listOf(
        PromoBanner(
            id = "b1",
            badge = "LIMITED OFFER",
            title = "10% off your Kano sip",
            subtitle = "Use code SIPKANO on Jay Sip iced lattes & slushies",
            ctaLabel = "Order Jay Sip",
            targetMerchantId = "jay-sip",
            promoCode = "SIPKANO",
            imageKey = "banner_slush"
        ),
        PromoBanner(
            id = "b2",
            badge = "NEW ON SIPPORT",
            title = "Skip the counter line",
            subtitle = "Scan a table QR code inside participating shops & pay fast",
            ctaLabel = "Scan QR Code",
            targetMerchantId = null,
            promoCode = null,
            imageKey = "banner_coffee"
        ),
        PromoBanner(
            id = "b3",
            badge = "COMBO PICK",
            title = "Shawarma + Cooler Duo",
            subtitle = "Freshly grilled wraps & icy lime coolers from Jay Shawarma",
            ctaLabel = "Explore Menu",
            targetMerchantId = "jay-shawarma",
            promoCode = "WELCOME500",
            imageKey = "shawarma_feast"
        )
    )

    val promoCodes = listOf(
        PromoCode(
            code = "SIPKANO",
            title = "10% Off Marketplace Order",
            description = "Save 10% on orders of ₦2,500 or more",
            minSubtotalKobo = 250000L,
            percentOff = 10
        ),
        PromoCode(
            code = "WELCOME500",
            title = "₦500 Welcome Credit",
            description = "₦500 off orders of ₦3,000 or more",
            minSubtotalKobo = 300000L,
            flatDiscountKobo = 50000L
        ),
        PromoCode(
            code = "FREEDEL",
            title = "Free Kano Delivery",
            description = "Zero delivery fee on orders of ₦3,500+",
            minSubtotalKobo = 350000L,
            freeDelivery = true
        ),
        PromoCode(
            code = "REWARD300",
            title = "₦300 Loyalty Reward",
            description = "Unlocked via SipPort Rewards",
            minSubtotalKobo = 150000L,
            flatDiscountKobo = 30000L
        )
    )

    val rewards = listOf(
        RewardItem(
            id = "rw-1",
            title = "₦300 Off Any Drink",
            description = "Applies to orders above ₦1,500 at any open shop",
            pointsCost = 150,
            promoCodeToUnlock = "REWARD300",
            discountValueLabel = "₦300 OFF"
        ),
        RewardItem(
            id = "rw-2",
            title = "Free Delivery Pass",
            description = "Waive delivery charges across Kano pilot zones",
            pointsCost = 220,
            promoCodeToUnlock = "FREEDEL",
            discountValueLabel = "FREE DEL"
        ),
        RewardItem(
            id = "rw-3",
            title = "₦500 Shawarma & Sip Voucher",
            description = "Valid on orders above ₦3,000",
            pointsCost = 300,
            promoCodeToUnlock = "WELCOME500",
            discountValueLabel = "₦500 OFF"
        )
    )

    val demoReferrals = listOf(
        ReferralRecord("ref-1", "Ibrahim Sadiq", "Completed first order", 100),
        ReferralRecord("ref-2", "Zainab Bello", "Signed up • Pending order", 0)
    )

    val demoQrStations = listOf(
        Triple("SP:jay-sip:tarauni:Counter 1", "Jay Sip — Counter 1", "Open • Fast pickup"),
        Triple("SP:jay-shawarma:abw:Table 4", "Jay Shawarma — Table 4", "Open • Table service"),
        Triple("SP:coffee-house:gra:Bar Seat 2", "SipPort Coffee House — Bar 2", "Open • Express bar"),
        Triple("SP:fresh-blend:zoo:Kiosk 1", "Fresh Blend — Kiosk 1", "Currently closed demo"),
        Triple("INVALID-QR-999", "Invalid QR Code", "Error state demo")
    )

    val defaultAddresses = listOf(
        Address(
            id = "addr-home",
            label = "Home",
            streetLine = "18 Race Course Road",
            area = "Nassarawa GRA",
            city = "Kano",
            landmark = "Opposite Central Mosque Annex",
            isDefault = true
        ),
        Address(
            id = "addr-work",
            label = "Office",
            streetLine = "5 Civic Centre Road",
            area = "Bompai",
            city = "Kano",
            landmark = "2nd Floor, North Wing",
            isDefault = false
        )
    )
}
