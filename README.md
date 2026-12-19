<img src="docs/lessly.png" width="72" alt="Lessly Launcher logo">

# Lessly Launcher

An Android home screen for anyone who picks up their phone to check the time and ends up scrolling. Keep a favorite contact one tap away, pause before opening a distracting app, or set a daily limit on minutes and opens.

**[Download the Android APK](https://github.com/muhammadmaroof11/lessly-launcher/releases/latest/download/Lessly-Launcher.apk)** · [Release notes and checksum](https://github.com/muhammadmaroof11/lessly-launcher/releases/latest) · [Setup guide](SETUP.md)

Android 8.0 or newer. Free and open source, based on [Minimo](https://github.com/VaibhavLakhera/minimo-launcher). No account or subscription required.

<p align="center">
  <a href="https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4">
    <img src="docs/demo.gif" width="640" alt="Watch the Lessly Launcher walkthrough. Preview of the home screen, app search and five-second launch delay.">
  </a>
</p>

[**Watch the walkthrough (2:25)**](https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4) · [Download MP4](https://raw.githubusercontent.com/muhammadmaroof11/lessly-launcher/d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4) · [English subtitles](docs/demo.en.srt)

[0:26 · Home and quick buttons](https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4#t=26) · [1:06 · Game delays and time limits](https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4#t=66) · [1:38 · Daily opens](https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4#t=98) · [2:02 · One extra open](https://cdn.jsdelivr.net/gh/muhammadmaroof11/lessly-launcher@d70bfa0fb10c9f2a2cf095577064fd2daf4be29a/docs/demo.mp4#t=122)

## Try it on your phone

Open `Lessly-Launcher.apk` on your phone to install it. You can try Lessly before making it your default Home app. To start small, swipe up, long-press one app and choose **Delay and limits**. Set a five-second delay and tap **Save**.

If you're updating from Minimo Focus, install Lessly over your existing app to keep your settings. The app ID and signing key are unchanged.

<p align="center">
  <img src="docs/home.png" width="23%" alt="Home with a live battery ring and a favorite contact">
  <img src="docs/aurora.png" width="23%" alt="Home with the built-in Aurora background">
  <img src="docs/actions.png" width="23%" alt="Long-press menu for a Home button">
  <img src="docs/contact.png" width="23%" alt="Contact setup showing the direct-call option with a fictional number">
</p>

## Make Home your own
- **Background** — Long-press empty space, open **Customization** and choose **Phone** for the current Android wallpaper, **Photo** for a private image or **Aurora** for a gently moving background. Home and drawer visibility are independent.
- **Clock** — The ring shows remaining battery. Tap the time to open alarms or the date to open your calendar. Clock visibility, alignment, format, battery ring and quick buttons are in **Settings → Customization**.
- **Quick buttons** — Turn on **Show quick buttons** during setup or later in **Customization** to add Phone, All apps and Camera. Long-press a button to replace it with a favorite contact, an app or shortcut, or a new calendar event. Choose **Restore default** to remove the assignment.
- **Favorite contacts** — Pick one number using the system picker or enter a name and number manually. Choose a prefilled dialer, a text draft or a direct call. Direct calls require your explicit choice and Android Phone permission. Texts always open a composer for review.
- **App limits** — Long-press an app and choose **Delay and limits**. Assign a delay in seconds and a daily total in minutes. Add a session reminder, scheduled block or quiet hours if you want them. Zero or blank turns a numeric limit off.

## Daily opens

Long-press an app in **All Apps**, choose **Delay and limits**, and set **Maximum opens per day**. A count such as **3/5** appears to the right of the app name. Blank or zero disables the cap.

<p align="center">
  <img src="docs/opens.png" width="32%" alt="All Apps with one of five daily opens used beside Glow Tap">
  <img src="docs/emergency.png" width="32%" alt="Emergency open with a private reason required for one extra launch">
</p>

When you run out of opens, choose **Need access?** and enter a reason of at least 21 characters to launch once more. Lessly discards the explanation. The counter includes extra launches, so it can show **6/5**. Each additional launch needs a new reason.

Counts reset at local midnight. Only launches through Lessly count. Links, notifications, Recents and other launchers can bypass the count. Separate time limits and scheduled blocks still apply. [See how the limits work](SETUP.md#daily-open-limit).

## Permissions and limitations

App limits and quick buttons are optional. The launcher does not request full contacts or call-log access. Each chosen contact name and number is saved locally until replaced, reset or cleared. It does not automatically follow edits to your address book. Check the number before enabling one-tap calling.

**Lessly Focus timer** uses Android Accessibility window-change events to identify the foreground package and return Home at the limit. The service does not request the screen hierarchy. Daily totals are local. **Notification access** lets the filter snooze ordinary alerts during the chosen hours. The filter does not save message contents. The upstream weather widget can use the internet.

Limits support voluntary self-management. The launch countdown applies inside the launcher. Android may interrupt foreground detection, particularly with overlays, battery restrictions or multiple profiles. An alarm or alert can sound before Android snoozes it. Read the [setup and verification guide](SETUP.md) before relying on limits.

## Build

Use Android Studio, JDK 17 or newer compatible with Gradle 9.5, and Android SDK Platform 37. From the repository root run the following with the bundled Gradle wrapper. On Windows use `gradlew.bat`.

```sh
./gradlew :app:testFossDebugUnitTest :app:assembleFossDebug
```

The debug APK is in `app/build/outputs/apk/foss/debug/`. A release build needs its own signing key. Keep keys outside version control. The application ID is `com.minimo.launcher.personal`, separate from upstream Minimo. Builds signed by different keys cannot upgrade each other in place.

## Contributing

[Report a Lessly Launcher bug](https://github.com/muhammadmaroof11/lessly-launcher/issues/new). Include your Android version, the Lessly Launcher version, steps to reproduce the problem, and what you expected and saw. Please use fictional phone numbers in examples and remove personal information from screenshots and logs.

## Credits

Based on [Minimo 1.39.0](https://github.com/VaibhavLakhera/minimo-launcher/tree/78055089af5df7a48e30a7621fe9f83ac7906ba9). Distributed under the [MIT license](LICENSE). The upstream project and its maintainers are independent of this fork. The original store listings and donation links belong to upstream Minimo.
