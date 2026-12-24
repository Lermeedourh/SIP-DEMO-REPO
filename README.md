# SipPort — Android Customer Application (Kano Pilot MVP)

> **Your Favourite Shops, One App.**

SipPort is a beverage commerce and quick-service marketplace Android app built for Kano, Nigeria. Note: This project is implemented natively in **Kotlin + Jetpack Compose + Material 3** (with MVVM, Room, DataStore, CameraX, and Retrofit/Moshi) to match the native Android Compose cloud build environment.

## Architecture Overview

- `ui/theme/` — Official SipPort palette (`#142B3B` Navy, `#087F8C` Teal, `#F7F4ED` Cream, `#F2A65A` Orange, `#263746` Charcoal), Material 3 shapes, and locally bundled **Inter** typography.
- `domain/model/` — Shared domain entities designed for compatibility across the Customer App, Merchant Portal, and Super Admin Dashboard. All monetary calculations use integer **kobo** (`Long`) — zero floating-point math.
- `data/remote/` — Backend-ready **Retrofit + Moshi** API contract (`SipPortApiService`) targeting a shared Django REST Framework / FastAPI backend (zero hardcoded API keys or payment secrets).
- `data/local/` — **Room Database** (persistent cart, orders, favourites, addresses, duplicate-safe loyalty ledger) and **DataStore Preferences** (onboarding, demo session, Kano area, promo code, notification settings).
- `data/repository/` — `DemoCatalog` (4 prospective/demo Kano merchants, 10 categories, 24 customizable products, promo codes, rewards, QR station codes) and `SipPortRepository`.
- `ui/state/` — Reactive `SipPortViewModel` exposing `StateFlow<SipPortUiState>`.
- `ui/screens/` — Splash, Onboarding, Location Setup, Auth/OTP/Recovery, Home, Explore/Search, Merchant Storefront, Product Customization, Cart, Checkout, Payment Sandbox, QR Scanner, Orders & Live Timeline, Favourites, Loyalty & Rewards, Profile & Saved Addresses.

## Feature Status Matrix

### Fully Implemented On-Device
- Branded SipPort adaptive launcher icon, Inter typography, light warm-cream Material 3 theme
- Adaptive bottom `NavigationBar` (phones) and `NavigationRail` (tablets/foldables)
- Real-time search, category filters, price cap, sort order, open-now and delivery filters
- Data-driven product customization with live integer-kobo price updates
- Single-merchant cart enforcement with conflict resolution dialog
- Persistent cart, orders, favourites, Kano delivery addresses, and loyalty points via Room
- Idempotent order creation keys & duplicate-safe loyalty crediting on completion
- Nigerian phone number validation/formatting (`+234`)
- Optional CameraX QR viewfinder with manual entry & invalid/closed station handling

### Mocked Demonstration Features
- Merchants (`Jay Sip`, `Jay Shawarma`, `SipPort Coffee House`, `Fresh Blend`) are sample listings only
- Sign-in, registration, and OTP verification (`123456`) run locally without a live auth server
- Payment verification uses a transparent **Payment Sandbox** simulating Paystack/Flutterwave webhook states (`Verified`, `Pending`, `Failed`)
- Live order tracking progresses via a demo simulator button on the order details screen

### Requires External Credentials / Backend Deployment
1. Deploy Django REST Framework or FastAPI backend with PostgreSQL and update `ApiConfig.PLACEHOLDER_BASE_URL`
2. Connect live Paystack / Flutterwave payment initialization and **server-side webhook verification**
3. Wire Firebase Cloud Messaging (FCM) for real-time order push notifications
4. Integrate Google Maps SDK pin selection for exact Kano delivery coordinates
5. Add ML Kit Barcode Scanning analyzer on top of the existing CameraX preview for live hardware QR decoding
