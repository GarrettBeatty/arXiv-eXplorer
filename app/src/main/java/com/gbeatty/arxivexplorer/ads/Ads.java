package com.gbeatty.arxivexplorer.ads;

import android.app.Activity;
import android.content.Context;

import androidx.preference.PreferenceManager;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.privacy.ConsentRegion;
import com.gbeatty.arxivexplorer.privacy.Statistics;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentInformation.ConsentStatus;
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.ArrayList;
import java.util.List;

/**
 * Starts Google ads, after asking for consent where the law requires it (Europe and the UK).
 * The consent message itself is written in the AdMob console, under Privacy &amp; messaging.
 * Does nothing at all while the user has ads switched off. Main thread only.
 */
public final class Ads {

    private static final List<Runnable> waiting = new ArrayList<>();
    private static boolean ready = false;

    private Ads() {
    }

    public static boolean isEnabled(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(context.getString(R.string.ad_key), true);
    }

    public static void start(Activity activity) {
        if (ready || !isEnabled(activity)) return;

        ConsentInformation consent = UserMessagingPlatform.getConsentInformation(activity);
        Context context = activity.getApplicationContext();
        consent.requestConsentInfoUpdate(activity,
                new ConsentRequestParameters.Builder().build(),
                () -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity,
                            formError -> onConsentKnown(context, consent));
                },
                requestError -> onConsentKnown(context, consent));

        // Consent from an earlier session counts straight away.
        startIfAllowed(context, consent);
    }

    /**
     * Whether settings must offer a way to change the consent choice.
     */
    public static boolean isPrivacyChoiceRequired(Context context) {
        return UserMessagingPlatform.getConsentInformation(context).getPrivacyOptionsRequirementStatus()
                == PrivacyOptionsRequirementStatus.REQUIRED;
    }

    public static void showPrivacyChoices(Activity activity, Runnable onAnswered) {
        Context context = activity.getApplicationContext();
        UserMessagingPlatform.showPrivacyOptionsForm(activity, formError -> {
            if (formError != null) return;
            Statistics.forgetChoice(context);
            onAnswered.run();
        });
    }

    /**
     * Runs the action once ads may be loaded, which can be never.
     */
    static void whenReady(Runnable action) {
        if (ready) action.run();
        else if (!waiting.contains(action)) waiting.add(action);
    }

    static boolean isReady() {
        return ready;
    }

    static void forget(Runnable action) {
        waiting.remove(action);
    }

    private static void onConsentKnown(Context context, ConsentInformation consent) {
        Statistics.update(context);
        startIfAllowed(context, consent);
    }

    private static void startIfAllowed(Context context, ConsentInformation consent) {
        if (ready || !consent.canRequestAds()) return;
        if (consent.getConsentStatus() != ConsentStatus.OBTAINED && ConsentRegion.adsNeedConsent()) return;
        ready = true;
        new Thread(() -> MobileAds.initialize(context)).start();
        for (Runnable action : new ArrayList<>(waiting)) action.run();
        waiting.clear();
    }
}
