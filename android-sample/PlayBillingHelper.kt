package com.vml.puzzle.androidsample

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import android.util.Log

/**
 * Ejemplo sencillo de helper para Google Play Billing Library (Kotlin)
 * Copia este archivo dentro del módulo Android (app/src/main/java/...) de tu proyecto Capacitor.
 */
class PlayBillingHelper(private val activity: Activity, private val listener: PurchaseListener) : PurchasesUpdatedListener {
    private val billingClient: BillingClient

    init {
        billingClient = BillingClient.newBuilder(activity)
            .enablePendingPurchases()
            .setListener(this)
            .build()
        startConnection()
    }

    private fun startConnection(){
        billingClient.startConnection(object: BillingClientStateListener{
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                Log.d("PlayBillingHelper","Setup finished: ${billingResult.responseCode}")
            }
            override fun onBillingServiceDisconnected() { Log.w("PlayBillingHelper","Disconnected") }
        })
    }

    fun querySkuDetails(skuList: List<String>, callback: (List<SkuDetails>) -> Unit){
        val params = SkuDetailsParams.newBuilder().setSkusList(skuList).setType(BillingClient.SkuType.INAPP).build()
        billingClient.querySkuDetailsAsync(params){ billingResult, skuDetailsList ->
            if(billingResult.responseCode == BillingClient.BillingResponseCode.OK){
                callback(skuDetailsList ?: emptyList())
            } else { callback(emptyList()) }
        }
    }

    fun launchPurchaseFlow(skuDetails: SkuDetails){
        val flowParams = BillingFlowParams.newBuilder().setSkuDetails(skuDetails).build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if(billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null){
            purchases.forEach { p ->
                // Notar: en producción debes verificar el recibo en servidor antes de entregar consumibles
                if(p.isAcknowledged.not()){
                    val consumeParams = ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
                    billingClient.consumeAsync(consumeParams){ br, token ->
                        if(br.responseCode == BillingClient.BillingResponseCode.OK){ listener.onPurchaseConsumed(p) }
                    }
                } else {
                    listener.onPurchaseConsumed(p)
                }
            }
        } else {
            listener.onPurchaseFailed(billingResult)
        }
    }

    interface PurchaseListener{
        fun onPurchaseConsumed(purchase: Purchase)
        fun onPurchaseFailed(result: BillingResult)
    }
}
