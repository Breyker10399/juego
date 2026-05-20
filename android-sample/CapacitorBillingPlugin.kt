package com.vml.puzzle.androidsample

import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.PluginMethod
import android.app.Activity
import com.android.billingclient.api.SkuDetails
import org.json.JSONArray
import org.json.JSONObject
import com.getcapacitor.JSObject

@CapacitorPlugin(name = "BillingPlugin")
class CapacitorBillingPlugin : Plugin() {
    private var helper: PlayBillingHelper? = null

    override fun load() {
        val activity: Activity = bridge.activity
        helper = PlayBillingHelper(activity, object: PlayBillingHelper.PurchaseListener{
            override fun onPurchaseConsumed(purchase: com.android.billingclient.api.Purchase) {
                val ret = JSObject()
                ret.put("productId", purchase.skus.joinToString(","))
                notifyListeners("purchaseCompleted", ret)
            }
            override fun onPurchaseFailed(result: com.android.billingclient.api.BillingResult) {
                val r = JSObject()
                r.put("code", result.responseCode)
                r.put("msg", result.debugMessage)
                notifyListeners("purchaseFailed", r)
            }
        })
    }

    @PluginMethod
    fun queryProducts(call: PluginCall){
        val products = call.getArray("products") ?: JSONArray()
        val list = mutableListOf<String>()
        for(i in 0 until products.length()) list.add(products.getString(i))
        helper?.querySkuDetails(list){ skus ->
            val arr = JSONArray()
            skus.forEach{ s -> val o = JSONObject(); o.put("productId", s.sku); o.put("title", s.title); o.put("price", s.price); arr.put(o) }
            val out = JSObject()
            out.put("products", arr)
            call.resolve(out)
        }
    }

    @PluginMethod
    fun buy(call: PluginCall){
        val productId = call.getString("productId") ?: run{ call.reject("missing productId"); return }
        helper?.querySkuDetails(listOf(productId)){ skus ->
            val s = skus.firstOrNull()
            if(s!=null) { helper?.launchPurchaseFlow(s); call.resolve() }
            else call.reject("product not found")
        }
    }
}
