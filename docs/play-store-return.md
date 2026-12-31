# Getting arXiv eXplorer back on Google Play

Google removed the listing (`com.gbeatty.arxiv`) in April 2024 because the Data safety form was missing.
The code in this version is ready to be built for Google Play. The steps below still have to be done by the owner.

## What is left to do

1. **Upload key.** Google keeps the key that signs the app for users. To upload, you also need your own upload key.
   If it is lost, request a reset in Play Console under the app signing settings. Google must approve it.
2. **Version number.** This version is 4.2.0, number 50. The last known release was number 49.
   Checked in Play Console on 31 December 2026: 49 is still the highest. fastlane raises the number by itself if
   Google Play already has it.
3. **Privacy policy.** The text is in `privacy.md`. Once this branch is merged and the project website works, it is
   served at `https://arxiv.beatty.codes/privacy/`. Use that link in the Data safety form and for the AdMob consent message, which cannot be
   saved without it. The app links to it in the settings.
4. **Data safety form.** Draft answers are below.
5. **Other forms in Play Console.** Expect to be asked about ads (yes, the app has them), the advertising ID
   (yes, for ads and analytics), content rating, target audience, and possibly others. Play Console shows the exact list.
6. **Ads.** Put the real AdMob IDs in `~/.gradle/gradle.properties` on the computer that builds the release:

   ```
   ADMOB_APP_ID=...
   ADMOB_BANNER_ID=...
   ```

   Without them the release shows Google's test ads and earns nothing. Never commit the real IDs.
7. **Consent message for Europe.** The app can show one, but it has to be created and published in AdMob under
   "Privacy & messaging". Google requires a certified consent message for personalized ads in the EEA, the UK
   and Switzerland. Until it is published, the app shows no ads and sends no statistics there.
8. **Analytics and crash reports.** Turn on Google Analytics for the Firebase project first (Project settings,
   Integrations). Then download `google-services.json` from Firebase and put it in `app/`.
   It is private to you and is ignored by git. Without it the app works but sends no analytics or crash reports.
9. **Donations.** The products `donate_1`, `donate_2`, `donate_3`, `donate_5`, `donate_8` and `donate_13` must
   exist and be active in Play Console. Until then the app says that donations are not available.
10. **Test before release.** Upload to the internal testing track first. Check there: a donation with a test account,
    real ads, the consent message, and an update from version 4.1.1 on a real phone.
11. **Listing.** The screenshots are from 2018 and should be replaced.

Google asks for Android 16 (API 36) or newer as the target. This version targets API 37. It also uses Play Billing 9.

## Building and uploading the release

[fastlane](https://fastlane.tools) does it all. Install it once with `brew install fastlane`, then:

| Command | What it does |
|---|---|
| `fastlane android bundle` | Runs the tests, builds and signs. Uploads nothing to Google Play |
| `fastlane android check` | The same, and asks Google Play whether the upload would be accepted. Publishes nothing |
| `fastlane android internal` | The same, and uploads to the internal test track |

Moving a version from the internal test track to everyone is done by hand in Play Console, on purpose.
Google's forms (Data safety and the others) also have to be filled in there.

fastlane needs these private files in `~/.googleplay-arxiv` (or the folder named in `ARXIV_KEY_FOLDER`):

- `upload.keystore` and `upload_password`: the upload key, under the name `upload`, and its password.
- `play-service-account.json`: lets fastlane talk to Google Play. Create a service account with a JSON key in Google
  Cloud, then invite its email address in Play Console under "Users and permissions". Give it access to this app only,
  with permission to release to testing tracks.

It also stops if `app/google-services.json` or the real AdMob IDs are missing. Never commit any of these.

## Data safety: DRAFT answers

> **These are drafts. Check each one yourself before you submit: you are responsible for the answers.**
> They are based on the code and on what Google publishes about its libraries, read on 31 December 2026.
> They assume that ads, analytics, crash reports and donations are all switched on, as planned.

**General questions**

| Question | Draft answer | Why |
|---|---|---|
| Does the app collect or share user data? | Yes | Through the ads, analytics and crash report libraries |
| Is all data encrypted in transit? | Yes | Google states this for its libraries, and the app uses only https |
| Can users create an account? | No | There are no accounts |
| Can users ask for their data to be deleted? | No | Answer "yes" only if you offer a real way to find and delete the data |

**Data types**

| Data type | Collected | Shared | Purpose | Comes from |
|---|---|---|---|---|
| Approximate location | Yes | Yes | Advertising, analytics, fraud prevention | Ads and analytics (from the internet address) |
| App interactions | Yes | Yes | Advertising, analytics, fraud prevention | Ads and analytics |
| Crash logs | Yes | Yes | Analytics, advertising, fraud prevention | Crash reports and ads |
| Diagnostics | Yes | Yes | Analytics, advertising, fraud prevention | Crash reports and ads |
| Device or other IDs | Yes | Yes | Advertising, analytics, fraud prevention | Ads, analytics and crash reports |
| In-app search history | Yes | No | App functionality (required) | Search words go to arXiv to get results |
| Purchase history | Yes | No | Analytics | Analytics records in-app purchases (donations) automatically |

"Shared" is yes where Google's ads library shares the data. Analytics and crash reports alone would normally count as
a service working for you.

**Points to check**

- *Required or optional?* Users can switch off ads, and also usage statistics and crash reports, in the settings.
  Neither runs while switched off, so everything except search words is answered as optional.
- *Search words:* they go to arXiv to get results. The app does not store them, and does not send them to analytics
  itself. Listed as collected to be on the safe side.
- *Favorites, downloads, read papers and settings:* they stay on the phone, so they need no answer.
- *Card details:* Google Play handles them and the app never sees them.
- *Feedback:* it opens the user's own email app, and the user chooses to send it.
- *Extra features:* turning on Google Signals, or linking Analytics to Google Ads, can change these answers.

Sources:
[ads](https://developers.google.com/admob/android/privacy/play-data-disclosure),
[Firebase](https://firebase.google.com/docs/android/play-data-disclosure),
[analytics](https://support.google.com/analytics/answer/11582702),
[the form](https://support.google.com/googleplay/android-developer/answer/10787469),
[consent](https://support.google.com/admob/answer/13554116),
[target version](https://support.google.com/googleplay/android-developer/answer/11926878).
