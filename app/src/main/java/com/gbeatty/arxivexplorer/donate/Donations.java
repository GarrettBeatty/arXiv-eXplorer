package com.gbeatty.arxivexplorer.donate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClient.BillingResponseCode;
import com.android.billingclient.api.BillingClient.ProductType;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryProductDetailsParams.Product;
import com.android.billingclient.api.QueryPurchasesParams;
import com.gbeatty.arxivexplorer.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Donations through Google Play. They unlock nothing, so a finished one is used up ("consumed")
 * right away. That confirms it to Google, which otherwise refunds it after three days, and lets
 * people donate the same amount again.
 */
public final class Donations {

    /**
     * Products as set up in the Play Console, smallest amount first.
     */
    private static final String[] PRODUCTS = {
            "donate_1", "donate_2", "donate_3", "donate_5", "donate_8", "donate_13"};

    // The first two names are from older versions: people who said "do not ask again" stay unasked.
    private static final String KEY_STARTS = "donate";
    private static final String KEY_ASK_AGAIN = "askagain";
    private static final String KEY_STARTED_DONATION = "donation_started";
    private static final int STARTS_BETWEEN_REMINDERS = 10;

    private final Activity activity;
    private final SharedPreferences preferences;
    private BillingClient billing;

    public Donations(Activity activity) {
        this.activity = activity;
        preferences = PreferenceManager.getDefaultSharedPreferences(activity);
        // A slow payment may have gone through since, so finish it. Everyone else is left alone.
        if (preferences.getBoolean(KEY_STARTED_DONATION, false)) {
            connect(this::finishOpenPurchases, () -> {
            });
        }
    }

    public void destroy() {
        if (billing != null) billing.endConnection();
        billing = null;
    }

    /**
     * Reminds people of donations now and then, until they say not to.
     */
    public void remindSometimes() {
        int starts = preferences.getInt(KEY_STARTS, 0);
        preferences.edit().putInt(KEY_STARTS, starts + 1).apply();
        if (starts == 0 || starts % STARTS_BETWEEN_REMINDERS != 0
                || !preferences.getBoolean(KEY_ASK_AGAIN, true)) return;

        new AlertDialog.Builder(activity)
                .setTitle(R.string.donate_title)
                .setMessage(R.string.donate_message)
                .setPositiveButton(R.string.donate_yes, (dialog, which) -> {
                    stopReminders();
                    showAmounts();
                })
                .setNegativeButton(R.string.donate_not_now, null)
                .setNeutralButton(R.string.donate_never, (dialog, which) -> stopReminders())
                .show();
    }

    private void stopReminders() {
        preferences.edit().putBoolean(KEY_ASK_AGAIN, false).apply();
    }

    /**
     * Asks Google Play for the amounts, in the user's own currency, and lets the user pick one.
     */
    public void showAmounts() {
        connect(this::queryAmounts, () -> toast(R.string.donate_unavailable));
    }

    private void queryAmounts() {
        List<Product> products = new ArrayList<>();
        for (String id : PRODUCTS) {
            products.add(Product.newBuilder().setProductId(id).setProductType(ProductType.INAPP).build());
        }
        billing.queryProductDetailsAsync(
                QueryProductDetailsParams.newBuilder().setProductList(products).build(),
                (result, answer) -> onMainThread(() -> showChooser(answer.getProductDetailsList())));
    }

    private void showChooser(List<ProductDetails> found) {
        List<ProductDetails> donations = new ArrayList<>();
        for (ProductDetails product : found) {
            if (product.getOneTimePurchaseOfferDetails() != null) donations.add(product);
        }
        if (donations.isEmpty()) {
            toast(R.string.donate_unavailable);
            return;
        }
        Collections.sort(donations, (a, b) -> Long.compare(priceOf(a), priceOf(b)));

        String[] prices = new String[donations.size()];
        for (int i = 0; i < prices.length; i++) {
            prices[i] = donations.get(i).getOneTimePurchaseOfferDetails().getFormattedPrice();
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.donate_choose)
                .setItems(prices, (dialog, which) -> buy(donations.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static long priceOf(ProductDetails product) {
        return product.getOneTimePurchaseOfferDetails().getPriceAmountMicros();
    }

    private void buy(ProductDetails product) {
        if (billing == null) return;
        ProductDetailsParams.Builder item = ProductDetailsParams.newBuilder().setProductDetails(product);
        String offer = product.getOneTimePurchaseOfferDetails().getOfferToken();
        if (offer != null) item.setOfferToken(offer);

        preferences.edit().putBoolean(KEY_STARTED_DONATION, true).apply();
        billing.launchBillingFlow(activity, BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(Collections.singletonList(item.build()))
                .build());
    }

    private void onPurchasesUpdated(BillingResult result, List<Purchase> purchases) {
        int code = result.getResponseCode();
        if (code == BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) finish(purchase);
        } else if (code == BillingResponseCode.ITEM_ALREADY_OWNED) {
            // An earlier donation was paid but not finished. Finishing it allows a new one.
            finishOpenPurchases();
        } else if (code != BillingResponseCode.USER_CANCELED) {
            toast(R.string.donate_failed);
        }
    }

    private void finishOpenPurchases() {
        if (billing == null) return;
        billing.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build(),
                (result, purchases) -> onMainThread(() -> {
                    for (Purchase purchase : purchases) {
                        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) finish(purchase);
                    }
                    if (result.getResponseCode() == BillingResponseCode.OK && purchases.isEmpty()) {
                        preferences.edit().putBoolean(KEY_STARTED_DONATION, false).apply();
                    }
                }));
    }

    private void finish(Purchase purchase) {
        if (billing == null) return;
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
            toast(R.string.donate_pending);
            return;
        }
        billing.consumeAsync(
                ConsumeParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build(),
                (result, token) -> onMainThread(() -> {
                    if (result.getResponseCode() == BillingResponseCode.OK) toast(R.string.donate_thanks);
                }));
    }

    private void connect(Runnable onConnected, Runnable onFailed) {
        if (billing != null && billing.isReady()) {
            onConnected.run();
            return;
        }
        if (billing != null) billing.endConnection();
        billing = BillingClient.newBuilder(activity)
                .setListener((result, purchases) -> onMainThread(() -> onPurchasesUpdated(result, purchases)))
                .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .enableAutoServiceReconnection()
                .build();
        billing.startConnection(new BillingClientStateListener() {
            private boolean answered;

            @Override
            public void onBillingSetupFinished(@NonNull BillingResult result) {
                onMainThread(() -> {
                    if (answered) return;
                    answered = true;
                    if (result.getResponseCode() == BillingResponseCode.OK) onConnected.run();
                    else onFailed.run();
                });
            }

            @Override
            public void onBillingServiceDisconnected() {
                // The library reconnects by itself.
            }
        });
    }

    /**
     * Google Play answers on any thread, and possibly after the screen is gone.
     */
    private void onMainThread(Runnable action) {
        activity.runOnUiThread(() -> {
            if (billing != null && !activity.isFinishing() && !activity.isDestroyed()) action.run();
        });
    }

    private void toast(int text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }
}
