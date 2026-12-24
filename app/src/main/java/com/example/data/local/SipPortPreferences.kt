package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sipPortDataStore by preferencesDataStore(name = "sipport_prefs")

data class StoredPrefs(
    val hasCompletedOnboarding: Boolean,
    val isSignedIn: Boolean,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val isPhoneVerified: Boolean,
    val referralCode: String,
    val selectedAreaLabel: String,
    val appliedPromoCode: String?,
    val orderNotificationsEnabled: Boolean,
    val promoNotificationsEnabled: Boolean,
    val preferredPaymentId: String
)

class SipPortPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SIGNED_IN = booleanPreferencesKey("signed_in")
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE = stringPreferencesKey("phone_number")
        val EMAIL = stringPreferencesKey("email")
        val PHONE_VERIFIED = booleanPreferencesKey("phone_verified")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val SELECTED_AREA = stringPreferencesKey("selected_area")
        val APPLIED_PROMO = stringPreferencesKey("applied_promo")
        val ORDER_NOTIFS = booleanPreferencesKey("order_notifs")
        val PROMO_NOTIFS = booleanPreferencesKey("promo_notifs")
        val PREFERRED_PAYMENT = stringPreferencesKey("preferred_payment")
    }

    val prefsFlow: Flow<StoredPrefs> = context.sipPortDataStore.data.map { prefs ->
        StoredPrefs(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            isSignedIn = prefs[Keys.SIGNED_IN] ?: false,
            fullName = prefs[Keys.FULL_NAME] ?: "Amina Yusuf",
            phoneNumber = prefs[Keys.PHONE] ?: "+234 803 451 2098",
            email = prefs[Keys.EMAIL] ?: "amina.yusuf@sipport.demo",
            isPhoneVerified = prefs[Keys.PHONE_VERIFIED] ?: true,
            referralCode = prefs[Keys.REFERRAL_CODE] ?: "SIP-AMINA24",
            selectedAreaLabel = prefs[Keys.SELECTED_AREA] ?: "Nassarawa GRA, Kano",
            appliedPromoCode = prefs[Keys.APPLIED_PROMO]?.takeIf { it.isNotBlank() },
            orderNotificationsEnabled = prefs[Keys.ORDER_NOTIFS] ?: true,
            promoNotificationsEnabled = prefs[Keys.PROMO_NOTIFS] ?: true,
            preferredPaymentId = prefs[Keys.PREFERRED_PAYMENT] ?: "paystack_sandbox"
        )
    }

    suspend fun setOnboardingComplete(done: Boolean) {
        context.sipPortDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setAuthSession(
        signedIn: Boolean,
        fullName: String,
        phone: String,
        email: String,
        verified: Boolean
    ) {
        context.sipPortDataStore.edit {
            it[Keys.SIGNED_IN] = signedIn
            it[Keys.FULL_NAME] = fullName
            it[Keys.PHONE] = phone
            it[Keys.EMAIL] = email
            it[Keys.PHONE_VERIFIED] = verified
            if (!it.contains(Keys.REFERRAL_CODE)) {
                val tag = fullName.filter { ch -> ch.isLetter() }.take(5).uppercase().ifBlank { "KANO" }
                it[Keys.REFERRAL_CODE] = "SIP-${tag}24"
            }
        }
    }

    suspend fun updateProfile(fullName: String, phone: String, email: String) {
        context.sipPortDataStore.edit {
            it[Keys.FULL_NAME] = fullName
            it[Keys.PHONE] = phone
            it[Keys.EMAIL] = email
        }
    }

    suspend fun setSignedOut() {
        context.sipPortDataStore.edit {
            it[Keys.SIGNED_IN] = false
        }
    }

    suspend fun setSelectedArea(area: String) {
        context.sipPortDataStore.edit { it[Keys.SELECTED_AREA] = area }
    }

    suspend fun setAppliedPromo(code: String?) {
        context.sipPortDataStore.edit {
            if (code.isNullOrBlank()) it.remove(Keys.APPLIED_PROMO)
            else it[Keys.APPLIED_PROMO] = code.uppercase()
        }
    }

    suspend fun setNotificationPrefs(orderNotifs: Boolean, promoNotifs: Boolean) {
        context.sipPortDataStore.edit {
            it[Keys.ORDER_NOTIFS] = orderNotifs
            it[Keys.PROMO_NOTIFS] = promoNotifs
        }
    }

    suspend fun setPreferredPayment(paymentId: String) {
        context.sipPortDataStore.edit { it[Keys.PREFERRED_PAYMENT] = paymentId }
    }

    suspend fun clearAll() {
        context.sipPortDataStore.edit { it.clear() }
    }
}
