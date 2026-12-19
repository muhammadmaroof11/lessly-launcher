# Lessly Launcher

Independent Android fork of [Minimo](https://github.com/VaibhavLakhera/minimo-launcher/tree/7805508) 1.39.0, based on commit 7805508. The upstream MIT license is included. This build uses the free software flavor and its own package ID, com.minimo.launcher.personal. It has no paid plan. The new controls are in English. Android 8 or later is required.

## Set up Home

The clock and battery ring are on by default. Tap the time for alarms or the date for the calendar. Long-press empty space and choose **Customization** to change the time format or hide the battery ring or buttons. In a short window the regular clock replaces the ring to leave room for your apps.

On the welcome screen, leave **Show quick buttons** off for a plain Home screen, or turn it on to add Phone, All apps and Camera along the bottom. You can always swipe up to see all apps.

<img src="docs/welcome.png" width="250" alt="Fresh installation with Show quick buttons switched off above Get Started">

To change this later, long-press empty space on Home and open **Customization → Show quick buttons**. Long-press a button to choose an app, a pinned shortcut, a favorite contact or a new calendar event. Choose **Restore default** to clear an assignment. Hiding the row preserves its assignments. Updating from an older version keeps your current layout.

## Choose a background

Long-press empty space on Home, open **Customisation** and scroll to **Background**.

- **Phone** shows the current Android wallpaper, including live wallpapers. **Open live wallpapers** opens Android’s chooser or your phone’s wallpaper picker, depending on the device. Applying a wallpaper there changes it system-wide. Some phones need a live wallpaper provider installed.
- **Photo** opens the Android image picker. Lessly keeps one resized copy in private storage and fills the screen with a centre crop. Select **Change photo** to replace it or **Remove copy** to delete it and return to a plain background. The original stays in your gallery.
- **Aurora** draws a moving gradient in Lessly. It pauses when you leave the launcher, turn on battery saver or disable Android animations. Selecting Aurora enables light text for contrast.

Selecting a background turns on Home if both surfaces were off. Use the Home and drawer switches to choose where it appears. Turn both off for a plain screen. **Dim Wallpaper** and the light text switch help with contrast. Selecting a source turns off the original **Set Wallpaper to Theme Colour** option, which can overwrite Android’s wallpaper.

## Daily open limit

1. Open **All Apps**, long-press a personal app, and choose **Delay and limits**.
2. Set **Maximum opens per day** to a number from 1 to 999. Tap **Save**. Leave it blank or use zero to turn it off. You do not need Accessibility for this feature.
3. The number beside the app is the number of successful launches through Lessly today over the maximum. Favorites, search results, Hidden Apps and launcher shortcuts share the same total for that package. Canceling a countdown or failing to launch does not spend an open.
4. When you reach the limit, select **Go back**, or use **Need access?** for an emergency. Give a reason of at least 21 characters, excluding leading and trailing spaces, then tap **Open once**. The explanation is discarded. Only the count and date are saved. A new reason is needed for each extra launch.
5. The count resets at local midnight. Changing the maximum keeps today’s previous count. Time limits, launch delays and scheduled blocks remain independent.

These are voluntary controls for launches through Lessly. Opening an app from Android Recents, notifications, external links or a different launcher does not count. Protected system apps, the default dialer and other profiles are excluded.

## Add a favorite contact

1. Long-press a bottom button and select **Favorite contact**.
2. Enter the name and number or tap **Choose from contacts** to pick one number. The selected label appears on Home. Use a recognizable name.
3. Select **Open dialer** to review the number before calling, **Write a text** to open a draft, or **One-tap call** to call immediately. Save the button. Only the last option asks for Phone access.
4. Test with **Open dialer** before switching to direct calls. Check the saved number, especially on shared devices. The number is a local copy and must be edited if it changes. A dual-SIM phone may ask which SIM to use.

The launcher does not request access to your whole address book, call history or SMS inbox. If you decline or revoke Phone access, direct calling falls back to the dialer. The direct-call option accepts regular numbers with at least seven digits and no service codes, pauses or extensions.

## Set up one game

1. Transfer the signed Lessly-Launcher.apk to the phone. Install it, then open Lessly Launcher. Android may ask to let the app you used to open the file install packages. Only proceed if you trust the file. You can turn that permission off afterward.
2. Long-press a blank area of the home screen for Settings. Choose **App limits and quiet hours**, search for the game, then tap its name. You can also long-press an app in the drawer and choose **Delay and limits**.
3. For a quick test enter **5** seconds and **1** minute. Tap **Open Accessibility** and enable **Lessly Focus timer** only if you understand and agree to the access. The plain Lessly Launcher service is for screen locking. No notification, device admin or usage-data permission is needed for this timer.
4. Return to the editor, confirm the timer says it is on, and tap **Save**. If Android closed the editor while you were in Settings, reopen it and verify both fields. Leave the optional controls off. Under **Set default launcher**, choose **Lessly Launcher** so Home returns you here.
5. Launch the game from the app drawer. After five seconds, tap Launch. Play for about 20 seconds, go Home, and wait a little. Reopen and play for another 40 seconds. Check that the phone returns Home at one total minute and refuses a relaunch. Check that other apps still open normally.
6. Change the test values to whatever delay and daily minutes you agree on. Time already counted today still counts. Zero or blank disables each setting. Settings are always editable. No PIN, remote control or lockout.

## What each option does

- **Launch delay** is attached to a Lessly launcher entry. It affects favorites, drawer, hidden-list launches and matching gesture shortcuts. Other entry points such as Android Recents, links, or other launchers can bypass this countdown.
- **Daily limit** counts foreground time for that app from when enabled, in multiple sessions. It uses local midnight and returns Home at the cap. It does not terminate the game or save its state. It is a voluntary limit, not an Android system restriction. Foreground detection uses app package names, so the same app in multiple profiles may be indistinguishable to the timer. Configure personal-profile apps only.
- **Remind me** shows a brief in-app toast once per continuous session, without forcing you to leave. Some Android versions or games suppress toasts.
- **Block during focus hours** is a recurring daily interval, which may cross midnight. The launcher checks even with Accessibility off. Leaving an already-open app requires the timer.
- **Hold notifications** uses Android notification access to snooze new, clearable alerts during those hours. Android may still sound an alert before snoozing it. Ongoing alerts and notifications labeled as calls, alarms, navigation, media or services are skipped. Changing a rule will not release alerts already snoozed. The filter does not save message contents or maintain a separate inbox.
- Rules and daily totals are stored on the device. Lessly retains optional online weather functionality. There is no remote monitoring. The timer does not request access to window contents. Android's Accessibility and Notification access are sensitive, optional permissions. See [Google's guidance](https://support.google.com/android/answer/12623953) if Android restricts them.

## Troubleshooting and undo

If the timer is disabled, the phone stops its service, the phone restarts, or Android misses a window change, counting can pause. Test again after a lock/unlock cycle. Multi-window, overlays and battery-saving settings can affect accuracy. If the timer is unavailable or unreliable, keep the launch delay and use Android Settings → Digital Wellbeing → App timers for the daily cap where available.

To undo, disable the timer and notification access in Android Settings, then select your old launcher under Apps → Default apps → Home app. Uninstalling or clearing app data removes local choices and totals.

## Build and update

Use the Android SDK 37.0, build tools 36.0.0 and Gradle 9.5.0 with a compatible JDK. Set ANDROID_HOME to the SDK. Run `gradle :app:testFossDebugUnitTest :app:assembleFossRelease` from this project. Sign the unsigned APK with Android SDK apksigner and the original private key to update without uninstalling. Keep the key and password private. The APK alone is enough to install.
