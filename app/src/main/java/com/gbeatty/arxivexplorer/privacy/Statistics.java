package com.gbeatty.arxivexplorer.privacy;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.google.android.ump.ConsentInformation.ConsentStatus;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

/**
 * Decides whether usage statistics and crash reports may be sent. The manifest keeps both off until
 * {@link #update} allows them. The switch in the settings decides, if it was ever used. Otherwise
 * they are on where no consent is needed, and where it is, only after the consent message was
 * answered with yes.
 */
public final class Statistics {

    private static final String KEY_CHOICE = "send_statistics";

    /**
     * Purposes in the consent message that cover statistics: storing information on the device,
     * measuring how content performs, and understanding audiences. See the IAB TCF standard.
     */
    private static final int[] PURPOSES = {1, 8, 9};

    private Statistics() {
    }

    /**
     * False in builds without google-services.json, which cannot send anything.
     */
    public static boolean isAvailable(Context context) {
        return !FirebaseApp.getApps(context).isEmpty();
    }

    public static boolean isAllowed(Context context) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        if (preferences.contains(KEY_CHOICE)) return preferences.getBoolean(KEY_CHOICE, false);

        int status = UserMessagingPlatform.getConsentInformation(context).getConsentStatus();
        if (status == ConsentStatus.NOT_REQUIRED) return !ConsentRegion.statisticsNeedConsent();
        return status == ConsentStatus.OBTAINED
                && coversStatistics(preferences.getString("IABTCF_PurposeConsents", ""));
    }

    public static void setAllowed(Context context, boolean allowed) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(KEY_CHOICE, allowed).apply();
        update(context);
    }

    /**
     * To be called when the consent message was answered again: the newest answer counts.
     */
    public static void forgetChoice(Context context) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().remove(KEY_CHOICE).apply();
        update(context);
    }

    public static void update(Context context) {
        if (!isAvailable(context)) return;
        boolean allowed = isAllowed(context);
        FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(allowed);
        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        crashlytics.setCrashlyticsCollectionEnabled(allowed);
        // Reports from before a yes must not be sent afterwards.
        if (!allowed) crashlytics.deleteUnsentReports();
    }

    /**
     * @param purposeConsents one digit for each purpose, 1 for yes
     */
    static boolean coversStatistics(String purposeConsents) {
        for (int purpose : PURPOSES) {
            if (purposeConsents.length() < purpose || purposeConsents.charAt(purpose - 1) != '1') return false;
        }
        return true;
    }
}
