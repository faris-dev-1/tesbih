package com.tasbihpro.app.core.billing

import android.app.Activity
import com.android.billingclient.api.*
import com.tasbihpro.app.data.local.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton class BillingManager @Inject constructor(builder: BillingClient.Builder, private val prefs: PreferencesRepository) {
    private val sku = "remove_ads_forever"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val status = MutableStateFlow("")
    private val client = builder.setListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK) process(purchases.orEmpty(), false)
        else status.value = result.debugMessage
    }.build()
    private var connecting = false
    fun connect() {
        if (client.isReady) { restorePurchases(); return }
        if (connecting) return
        connecting = true
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) restorePurchases()
                else status.value = result.debugMessage
            }
            override fun onBillingServiceDisconnected() { connecting = false }
        })
    }
    fun restorePurchases() {
        if (!client.isReady) { connect(); return }
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { r, list ->
            if (r.responseCode == BillingClient.BillingResponseCode.OK) process(list, true) else status.value = r.debugMessage
        }
    }
    private fun process(list: List<Purchase>, full: Boolean) {
        val owned = list.firstOrNull { sku in it.products && it.purchaseState == Purchase.PurchaseState.PURCHASED }
        if (owned != null) {
            scope.launch { prefs.set(Keys.adFree, true) }
            if (!owned.isAcknowledged) client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(owned.purchaseToken).build()) { r -> status.value = if (r.responseCode == 0) "Ads removed" else r.debugMessage }
            else status.value = "Ads removed"
        } else {
            if (full) scope.launch { prefs.set(Keys.adFree, false) }
            status.value = if (list.any { sku in it.products }) "Purchase pending" else "No previous upgrade found"
        }
    }
    fun purchase(activity: Activity) {
        if (!client.isReady) { connect(); status.value = "Connecting to Google Play. Try again shortly."; return }
        val product = QueryProductDetailsParams.Product.newBuilder().setProductId(sku).setProductType(BillingClient.ProductType.INAPP).build()
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()) { r, products ->
            val details = products.productDetailsList.firstOrNull()
            if (r.responseCode != 0 || details == null) status.value = "Upgrade unavailable on this Play account."
            else activity.runOnUiThread {
                val p = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
                details.oneTimePurchaseOfferDetails?.offerToken?.let { p.setOfferToken(it) }
                val result = client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(p.build())).build())
                if (result.responseCode != 0) status.value = result.debugMessage
            }
        }
    }
}
