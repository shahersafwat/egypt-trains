# Notes for future sessions

## Search card: 11.8 design is the settled one

- 11.9 (versionCode 90) replaced the search card with a native replica of the old HTML card
  (two pills with icons on their outer edges, two separate grey station fields with chevrons,
  the rail outside the fields, the swap circle outside, a full-width button).
- The user tried it and rejected it: he prefers the 11.8 card and asked to keep it.
- **Do not rebuild the old-look card.** Build from the 11.8 card (versionCode 89, in
  EgyptTrains-11.8-source.zip) and change only what he asks for.
- 12.0 (versionCode 91) restores the 11.8 card verbatim; the only difference from 11.8 is the
  version numbers.

## Fixed points he has approved, do not regress

- header: one spec for every control (42dp tall, 14dp radius, card surface + hairline, 6dp gaps),
  date chip reads as information, buttons pinned on the trailing edge (11.5).
- nearest-departure card opens the same train sheet as every other card (11.7).
- settings colour row: all seven swatches fit one row, no scrolling (11.8).
- train-number search shows its own result under the card, with its own empty and not-found
  states (11.6).

## Build

    KEYSTORE=... KS_ALIAS=egypttrains KS_PASS=... KEY_PASS=... bash build.sh

No keystore or password may go into the source archive: the repo is public.

## 12.4 (versionCode 95)
- App name follows the device language: res/values/strings.xml (Arabic) + res/values-en/strings.xml
  ("Egypt Trains"), manifest android:label="@string/app_name". In-app title is unchanged.
- Fare page: Data.farePair now falls back to the reverse direction, like the old app's farePair.
  790 of 1224 fare pairs only had one direction stored, so one way round wrongly said
  "no saved fare". Data.fareOf stays direction-only, as in the old app.
- Reminder notification body names the card's own boarding station (train-number search cards
  start at the train's first stop, not at the route's origin). Key format unchanged.
- Verified on the JVM: all 39,800 ordered station pairs produce the same fare rows as the old
  app's farePair formula, byte for byte (0 diffs).

## 12.5 (versionCode 96)
- Launcher icon replaced. The mark is the user's reference (white tile, black cab, white window,
  red V, black ring at the V's vertex, side panels and rail), re-matted as a real adaptive icon:
  background layer solid white, foreground layer the mark across the 108dp canvas, a rounded-tile
  PNG for pre-26 launchers, and all five densities mdpi..xxxhdpi.
- The mark fills the layer edge to edge the way the reference does, so a launcher that zooms the
  foreground a few percent can shave the roof and the rail ends. Inset the mark a few percent if
  that ever shows up; no redraw needed.
- Icon PNGs are palette-quantised to 16 colours (identical at launcher size, 104KB total for all
  five densities instead of 490KB). APK 258,010 bytes.
- Nothing else changed: the six asset files are byte-identical to 12.4.

## 12.6 (versionCode 97)
- Icon fix. 12.5 drew the mark across the whole 108dp layer, and the launcher on his phone shows
  only the central 72dp, so the roof was clipped and the rail fell outside the tile.
- The mark is now inset: scaled to 252px inside the 432px layer (87.5% of the visible area) and
  centred, so its bounding box sits at x 123..311, y 90..341, well inside the 72..360 safe zone.
- Every launcher preview from now on must be rendered with the safe-zone crop (scale the layer by
  108/72, then crop the centre), not the full canvas. The full-canvas preview is what hid the bug.
- APK 233,434 bytes. Nothing else changed; the six asset files are byte-identical to 12.4/12.5.

## 12.7 (versionCode 98)
- Rail fixed. In 12.5/12.6 the rail under the cab was white, because the background cleanup on the
  reference image flood-filled dark pixels connected to the crop border, and the rail bar touches
  that border, so it was erased along with the store background. Only its outline survived, and at
  launcher size that read as a faint line on a white tile.
- The layer is now built by whitening only what is outside the reference tile's rounded square
  (measured bounds x 5..420, y 7..422, corner radius 140), so everything inside the tile, the black
  rail included, is kept exactly as in the reference.
- Inset unchanged from 12.6: mark 252px tall inside the 432px layer, bbox x 124..319, y 90..341.
- APK 233,434 bytes. Nothing else changed; the six asset files are byte-identical to 12.4-12.6.

## 12.8 (versionCode 99)
- Centring fixed. The mark inside the reference image is not centred in its own tile: its parts
  span x 78..350 (centre 214) and y 5..419 (centre 212), while the tile's centre is 212.5. The
  earlier crops also carried white space on one side, which pushed the mark about 6px right of the
  launcher tile's centre.
- The layer is now cropped to the mark's own box, found from its connected parts (cab 79..349,
  rail 81..347, the two side panels, the centre circle), and pasted centred. Measured in the
  288px launcher tile: content x 61..226, y 18..269, so margins are 61/61 across and 18/18 down,
  and the rail's own centre sits on the same axis.
- APK 233,434 bytes. Nothing else changed; the six asset files are byte-identical to 12.4-12.7.

