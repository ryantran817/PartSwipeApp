# PartSwipe (CS3443)

## Description

PartSwipe is a native Android application that reimagines browsing for vehicle parts as a Tinder-style swipe experience. Users can swipe through a deck of part listings (vehicle type, condition, price, description, and photo), save the ones they're interested in, and post their own listings for sale. The app follows a strict Model-View-Controller architecture with all data persisted locally to CSV files — there is no backend, server, or network dependency, and no login/authentication flow (single local user).

## Contributors

- Ryan Tran
- Sean Harrison
- Jan Pfeiffer Dommaschk
- Kenneth Acosta

## MVC architecture:

Native Android app (Android SDK + XML layouts), MVC architecture:

- **Model** (`src/main/java/com/partswipe/model/`) - `Part`, `User`, `DataManager`.
  CSV persistence in internal storage, seeded on first launch from
  `assets/seed_data/`.
- **View** (`src/main/java/com/partswipe/view/` + `res/layout/`) - Activities
  and XML layouts. Flow: `PhoneStart` -> `AppHome` -> `Swiping`/`Saved`/`Post`/
  `Profile`, sharing a bottom nav bar (`bottom_nav_bar.xml`).
- **Controller** (`src/main/java/com/partswipe/controller/`) - `PartController`,
  the go-between for Views and the Model.

## Zero external dependencies

All layouts use framework widgets only (`FrameLayout`, `LinearLayout`,
`ListView`, `ImageButton`, etc.) - no AndroidX, no ConstraintLayout, no
RecyclerView. `dependencies {}` in `build.gradle` is intentionally empty, so
the build needs no library downloads and no AAR resource merging. If you add
a dependency later, you'll need `android.useAndroidX=true` in
`gradle.properties` and a Gradle/AGP version pairing that actually supports
it (this project is pinned to Gradle 8.7 + AGP 8.5.0).

**Project location matters:** keep this folder outside of any
cloud-synced directory (OneDrive, Google Drive, Dropbox). Sync clients lock
and touch files mid-build and have caused real build failures during this
project's development. A plain local path (`C:\dev\PartSwipe`,
`~/dev/PartSwipe`) is the safe choice.

---

## One-time setup

Regardless of which IDE you use below, you need:

- A **JDK** (17 recommended)
- The **Android SDK command-line tools** - either standalone, or bundled
  inside Android Studio (installing Android Studio once, even if you don't
  use it as your editor, is the easiest way to get these)
- `ANDROID_HOME` set to your SDK location if it isn't already

Confirm your AVD (emulator) exists:

```powershell
# Windows (PowerShell)
& "$env:ANDROID_HOME\emulator\emulator.exe" -list-avds
```

```bash
# macOS / Linux
$ANDROID_HOME/emulator/emulator -list-avds
```

If nothing is listed, create one through Android Studio's Device Manager
(Tools > Device Manager > Create Device), or via `avdmanager` on the command
line. Any recent phone-sized system image works.

---

## Build & run

Pick whichever matches your setup. Android Studio is the smoothest since
it's purpose-built for Android; IntelliJ and VS Code both work fine too but
lean more on the command-line steps.

### Option A - Android Studio

1. `File > Open` and select this folder.
2. Let Gradle sync (first sync will download nothing external, since there
   are no dependencies - it should be fast).
3. Pick your AVD from the device dropdown and hit Run (green triangle), or
   just use the terminal commands from Option C below, in Android Studio's
   built-in Terminal tab.

### Option B - IntelliJ IDEA

IntelliJ (Ultimate edition) can open and run Android projects directly via
its bundled Android plugin - Community edition's Android support is
limited, so the command-line route (Option C) is more reliable there.

1. `File > Open` and select this folder.
2. If prompted, enable the **Android** plugin: `Settings/Preferences >
Plugins > search "Android" > Install/Enable`, then restart.
3. Point IntelliJ at your SDK: `Settings/Preferences > Languages &
Frameworks > Android SDK`, set it to the same SDK path as `ANDROID_HOME`.
4. Let Gradle sync, then either use a generated Run configuration or fall
   back to Option C's commands from IntelliJ's built-in Terminal tab.

### Option C - VS Code, or any plain terminal

This works from any editor - VS Code, a bare terminal, whatever - since it
doesn't rely on IDE-specific Android tooling at all, just Gradle and `adb`.

**Windows (PowerShell):**

```powershell
# 1. Start the emulator (leave this running in its own window)
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd PartSwipeEmulator

# 2. From this project folder, build + install + launch
cd C:\dev\PartSwipe
.\gradlew installDebug; adb shell am start -n com.partswipe/.view.PhoneStartActivity
```

**macOS / Linux (bash/zsh):**

```bash
# 1. Start the emulator (leave this running in its own terminal/tab)
$ANDROID_HOME/emulator/emulator -avd PartSwipeEmulator

# 2. From this project folder, build + install + launch
cd ~/dev/PartSwipe
./gradlew installDebug && adb shell am start -n com.partswipe/.view.PhoneStartActivity
```

(Windows uses `;` to chain commands regardless of the first one's exit code;
macOS/Linux uses `&&` so the second only runs if the first succeeds - the
practical effect while iterating is the same.)

If you're using VS Code, installing the "Android iOS Emulator" or a Gradle
extension can add convenience buttons, but neither is required - the
`gradlew` commands above are all you actually need.

### Jumping straight to a screen

Swap the activity name to launch directly into whatever you're working on,
skipping the manual tap-through:

```
.view.PhoneStartActivity   - fake phone home screen (launcher)
.view.AppHomeActivity      - PartSwipe's Start Swiping / Close App screen
.view.SwipingActivity      - the swipe deck
.view.SavedActivity        - saved parts list
.view.PostActivity         - post a new part
.view.ProfileActivity      - user profile
```

### Fast edit-and-check loop

For most XML/Java edits, just re-run the install+launch line above - no
clean or emulator restart needed:

```powershell
.\gradlew installDebug; adb shell am start -n com.partswipe/.view.SwipingActivity
```

If an image swap doesn't seem to show up, add a clean first (Gradle
occasionally caches drawable bytes even when the file changed):

```powershell
.\gradlew clean
.\gradlew installDebug; adb shell am start -n com.partswipe/.view.SwipingActivity
```

---

## Emulator management

```powershell
# List all AVDs
& "$env:ANDROID_HOME\emulator\emulator.exe" -list-avds

# Start
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd PartSwipeEmulator
# The app may appear as an android icon, please click on the icon to begin ^

# Wipe the emulator back to factory (clears ALL apps/photos, not just PartSwipe)
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd PartSwipeEmulator -wipe-data

# Confirm a device is connected
adb devices

# Reboot the running emulator (useful if media/files aren't refreshing)
adb reboot

# Power off from the command line
adb -s emulator-5554 emu kill
```

(macOS/Linux: same commands, just call `$ANDROID_HOME/emulator/emulator` and
`./gradlew` instead of the PowerShell/`.bat` forms.)

---

## PartSwipe's own app data

The app's CSV files live in **internal storage on the device**, copied
there from `assets/seed_data/` on first launch - not in your project folder
on your PC. `assets/` is baked into the APK and is read-only at runtime, so
nothing the app does will ever write back into your local `assets/` folder;
you have to go through `adb` to inspect what the running app has actually
stored.

```powershell
# Uninstall just PartSwipe - forces a fresh copy of the seed CSV on next launch
adb uninstall com.partswipe

# Read the live parts.csv off the device
adb shell run-as com.partswipe cat files/parts.csv

# List everything in the app's internal storage
adb shell run-as com.partswipe ls files/

# Pull the whole internal storage folder down to your computer
adb shell run-as com.partswipe tar -cf /sdcard/partswipe_files.tar files/
adb pull /sdcard/partswipe_files.tar C:\dev\
```

Re-run `adb uninstall com.partswipe` any time you edit `assets/seed_data/
parts.csv` or `user.csv` directly - otherwise the app keeps using whatever
copy it already has in internal storage and won't see your edits.

---

## Uploading a photo (Post page)

The Post page opens the system photo picker, which on a stock emulator
starts out completely empty (no Google account, no photos). Two ways to get
a test image in front of it:

### Option 1 - drag and drop (quick, GUI-only)

Drag an image file from Windows Explorer / Finder straight onto the running
emulator window. It lands in the emulator's Downloads folder and is usually
picked up automatically. Then in the app: tap the upload box on the Post
page, choose Photos, and select it.

### Option 2 - adb push (scriptable, no GUI needed)

```powershell
# 1. Push the file into the emulator's Downloads folder
adb push "C:\path\to\your\image.png" /sdcard/Download/image.png

# 2. Force the media scanner to notice it, so it shows up in the picker
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/image.png
```

Then in the app: Post page > tap the upload box > Photos > select the image
you just pushed > fill out the rest of the form > tap Post.

If it still doesn't show up in the picker, a full `adb reboot` forces a
media rescan.

### Verifying the post actually saved

```powershell
adb shell run-as com.partswipe cat files/parts.csv
```

Your new part should appear as the last row, with an `image` column
pointing at an absolute path like
`/data/user/0/com.partswipe/files/img_1234567890.jpg` - that's the copy
`DataManager.saveImage()` made in internal storage, distinct from whatever
seed-photo paths (`part_images/...`) the original CSV rows use.

---

## Debugging

```powershell
# Live scrolling log while the app runs - shows crash stack traces
adb logcat

# Filtered to just this app's own output
adb logcat | Select-String "partswipe"        # PowerShell
adb logcat | grep partswipe                    # macOS/Linux

# Screenshot the emulator to your computer
adb shell screencap -p /sdcard/screen.png
adb pull /sdcard/screen.png C:\dev\screen.png   # PowerShell
adb pull /sdcard/screen.png ~/dev/screen.png    # macOS/Linux
```

---

## Troubleshooting notes

- **"No connected devices!"** - the emulator isn't running or hasn't
  finished booting. Start it and wait for the home screen before building.
- **AAPT "attribute ... not found" errors** - almost always means an
  AndroidX/ConstraintLayout dependency crept back into `build.gradle`. This
  project intentionally has none; if you need one, you'll also need
  `android.useAndroidX=true` in `gradle.properties`.
- **Old image still showing after a swap** - run `.\gradlew clean` before
  reinstalling; Gradle sometimes caches drawable bytes by timestamp.
- **CSV edits not showing up in the app** - `assets/` is only copied to
  internal storage on first launch. Run `adb uninstall com.partswipe` to
  force a fresh copy after editing seed CSVs directly.
- **IntelliJ Community can't find Android run options** - this is expected;
  use the command-line steps in Option C instead of hunting for a Run
  configuration.

---

## Requirements

- No internet access is required to build or run PartSwipe. All data is stored and read locally via CSV files seeded from `assets/seed_data/` — there is no backend, server, or network call anywhere in the app.
- JDK 17 and the Android SDK command-line tools (see "One-time setup" above) are the only external requirements.

---

## PartSwipe UML

![PartSwipe UML](PartSwipeUML.png)
