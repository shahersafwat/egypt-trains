# قطارات مصر

تطبيق أندرويد أصلي لمواعيد قطارات سكك حديد مصر (ENR)، يعمل بدون إنترنت.

- الحزمة `com.instinct.trains`، minSdk 21 / target 34.
- اختيار المحطة (من / إلى) مع زر تبديل، وأقرب قيام، وتفاصيل القطار ومحطاته.
- بحث برقم القطار، ومفضلة، وتنبيه قبل القيام.
- أسعار التذاكر المحفوظة لكل خط، وترتيب وفلترة القطارات.
- واجهة عربية/إنجليزية مع RTL، ومظهر فاتح/غامق وألوان.
- بيقولك لو فيه إصدار أحدث على GitHub، والتطبيق شغال عادي لو مفيش نت.

المواعيد والأسعار محفوظة جوّه التطبيق في `assets/`، فمش محتاج سيرفر ولا اتصال.

## التحميل

آخر نسخة وملف الـ APK: [Releases](https://github.com/shahersafwat/egypt-trains/releases)

## البناء

`build.sh` بيشغّل aapt2 ثم javac ثم d8 ثم apksigner، وبيمشي على JDK 17 و build-tools 34 و android.jar (API 34). ظبط المسارات اللي فوق الملف لو مختلفة عندك، وبعدها:

    KEYSTORE=... KS_ALIAS=egypttrains KS_PASS=... KEY_PASS=... bash build.sh

مفتاح التوقيع مش موجود في الريبو، وكل بناء لازم بنفس المفتاح عشان التحديث يتركّب فوق القديم. قرارات التصميم والملاحظات في [NOTES.md](NOTES.md).

---

# Egypt Trains

Native Android app for Egyptian National Railways (ENR) schedules, works offline.

- Package `com.instinct.trains`, minSdk 21 / target 34.
- From/to station pickers with a swap button, next departure, train details and stops.
- Train-number search, favourites, and a departure reminder.
- Saved fares per line, sorting and filtering of trains.
- Arabic/English UI with RTL, light/dark themes and accent colours.
- Tells you when a newer GitHub release exists; fully usable with no connection.

Schedules and fares are bundled in `assets/`; no server or network is needed.

## Download

Latest release and APK: [Releases](https://github.com/shahersafwat/egypt-trains/releases)

## Build

`build.sh` drives aapt2, javac, d8 and apksigner and expects JDK 17, build-tools 34 and android.jar (API 34); adjust the paths at the top of the script if yours differ, then:

    KEYSTORE=... KS_ALIAS=egypttrains KS_PASS=... KEY_PASS=... bash build.sh

The signing key is not in this repository, and every build must use the same key so an update installs over the old app. Design decisions and history are in [NOTES.md](NOTES.md).

---

## الترخيص / License

MIT — شوف [LICENSE](LICENSE) / see [LICENSE](LICENSE).
