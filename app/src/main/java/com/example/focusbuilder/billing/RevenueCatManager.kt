package com.example.focusbuilder.billing

import android.content.Context
import android.util.Log
import com.example.focusbuilder.BuildConfig
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.Store
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RevenueCatManager {
    const val DEMO_MODE_UNLOCK_ALL = false

    private val _isLoviProUnlocked = MutableStateFlow(DEMO_MODE_UNLOCK_ALL)
    val isLoviProUnlocked: StateFlow<Boolean> = _isLoviProUnlocked.asStateFlow()

    private val _currentOffering = MutableStateFlow<Offerings?>(null)
    val currentOffering: StateFlow<Offerings?> = _currentOffering.asStateFlow()

    private val _offeringsError = MutableStateFlow<String?>(null)
    val offeringsError: StateFlow<String?> = _offeringsError.asStateFlow()

    // --- Reviewer unlock ---------------------------------------------------------
    // Google Play reviewers can't make real purchases, so they get a code (entered in the
    // private "Sign in details" form in Play Console) that unlocks Lovi Plus on one device.
    // The code comes from local.properties (lovi.review.code), which is not committed.
    private const val PREFS = "LoviPrefs"
    private const val KEY_REVIEW_UNLOCKED = "review_unlocked"
    private var reviewUnlocked = false
    private var hasEntitlement = false

    val isReviewCodeEnabled: Boolean
        get() = BuildConfig.REVIEW_UNLOCK_CODE.isNotBlank()

    /** Returns true and unlocks Lovi Plus on this device if [code] matches. */
    fun redeemReviewCode(context: Context, code: String): Boolean {
        if (!isReviewCodeEnabled) return false
        if (!code.trim().equals(BuildConfig.REVIEW_UNLOCK_CODE, ignoreCase = true)) return false
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_REVIEW_UNLOCKED, true).apply()
        reviewUnlocked = true
        publishProStatus()
        return true
    }

    private fun publishProStatus() {
        _isLoviProUnlocked.value = DEMO_MODE_UNLOCK_ALL || reviewUnlocked || hasEntitlement
    }

    fun init(context: Context) {
        reviewUnlocked = isReviewCodeEnabled &&
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_REVIEW_UNLOCKED, false)
        publishProStatus()

        val apiKey = BuildConfig.REVENUECAT_API_KEY
        if (apiKey.isBlank()) {
            Log.e("RevenueCat", "RevenueCat API Key is missing. Check local.properties.")
            return
        }

        Purchases.configure(
            PurchasesConfiguration.Builder(context, apiKey)
                .store(Store.PLAY_STORE)
                .build()
        )
        
        refreshProStatus()
        fetchOfferings()
    }

    fun fetchOfferings() {
        if (!Purchases.isConfigured) return
        _offeringsError.value = null
        Purchases.sharedInstance.getOfferings(object : ReceiveOfferingsCallback {
            override fun onReceived(offerings: Offerings) {
                _currentOffering.value = offerings
                _offeringsError.value = null
            }

            override fun onError(error: PurchasesError) {
                Log.e("RevenueCat", "Error fetching offerings: ${error.message} - ${error.underlyingErrorMessage}")
                _offeringsError.value = "${error.message}\nUnderlying: ${error.underlyingErrorMessage ?: "None"}"
            }
        })
    }

    fun refreshProStatus() {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                hasEntitlement = customerInfo.entitlements["lovi_pro"]?.isActive == true
                publishProStatus()
            }

            override fun onError(error: PurchasesError) {
                Log.e("RevenueCat", "Error fetching customer info: \${error.message}")
            }
        })
    }
}
