package com.gbeatty.arxivexplorer;

import android.content.Intent;
import androidx.test.rule.ActivityTestRule;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import com.gbeatty.arxivexplorer.settings.SettingsActivity;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import tools.fastlane.screengrab.Screengrab;
import tools.fastlane.screengrab.UiAutomatorScreenshotStrategy;
import tools.fastlane.screengrab.locale.LocaleTestRule;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(JUnit4.class)
public class SettingsScreenshots {

    @ClassRule
    public static final LocaleTestRule localeTestRule = new LocaleTestRule();

    @BeforeClass
    public static void setUp() {
        Screengrab.setDefaultScreenshotStrategy(new UiAutomatorScreenshotStrategy());
    }

    @Rule
    public ActivityTestRule<SettingsActivity> activityRule
            = new ActivityTestRule<>(
            SettingsActivity.class,
            true,     // initialTouchMode
            false);   // launchActivity. False to customize the intent

    @Test
    public void takeSettingsScreenshots() {
        Intent intent = new Intent();

        activityRule.launchActivity(intent);

        WaifForUIUpdate.waifForWithId(R.id.toolbar);

        Screengrab.screenshot("settings");

        onView(withText(R.string.pref_title_dashboard_preferences)).perform(click());

        WaifForUIUpdate.waifForWithId(R.id.toolbar);

        Screengrab.screenshot("settings_dashboard");
    }
}
