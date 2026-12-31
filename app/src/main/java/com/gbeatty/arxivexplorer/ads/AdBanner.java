package com.gbeatty.arxivexplorer.ads;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.gbeatty.arxivexplorer.BuildConfig;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

/**
 * The one banner of the app. It has its own space above the bottom bar and stays there while the
 * user moves between screens. The space is reserved before the ad arrives, so nothing jumps, and
 * the ad fades in. It is reloaded only when the width changes, for example after a rotation.
 */
public final class AdBanner {

    private static final int FADE_MILLIS = 300;
    private static final int MIN_SCREEN_HEIGHT_DP = 480;

    private final Activity activity;
    private final View area;
    private final FrameLayout container;
    private final Runnable load = this::load;
    private AdView adView;
    private int loadedWidth;

    /**
     * @param area      the whole ad area, hidden while there is no ad to show
     * @param container where the ad goes inside the area
     */
    public AdBanner(Activity activity, View area, FrameLayout container) {
        this.activity = activity;
        this.area = area;
        this.container = container;
        // The parent keeps its width even while the ad area is hidden.
        // Views cannot be added during layout, so wait for it to end.
        ((View) area.getParent()).addOnLayoutChangeListener(
                (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    if (right - left != oldRight - oldLeft) area.post(load);
                });
    }

    /**
     * Shows or removes the banner, following the user's setting.
     */
    public void resume() {
        if (Ads.isEnabled(activity)) {
            Ads.whenReady(load);
            if (adView != null) adView.resume();
        } else {
            remove();
        }
    }

    public void pause() {
        Ads.forget(load);
        if (adView != null) adView.pause();
    }

    public void destroy() {
        Ads.forget(load);
        area.removeCallbacks(load);
        remove();
    }

    private void load() {
        View parent = (View) area.getParent();
        int width = parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight();
        if (!Ads.isReady() || !Ads.isEnabled(activity) || activity.isDestroyed()
                || width <= 0 || width == loadedWidth) return;
        remove();
        loadedWidth = width;
        // A phone held sideways has too little height to give any of it to an ad.
        if (activity.getResources().getConfiguration().screenHeightDp < MIN_SCREEN_HEIGHT_DP) return;

        int widthDp = (int) (width / activity.getResources().getDisplayMetrics().density);
        AdSize size = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp);

        container.setMinimumHeight(size.getHeightInPixels(activity));
        area.setVisibility(View.VISIBLE);

        AdView ad = new AdView(activity);
        ad.setAdUnitId(BuildConfig.ADMOB_BANNER_ID);
        ad.setAdSize(size);
        ad.setAlpha(0f);
        ad.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                area.setVisibility(View.VISIBLE);
                ad.animate().alpha(1f).setDuration(FADE_MILLIS);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                // Without an ad (offline, say) give the space back. Keep one that already shows.
                if (ad.getAlpha() == 0f && ad == adView) area.setVisibility(View.GONE);
            }
        });
        adView = ad;
        container.addView(ad, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        ad.loadAd(new AdRequest.Builder().build());
    }

    private void remove() {
        area.setVisibility(View.GONE);
        loadedWidth = 0;
        if (adView == null) return;
        adView.animate().cancel();
        container.removeView(adView);
        adView.destroy();
        adView = null;
    }
}