## 12.9 (versionCode 100)
- About section, two-tile row (Contact / Share app): the 8dp gap between the tiles was set with
  setMargins, which is a physical left margin. The dialog runs RTL, so the margin landed on the
  row's outer left edge instead of between the tiles: the cards touched in the middle and the pair
  sat off-centre, with the right tile flush to the edge. Now a real 8dp spacer View sits between
  the two tiles, both tiles are width 0 with weight 1 and no margins, so the row is exactly
  16dp | tile | 8dp | tile | 16dp in either direction.
- Contact tile uses a WhatsApp glyph (bubble with handset) instead of the plain speech bubble.
- Share tile named the shared file "EgyptTrains-12.3.apk" from a hardcoded string; it now reads
  the app's own versionName at runtime, so the file is named after the build being shared.
- Still open, not touched here: a few inner gaps in Cards.java and MainPage.java use left-only
  margins (4-10dp), the same physical-margin pattern. They are small and the screens look right,
  but in RTL those gaps sit on the far side. Fix the same way if they ever show.
- APK 233,434 bytes. The six asset files are byte-identical to 12.4-12.8.

## 13.0 (versionCode 101)
- Same class of bug as the About tiles, fixed app-wide in one place. Ui.lpm(w,h,l,t,r,b) used
  setMargins, so an asymmetric pair stayed on a physical side. Every asymmetric call in this app
  was written as "gap before this view / gap after it", so the pair is now applied with
  setMarginStart/setMarginEnd: English renders exactly as before, Arabic puts the gap on the
  content side.
- What moves in the train card, in Arabic: the 10dp between the train icon and the name column
  (was landing on the pill side), the stops pill's 4dp (was on its outer edge), the "runs today"
  dot's 6dp (outer edge), the second price chip's 7dp (the two chips were touching), and each
  price chip's 5dp between its seat icon and its text. The same helper is used by the train
  dialog and the fare page, so those rows follow too.
- English is unchanged by construction: start/end resolve to left/right in LTR.
- APK 233,434 bytes. The six asset files are byte-identical to 12.4-12.9.

## 13.1 (versionCode 102)
- New: the app tells you when a newer release exists. On launch it asks the GitHub releases API
  for the latest tag, compares it with the installed versionName, and shows a dismissible bar
  under the route card: "فيه نسخة جديدة X" with a تحديث button that opens the APK download, and a
  cross that hides that version for good (pref upd_skip).
- Offline-safe by construction: the request runs on a daemon thread with 4s connect and read
  timeouts, every failure is swallowed, and the result is cached for 12 hours (pref upd_at), so a
  phone with no internet never waits on it and never retries in a loop.
- Version compare is numeric per component, not lexical: 13.10 > 13.9, 14 > 13.9, 13.0.1 > 13.0.
  Checked with 12 cases on the JVM against the compiled class.
- New permission: android.permission.INTERNET. No runtime prompt; the app is otherwise unchanged
  and fully usable without a network.
- APK 233,434 bytes. The six asset files are byte-identical to 12.4-13.0.

## 13.2 (versionCode 103)
- Close marks were the smallest touch targets in the app: 14dp in the header date chip and in each
  favourite chip, 36dp on the three dialogs, 28dp on the update bar. All raised to a proper hit
  area with the same visual glyph size: 44dp on the dialogs (settings, train, station picker),
  40dp on the update bar, 26dp inside the two chips.
- Nothing else was open from the 12.6-13.0 round: touching cards, WhatsApp contact icon, black
  rail, clipped icon, share filename and the RTL margins all shipped and are present.
- Launcher icon re-measured from the built APK: content box centred at (215.5, 215.5) of the 432
  layer, exactly the layer centre, so the 12.8 centring fix is intact.
- Still small and untouched, for the record: the alert pill is 34dp tall, the swap button 38dp,
  the star 42dp, the sort chip 36dp. They are labelled controls, not bare crosses, so they were
  left alone rather than resized under him.
- APK 233,434 bytes. The six asset files are byte-identical to 12.4-13.1.

## 13.3 (versionCode 104)
- Version bump only: versionCode 104, versionName 13.3. Nothing else in the tree changed. The
  compiled classes.dex is byte-identical to 13.2 (sha256 f2d5c7d8...407269f) and the six asset
  files are unchanged, so the only difference in the APK is the manifest's version pair.
- Exists so there is a release above 13.2 for the update bar to find: the check shipped in 13.2,
  so a build he installs at 13.2 needs something newer on GitHub to show the bar.

## 13.4 (versionCode 105)
- Update check made quick and foreground-aware, because the bar did not appear for him: the first
  check had already run and cached under the 12-hour window before 13.3 was published.
- Cache window 12 hours -> 1 minute (Update.EVERY_MS), and the attempt is now stamped before the
  request, so a phone with no signal retries at most once a minute instead of on every resume.
- MainActivity.onResume() now calls mainPage.checkUpdateNow(), so coming back to the app is a
  fresh chance to see a release that went up meanwhile. The cold-launch check is unchanged.
- Nothing else changed.

## 13.5 (versionCode 106)
- Version bump only: versionCode 106, versionName 13.5. The compiled classes.dex is byte-identical
  to 13.4 and the six asset files are unchanged, so the only difference is the manifest's version
  pair. It exists so a 13.4 install has a newer release to find within a minute.
