# Minimo Focus

An independent Android launcher based on [Minimo](https://github.com/VaibhavLakhera/minimo-launcher) by Vaibhav Lakhera and contributors. It keeps the text-first home screen and adds optional limits for distracting apps, plus quick access to people and everyday tasks. No subscription or account required.

<p align="center">
  <a href="https://cdn.jsdelivr.net/gh/muhammadmaroof11/minimo-focus@95f928963feb58e99442ef690af3e7beb2b51e3c/docs/demo.mp4">
    <img src="docs/demo.gif" width="640" alt="Watch the 38-second Minimo Focus demo with narration. See a five-second launch delay, a daily game limit and quick buttons on Home.">
  </a>
</p>

[**Watch the 38-second demo**](https://cdn.jsdelivr.net/gh/muhammadmaroof11/minimo-focus@95f928963feb58e99442ef690af3e7beb2b51e3c/docs/demo.mp4) · [Download MP4](https://raw.githubusercontent.com/muhammadmaroof11/minimo-focus/master/docs/demo.mp4) · [English subtitles](docs/demo.en.srt)

See what happens when you reach a one-minute daily limit and try to open the game again. The countdown runs in real time. Gameplay is sped up.

[**Download Minimo Focus for Android**](https://github.com/muhammadmaroof11/minimo-focus/releases/latest) · Android 8.0 or newer

Choose the **.apk** file under **Assets** and open it on your phone. You can try Minimo Focus before making it your default Home app. See the [setup guide](SETUP.md) for optional permissions and app limits.

<p align="center">
  <img src="docs/home.png" width="23%" alt="Home with a live battery ring and a favorite contact">
  <img src="docs/aurora.png" width="23%" alt="Home with the built-in Aurora background">
  <img src="docs/actions.png" width="23%" alt="Long-press menu for a Home button">
  <img src="docs/contact.png" width="23%" alt="Contact setup showing the direct-call option with a fictional number">
</p>

## Start on Home
- **Background** — Long-press empty space, open **Customisation** and choose **Phone** for the current Android wallpaper, **Photo** for a private image or **Aurora** for a gently moving background. Home and drawer visibility are independent.

- **Clock** — The ring shows remaining battery. Tap the time to open alarms or the date to open your calendar. Clock visibility, alignment, format, battery ring and quick buttons are in **Settings → Customization**.
- **Quick buttons** — Turn on **Show quick buttons** during setup or later in **Customization** to add Phone, All apps and Camera. Long-press a button to replace it with a favorite contact, an app or shortcut, or a new calendar event. Choose **Restore default** to remove the assignment.
- **Favorite contacts** — Pick one number using the system picker or enter a name and number manually. Choose a prefilled dialer, a text draft or a direct call. Direct calls require your explicit choice and Android Phone permission. Texts always open a composer for review.
- **App limits** — Long-press an app and choose **Delay and limits**. Assign a delay in seconds and a daily total in minutes. Add a session reminder, scheduled block or quiet hours if you want them. Zero or blank turns a numeric limit off.

## Permissions and limitations

All new controls are optional. The launcher does not request full contacts or call-log access. Each chosen contact name and number is saved locally until replaced, reset or cleared. It does not automatically follow edits to your address book. Check the number before enabling one-tap calling.

**Minimo Focus timer** uses Android Accessibility window-change events to identify the foreground package and return Home at the limit. The service does not request the screen hierarchy. Daily totals are local. **Notification access** lets the filter snooze ordinary alerts during the chosen hours. The filter does not save message contents. The upstream weather widget can use the internet.

Limits support voluntary self-management. The launch countdown applies inside the launcher. Android may interrupt foreground detection, particularly with overlays, battery restrictions or multiple profiles. An alarm or alert can sound before Android snoozes it. Read the [setup and verification guide](SETUP.md) before relying on limits.

## Build

Use Android Studio, JDK 17 or newer compatible with Gradle 9.5, and Android SDK Platform 37. From the repository root run the following with the bundled Gradle wrapper. On Windows use `gradlew.bat`.

```sh
./gradlew :app:testFossDebugUnitTest :app:assembleFossDebug
```

The debug APK is in `app/build/outputs/apk/foss/debug/`. A release build needs its own signing key. Keep keys outside version control. The application ID is `com.minimo.launcher.personal`, separate from upstream Minimo. Builds signed by different keys cannot upgrade each other in place.

## Contributing

[Report a Minimo Focus bug](https://github.com/muhammadmaroof11/minimo-focus/issues/new). Include your Android version, the Minimo Focus version, steps to reproduce the problem, and what you expected and saw. Please use fictional phone numbers in examples and remove personal information from screenshots and logs.

## Credits

Based on [Minimo 1.39.0](https://github.com/VaibhavLakhera/minimo-launcher/tree/78055089af5df7a48e30a7621fe9f83ac7906ba9). Distributed under the [MIT license](LICENSE). The upstream project and its maintainers are independent of this fork. The original store listings and donation links belong to upstream Minimo.
