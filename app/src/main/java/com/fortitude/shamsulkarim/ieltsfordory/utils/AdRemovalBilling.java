package com.fortitude.shamsulkarim.ieltsfordory.utils;

import android.app.Activity;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.Collections;
import java.util.List;

/**
 * One-time "remove ads" purchase. Replaces the retired AIDL billing library,
 * which Play no longer accepts.
 */
public class AdRemovalBilling implements PurchasesUpdatedListener {

    public static final String PRODUCT_ID = "com.fortitude.shamsulkarim.toefl.adremove";
    private static final String PREF_PURCHASED = "cb";

    private final SharedPreferences preferences;
    private Activity activity;
    private BillingClient billingClient;
    private ProductDetails productDetails;

    public AdRemovalBilling(Activity activity, SharedPreferences preferences) {
        this.activity = activity;
        this.preferences = preferences;
    }

    public void start() {
        billingClient = BillingClient.newBuilder(activity)
                .setListener(this)
                .enablePendingPurchases(
                        PendingPurchasesParams.newBuilder()
                                .enableOneTimeProducts()
                                .build())
                .build();
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryProduct();
                    queryOwnedPurchases(false);
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
            }
        });
    }

    public void launchPurchase() {
        if (activity == null || billingClient == null || !billingClient.isReady()) {
            toast("Billing is not ready yet. Try again.");
            return;
        }
        if (productDetails == null) {
            toast("This purchase is not available right now.");
            queryProduct();
            return;
        }

        BillingFlowParams.ProductDetailsParams product = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build();
        BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(Collections.singletonList(product))
                .build();
        BillingResult result = billingClient.launchBillingFlow(activity, flowParams);
        if (result.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryOwnedPurchases(true);
        }
    }

    public void end() {
        if (billingClient != null) {
            billingClient.endConnection();
        }
        activity = null;
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, List<Purchase> purchases) {
        int code = billingResult.getResponseCode();
        if (code == BillingClient.BillingResponseCode.OK) {
            handlePurchases(purchases, true);
        } else if (code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryOwnedPurchases(true);
        }
    }

    private void queryProduct() {
        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build();
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(product))
                .build();
        billingClient.queryProductDetailsAsync(params, (billingResult, detailsResult) -> {
            if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK
                    || detailsResult == null
                    || detailsResult.getProductDetailsList().isEmpty()) {
                return;
            }
            productDetails = detailsResult.getProductDetailsList().get(0);
        });
    }

    private void queryOwnedPurchases(boolean announce) {
        if (billingClient == null || !billingClient.isReady()) {
            return;
        }
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build();
        billingClient.queryPurchasesAsync(params, (billingResult, purchases) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, announce);
            }
        });
    }

    private void handlePurchases(List<Purchase> purchases, boolean announce) {
        if (purchases == null) {
            return;
        }
        for (Purchase purchase : purchases) {
            if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
                continue;
            }
            if (!purchase.getProducts().contains(PRODUCT_ID)) {
                continue;
            }
            preferences.edit().putInt(PREF_PURCHASED, 1).apply();
            if (!purchase.isAcknowledged() && billingClient != null) {
                AcknowledgePurchaseParams acknowledge = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.getPurchaseToken())
                        .build();
                billingClient.acknowledgePurchase(acknowledge, billingResult -> {
                });
            }
            if (announce && activity != null) {
                activity.runOnUiThread(() ->
                        Toast.makeText(activity, "Purchased", Toast.LENGTH_SHORT).show());
            }
        }
    }

    private void toast(String message) {
        if (activity != null) {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        }
    }
}
