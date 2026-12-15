# Egypt Trains 10.5 (versionCode 75) — how this build was made

Built 2026-12-14. Base: EgyptTrains-10.3-7c76c7ef.apk (versionCode 73, versionName 10.3).
The page source of truth is `assets/trains.html` inside the 10.3 APK, not the loose
trains.html from 12 Dec.

## What changed from 10.3

Page (`assets/trains.html`), settings sheet only:
- credit line «تصميم التطبيق: المهندس شاهر صفوت» (English: «Designed by Eng. Shaher Safwat»)
- two tiles, «تواصل» (WhatsApp) and «مشاركة التطبيق», 175.5 x 92 px each, 10 px gap, radius 14
- the install-from-outside-the-store note
- an inline red error line under the tiles (`#shareErr`) that appears when the share fails,
  and stays (localStorage `tt_share_err`) until a share succeeds
- `#setSheet` now scrolls (`overflow-y:auto`); its drag-to-close handler only starts from the
  header (`.grabwrap`, `.x`, `h3`), so dragging the body scrolls instead of closing the sheet
- two new icons `#i-whatsapp` (filled) and `#i-share` (stroke)

Dex, new classes:
- `com.instinct.trains.ShareKit` — `shareApk(Context,String,String)` builds
  `content://com.instinct.trains.exports/<name>` from `ApplicationInfo.sourceDir`, sends it
  with `ACTION_SEND` + `EXTRA_STREAM` + `FLAG_GRANT_READ_URI_PERMISSION` + `createChooser`,
  returns `ok:direct:<bytes>:<path>` or `direct:<reason>`; `openUrlPkg(Context,String,String)`
  opens a URL in one package and returns false if nothing took it
- `com.instinct.trains.ApkProvider` — serves the installed APK at that authority:
  `getType` = application/vnd.android.package-archive, `openFile` = the installed file,
  `query` = `_display_name` (the path segment) and `_size`
- `Bridge` gained two `@JavascriptInterface` wrappers, `openUrlPkg` and `shareApkDirect`,
  which forward to ShareKit

Manifest: one added element
`<provider android:name="com.instinct.trains.ApkProvider" android:authorities="com.instinct.trains.exports" android:exported="false" android:grantUriPermissions="true"/>`

Nothing else changed: resources.arsc, the icon, the launcher activity, the alarm receiver and
the other three assets files are the same content as 10.3.

## Pipeline

    java -jar apktool_2.9.3.jar d -f -o dec EgyptTrains-10.3.apk     # decode
    # edit dec/assets/trains.html, dec/AndroidManifest.xml, dec/smali/..., dec/apktool.yml
    java -jar ecj-3.33.0.jar -source 8 -target 8 \
         -bootclasspath android-34/android.jar -d out java/com/instinct/trains/*.java
    d8 --min-api 21 --lib android-34/android.jar --output dex out/com/instinct/trains/*.class
    java -jar baksmali-2.5.2.jar d dex/classes.dex -o sm2
    cp sm2/com/instinct/trains/*.smali dec/smali/com/instinct/trains/   # ShareKit, ApkProvider
    java -jar apktool_2.9.3.jar b dec -o build-unsigned.apk
    zipalign -p -f 4 build-unsigned.apk aligned.apk
    apksigner sign --ks EgyptTrains-release.jks --ks-key-alias egypttrains ...

ShareKit and ApkProvider are compiled Java, never hand-written smali, so every framework
descriptor is the one javac resolved against android.jar. Do not call `Intent.setClipData`
anywhere: 135 of the work-hours app died on a hand-written descriptor for it.

## Signing — read this before the next build

The old `EgyptTrains-release.keystore` password was lost with its sandbox and could not be
recovered (26 candidate passwords tried). This build is signed with a NEW key,
`EgyptTrains-release.jks`, alias `egypttrains`. The keystore and its passwords are kept outside
this repository. Because the signature changed, 10.3 must be uninstalled
once before 10.4 installs. The app stores only settings, so nothing is lost.

## Bumping the version

Two places, together:
- `dec/apktool.yml` → `versionCode` / `versionName`
- `dec/assets/trains.html` → `var APP_VER="10.5";` — the shared file name is
  `EgyptTrains-<APP_VER>.apk`, so this is the name the receiving app shows.

## Tests

`test.mjs` serves the assets out of the built APK and drives them in Chrome with a stubbed
`window.AndroidAlarm`: geometry of both tiles in light and dark, one tap → exactly one
`shareApkDirect` call with the APK name, double tap inside 700 ms → still one call, failure
token → visible inline error that survives a reload, WhatsApp chain (whatsapp → w4b → tel),
English labels, sheet scrollability and the drag guard. `shot_ok.mjs` renders the
post-share screenshots.
