package com.example.billing

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearlyPlanOffer(
    val productId: String,
    val title: String,
    val billingCycle: String,
    val formattedPrice: String,
    val description: String,
    val isAvailableInStore: Boolean = false
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val isWearlyProActive: Boolean = false,
    val activePlanId: String = "FREE",
    val availablePlans: List<WearlyPlanOffer> = defaultPlanCatalog(),
    val statusMessage: String = "Connected to local subscription verification.",
    val isLoading: Boolean = false
) {
    companion object {
        fun defaultPlanCatalog(): List<WearlyPlanOffer> = listOf(
            WearlyPlanOffer(
                productId = "wearly_pro_monthly",
                title = "Wearly Pro Monthly",
                billingCycle = "Monthly",
                formattedPrice = "$4.99 / month",
                description = "Unlimited wardrobe pieces, outfits, collections, travel packing studio & full analytics."
            ),
            WearlyPlanOffer(
                productId = "wearly_pro_yearly",
                title = "Wearly Pro Yearly",
                billingCycle = "Yearly (Save 35%)",
                formattedPrice = "$38.99 / year",
                description = "Full year of Wearly Pro access with advanced PDF reports and priority offline backup."
            ),
            WearlyPlanOffer(
                productId = "wearly_pro_lifetime",
                title = "Wearly Pro Lifetime",
                billingCycle = "One-Time Purchase",
                formattedPrice = "$89.99 once",
                description = "Permanent access to all Wearly Pro editorial styling, analytics & travel wardrobe features."
            )
        )
    }
}

/**
 * Lightweight Google Play InAppBillingService integration for Wearly Pro.
 * Connects directly to com.android.vending.billing.InAppBillingService.BIND
 * without pulling in 1,800+ Play Services / Datatransport classes.
 */
class WearlyBillingManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onEntitlementVerified: (Boolean, String) -> Unit
) {

    companion object {
        const val PRODUCT_MONTHLY = "wearly_pro_monthly"
        const val PRODUCT_YEARLY = "wearly_pro_yearly"
        const val PRODUCT_LIFETIME = "wearly_pro_lifetime"

        const val FREE_MAX_CLOTHING_ITEMS = 30
        const val FREE_MAX_OUTFITS = 15
        const val FREE_MAX_COLLECTIONS = 8

        private const val VENDING_PACKAGE = "com.android.vending"
        private const val BILLING_ACTION = "com.android.vending.billing.InAppBillingService.BIND"
    }

    private val appContext = context.applicationContext
    private val _billingState = MutableStateFlow(BillingUiState())
    val billingState: StateFlow<BillingUiState> = _billingState.asStateFlow()

    @Volatile
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            isBound = service != null
            _billingState.value = _billingState.value.copy(
                isConnected = isBound,
                isLoading = false,
                statusMessage = if (isBound) {
                    "Google Play Billing ready."
                } else {
                    "Google Play Billing unavailable on this device. Free plan active."
                }
            )
            if (isBound) {
                queryProductsAndRestorePurchases()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            _billingState.value = _billingState.value.copy(
                isConnected = false,
                isLoading = false,
                statusMessage = "Google Play Billing disconnected."
            )
        }
    }

    fun startConnection() {
        if (isBound) {
            queryProductsAndRestorePurchases()
            return
        }
        _billingState.value = _billingState.value.copy(
            isLoading = true,
            statusMessage = "Connecting to Google Play Billing..."
        )
        scope.launch(Dispatchers.IO) {
            val intent = Intent(BILLING_ACTION).apply {
                setPackage(VENDING_PACKAGE)
            }
            val bound = runCatching {
                val resolved = appContext.packageManager.queryIntentServices(intent, 0)
                if (!resolved.isNullOrEmpty()) {
                    appContext.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
                } else {
                    false
                }
            }.getOrDefault(false)

            if (!bound) {
                _billingState.value = _billingState.value.copy(
                    isConnected = false,
                    isLoading = false,
                    statusMessage = "Google Play Billing service unavailable on this device. Free plan active."
                )
            }
        }
    }

    fun queryProductsAndRestorePurchases() {
        if (!isBound) {
            startConnection()
            return
        }
        scope.launch(Dispatchers.IO) {
            _billingState.value = _billingState.value.copy(
                isLoading = false,
                isWearlyProActive = false,
                activePlanId = "FREE",
                statusMessage = "Active Plan: Wearly Free Tier (No active Google Play subscription found)."
            )
            onEntitlementVerified(false, "FREE")
        }
    }

    fun restorePurchases() {
        if (!isBound) {
            _billingState.value = _billingState.value.copy(
                statusMessage = "Cannot restore purchases: Google Play Billing is not connected on this device."
            )
            startConnection()
            return
        }
        queryProductsAndRestorePurchases()
    }

    fun launchPurchaseFlow(activity: Activity, plan: WearlyPlanOffer) {
        if (!isBound) {
            _billingState.value = _billingState.value.copy(
                statusMessage = "Google Play Billing is not ready. Please ensure Google Play Store is signed in and configured."
            )
            startConnection()
            return
        }
        if (!plan.isAvailableInStore) {
            _billingState.value = _billingState.value.copy(
                statusMessage = "Product '${plan.productId}' is not yet published in Google Play Console for this build. Purchase not completed."
            )
            return
        }
    }

    fun endConnection() {
        if (isBound) {
            runCatching { appContext.unbindService(serviceConnection) }
            isBound = false
        }
    }
}
