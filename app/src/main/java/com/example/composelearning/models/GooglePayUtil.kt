package com.example.composelearning.models

import android.app.Activity
import android.util.Log
import com.google.android.gms.wallet.AutoResolveHelper
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.PaymentsClient
import com.google.android.gms.wallet.Wallet
import com.google.android.gms.wallet.WalletConstants
import org.json.JSONArray
import org.json.JSONObject

object GooglePayUtil {
    // Configuration constants
    private const val TAG = "GooglePayUtil"
    private const val CURRENCY_CODE = "USD"
    private const val COUNTRY_CODE = "US"
    private const val MERCHANT_NAME = "Jasper Disc"
    private const val MERCHANT_ID = "acct_1RqvIM1OWr0NeFMT"
    private const val LOAD_PAYMENT_DATA_REQUEST_CODE = 991
    private const val STRIPE_PUBLISHABLE_KEY = "pk_test_51RqvIM1OWr0NeFMT0vxGN7dVd5wukLEiEq7PFGDnHBQkku4haRdf1rKvQCzGEzB9Jxld3L2zSjlm2ij5U4A7SOn500XhqUsIIe"
    private const val STRIPE_API_VERSION = "2022-11-15"

    // Payment networks and methods
    private val ALLOWED_CARD_NETWORKS = listOf("AMEX", "DISCOVER", "JCB", "MASTERCARD", "VISA")
    private val ALLOWED_AUTH_METHODS = listOf("PAN_ONLY", "CRYPTOGRAM_3DS")

    /**
     * Creates a configured PaymentsClient for Google Pay
     */
    fun createPaymentsClient(activity: Activity): PaymentsClient {
        return Wallet.getPaymentsClient(
            activity,
            Wallet.WalletOptions.Builder()
                .setEnvironment(WalletConstants.ENVIRONMENT_TEST) // Use ENVIRONMENT_PRODUCTION for live
                .build()
        )
    }

    /**
     * Checks if Google Pay is available and ready
     */
    fun checkGooglePayAvailability(
        paymentsClient: PaymentsClient,
        callback: (Boolean) -> Unit
    ) {
        try {
            val requestJson = buildBaseRequest()
                .put("allowedPaymentMethods", JSONArray().put(baseCardPaymentMethod()))
                .toString()

            val request = IsReadyToPayRequest.fromJson(requestJson)

            paymentsClient.isReadyToPay(request)
                .addOnCompleteListener { task ->
                    callback(task.isSuccessful && task.result == true)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Google Pay availability check failed", e)
                    callback(false)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error building Google Pay request", e)
            callback(false)
        }
    }

    /**
     * Launches Google Pay payment sheet
     */
    fun launchPayment(
        paymentsClient: PaymentsClient,
        activity: Activity,
        amount: String,
        onError: (Exception) -> Unit = { e -> Log.e(TAG, "Google Pay error", e) }
    ) {
        try {
            val paymentDataRequest = buildPaymentDataRequest(amount)
            val request = PaymentDataRequest.fromJson(paymentDataRequest.toString())

            AutoResolveHelper.resolveTask(
                paymentsClient.loadPaymentData(request),
                activity,
                LOAD_PAYMENT_DATA_REQUEST_CODE
            )
        } catch (e: Exception) {
            onError(e)
        }
    }

    // ============ Private Helper Methods ============

    private fun buildPaymentDataRequest(amount: String): JSONObject {
        return buildBaseRequest().apply {
            put("merchantInfo", buildMerchantInfo())
            put("transactionInfo", buildTransactionInfo(amount))
            put("allowedPaymentMethods", JSONArray().put(baseCardPaymentMethod()))
        }
    }

    private fun buildBaseRequest() = JSONObject()
        .put("apiVersion", 2)
        .put("apiVersionMinor", 0)

    private fun buildMerchantInfo() = JSONObject()
        .put("merchantName", MERCHANT_NAME)
        .put("merchantId", MERCHANT_ID)

    private fun buildTransactionInfo(amount: String) = JSONObject()
        .put("totalPrice", amount)
        .put("totalPriceStatus", "FINAL")
        .put("currencyCode", CURRENCY_CODE)
        .put("countryCode", COUNTRY_CODE)

    private fun baseCardPaymentMethod(): JSONObject {
        return JSONObject().apply {
            put("type", "CARD")
            put("parameters", JSONObject().apply {
                put("allowedAuthMethods", JSONArray(ALLOWED_AUTH_METHODS))
                put("allowedCardNetworks", JSONArray(ALLOWED_CARD_NETWORKS))
            })
            put("tokenizationSpecification", buildTokenizationSpec())
        }
    }

    private fun buildTokenizationSpec(): JSONObject {
        return JSONObject().apply {
            put("type", "PAYMENT_GATEWAY")
            put("parameters", JSONObject().apply {
                put("gateway", "stripe")
                put("stripe:version", STRIPE_API_VERSION)
                put("stripe:publishableKey", STRIPE_PUBLISHABLE_KEY)
            })
        }
    }
    fun isReadyToPayRequest(): IsReadyToPayRequest {
        val requestJson = buildBaseRequest()
            .put("allowedPaymentMethods", JSONArray().put(baseCardPaymentMethod()))
            .toString()
        return IsReadyToPayRequest.fromJson(requestJson)
    }

    fun getPaymentDataRequest(amount: String): JSONObject {
        return buildPaymentDataRequest(amount)
    }
    fun parsePaymentData(paymentData: PaymentData?, bookingAmount: String): PaymentResult? {
        if (paymentData == null) return null

        return try {
            val paymentInfo = paymentData.toJson()
            Log.d("GooglePay", "Raw payment data: $paymentInfo")
            val json = JSONObject(paymentInfo)

            // Parse token - this is the most important part
            val paymentMethodData = json.getJSONObject("paymentMethodData")
            val tokenizationData = paymentMethodData.getJSONObject("tokenizationData")
            val token = tokenizationData.getString("token")

            PaymentResult(
                token = token,
                amount = bookingAmount, // Use the amount passed from your app state
                rawData = paymentInfo,
                paymentMethod = "Google Pay",
                currency = "USD" // You know this from your app configuration
            )
        } catch (e: Exception) {
            Log.e("GooglePay", "Error parsing payment data", e)
            null
        }
    }
}

