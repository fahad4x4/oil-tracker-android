# مراقب الزيت · Oil Tracker

**A native Android app for tracking engine oil changes, repair costs, and maintenance history — with a fully Arabic, RTL-first interface.**

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Compose" src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.03-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white">
  <img alt="targetSdk" src="https://img.shields.io/badge/targetSdk-35-3DDC84?logo=android&logoColor=white">
  <img alt="Version" src="https://img.shields.io/badge/version-2.2.0-1E88E5">
  <img alt="License" src="https://img.shields.io/badge/license-MIT-green">
</p>

[English](#english) · [العربية](#العربية)

---

## English

### Overview

**Oil Tracker** (Arabic name: مراقب الزيت) keeps a complete maintenance log for a vehicle: oil change intervals, repair costs, and cost-per-kilometer statistics. It is built entirely offline — no accounts, no network permission, no analytics. All data lives in a local Room database on the device.

| Field | Value |
|---|---|
| **Package** | `com.oiltracker.app` |
| **Version** | 2.2.0 (versionCode 4) |
| **Min / Target SDK** | 24 (Android 7.0) / 35 |
| **Language** | Kotlin 2.0.20, Arabic-only UI |
| **Build** | AGP 8.6.1, Gradle 8.9, JDK 17 |

### Features

- **Dashboard** — current odometer, last oil change, next due date/distance, circular progress indicator, distance and time status, quick stats, and recent changes.
- **Oil records** — instant search, brand filter, grouping by year, edit and delete.
- **Add/Edit record** — date, odometer, oil type with suggestions, brand, cost, service location, notes, oil-filter toggle, and automatic distance calculation from the previous change.
- **Repairs** — a separate log with repair type, parts cost, labor cost, auto-computed total, date, workshop, optional odometer reading, and notes — plus search, year grouping, and a cost summary.
- **Statistics** — total cost, average cost, change count, total distance, average interval, average duration, cost per kilometer, last interval, charts for costs and intervals, and a breakdown by oil brand and service location.
- **Settings** — car name, current odometer, change interval (km), reminder after (months), theme (system/light/dark), JSON backup export/import, and delete-all.
- **Backward compatible** — imports legacy export formats (JSON array, `records` object, or the unified format) and recomputes distances automatically.
- **Dark mode** — follows the system, with explicit light and dark variants.

### Tech stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Language | Kotlin 2.0.20 |
| Build | AGP 8.6.1 + Gradle 8.9 |
| Database | Room 2.7.0 + KSP (schema v2, `MIGRATION_1_2`) |
| Preferences | DataStore Preferences 1.1.1 |
| Navigation | Navigation Compose 2.8.1 |
| Serialization | kotlinx.serialization 1.7.3 |
| Async | Kotlin coroutines 1.9.0 + Flow |
| Fonts | IBM Plex Sans Arabic (bundled) |
| Release build | R8 + resource shrinking, `debuggable=false` |

Architecture is MVVM: `Screen` → `ViewModel` (StateFlow) → `Repository` → Room DAO / DataStore.

### Project structure

```
android/
├── app/
│   ├── src/main/java/com/oiltracker/app/
│   │   ├── data/            Room, DataStore, repositories, seed, backup
│   │   ├── domain/          Models, stats and reminder calculators
│   │   └── ui/              Screens, ViewModels, components, theme
│   ├── src/main/res/        Resources, Arabic strings, fonts, icons
│   ├── src/main/assets/     seed.json (sample data for first launch)
│   ├── src/test/            Unit tests (stats, reminders, backup)
│   └── schemas/             Exported Room schemas
├── gradle/wrapper/          Gradle wrapper
├── build.gradle.kts
├── settings.gradle.kts
└── README.md                Detailed technical notes (Arabic)
```

### Getting started

**Requirements:** JDK 17 and Android SDK 35.

```bash
git clone https://github.com/fahad4x4/oil-tracker-android.git
cd oil-tracker-android
./gradlew assembleDebug     # debug build
./gradlew assembleRelease   # release build (requires keystore.properties)
./gradlew :app:testDebugUnitTest
```

Open the `android` project folder in Android Studio, or build from the command line with the wrapper above.

### Signing

The release keystore and its credentials are **never committed** — `.gitignore` blocks `*.jks`, `*.keystore`, and `keystore.properties` at any depth.

The Gradle root project is the `android/` folder (where `settings.gradle.kts` lives), so the file must be created at **`android/keystore.properties`** — not at the repository root — and every path inside it is resolved relative to `android/`:

```properties
storeFile=keystore/release.jks   # → android/keystore/release.jks
storePassword=********
keyAlias=********
keyPassword=********
```

Start from the committed template, which contains placeholders only:

```bash
cp android/keystore.properties.example android/keystore.properties
```

Verify it is ignored before committing anything:

```bash
git check-ignore -v android/keystore.properties
# → .gitignore:12:keystore.properties	android/keystore.properties
```

Without this file the project still compiles, but the release APK is unsigned. **Back up the keystore separately** — losing it means you can no longer update the app for existing users.

### Download

Ready-built, signed APKs are published under [Releases](https://github.com/fahad4x4/oil-tracker-android/releases/latest). The app is not distributed via Google Play, so Play Protect may show a warning for manually installed apps.

### Security notes

- `*.jks`, `*.keystore`, `keystore.properties`, and `local.properties` are excluded via `.gitignore`, at any depth — the signing key is **not** in this repository and never will be.
- The APKs published under Releases are signed with a private key that stays offline. Publishing an APK exposes only the public certificate (every Android app does this); it does not allow anyone to sign an update for your installed users.
- Build output (`.gradle/`, `build/`, `.kotlin/`), distribution binaries (`*.apk`, `*.aab`, `*.zip`), and screenshots are excluded.
- The app requests no network permission and stores everything locally.
- Backups are plain JSON; treat exported files as private data.

### License

Released under the **MIT License** — see [LICENSE](LICENSE). You may use, modify, and redistribute this code, including commercially, as long as the copyright notice is kept.

Two things the license does **not** give you:

- **The signing key.** The release keystore and its passwords are not part of this repository and will never be published. A fork must be signed with its own key, which Android treats as a different app — it installs alongside the official build and cannot update it.
- **The app identity.** The name *مراقب الزيت / Oil Tracker* and its icons identify this project; forks should ship under a different name and icon.

---

## العربية

### نظرة عامة

**مراقب الزيت** تطبيق أندرويد أصلي يحفظ سجلاً كاملاً لصيانة السيارة: فواصل تغيير الزيت، تكاليف الإصلاح، وإحصاءات تكلفة الكيلومتر. يعمل التطبيق دون اتصال بالإنترنت بالكامل — بلا حسابات، بلا صلاحية شبكة، بلا تتبّع. كل البيانات محفوظة في قاعدة بيانات Room محلية على الجهاز.

| البند | القيمة |
|---|---|
| **الحزمة** | `com.oiltracker.app` |
| **الإصدار** | 2.2.0 (versionCode 4) |
| **أقل / أحدث إصدار أندرويد** | 24 (أندرويد 7.0) / 35 |
| **اللغة** | Kotlin 2.0.20، واجهة عربية فقط |
| **البناء** | AGP 8.6.1، Gradle 8.9، JDK 17 |

### المزايا

- **الرئيسية** — العداد الحالي، آخر تغيير زيت، الموعد القادم بالتاريخ والمسافة، مؤشر تقدم دائري، حالة المسافة والوقت، إحصاءات سريعة، وآخر التغييرات.
- **سجلات الزيت** — بحث فوري، تصفية حسب الماركة، تجميع حسب السنة، تعديل وحذف.
- **إضافة/تعديل سجل** — التاريخ، العداد، نوع الزيت مع اقتراحات، الماركة، التكلفة، مكان الخدمة، الملاحظات، مفتاح «تم تغيير الفلتر»، وحساب المسافة تلقائياً من التغيير السابق.
- **الإصلاحات** — سجل مستقل يحتوي نوع الإصلاح، سعر القطع، سعر شغل اليد، إجمالي محسوب تلقائياً، التاريخ، الورشة، قراءة العداد الاختيارية، والملاحظات — مع بحث وتجميع حسب السنة وملخص تكاليف.
- **الإحصاءات** — إجمالي التكلفة، متوسط التكلفة، عدد التغييرات، إجمالي المسافة، متوسط الفاصل، متوسط المدة، تكلفة الكيلومتر، آخر فاصل، رسوم بيانية للتكاليف والفواصل، وتوزيع حسب ماركة الزيت ومكان الخدمة.
- **الإعدادات** — اسم السيارة، العداد الحالي، فاصل التغيير (كم)، التذكير بعد (أشهر)، المظهر (النظام/فاتح/داكن)، تصدير واستيراد نسخة احتياطية JSON، وحذف جميع السجلات.
- **التوافق الرجعي** — يستورد صيغ التصدير القديمة (مصفوفة JSON، كائن `records`، أو النسخة الموحدة) ويعيد حساب المسافات تلقائياً.
- **الوضع الليلي** — يتبع النظام، مع نسختين صريحتين فاتحة وداكنة.

### البنية التقنية

| الطبقة | التقنية |
|---|---|
| الواجهة | Jetpack Compose + Material 3 |
| اللغة | Kotlin 2.0.20 |
| البناء | AGP 8.6.1 + Gradle 8.9 |
| قاعدة البيانات | Room 2.7.0 + KSP (مخطط v2، `MIGRATION_1_2`) |
| الإعدادات | DataStore Preferences 1.1.1 |
| التنقل | Navigation Compose 2.8.1 |
| التسلسل | kotlinx.serialization 1.7.3 |
| التزامن | Kotlin coroutines 1.9.0 + Flow |
| الخطوط | IBM Plex Sans Arabic (مضمّن) |
| نسخة الإصدار | R8 + shrinking، `debuggable=false` |

البنية نمط MVVM: `Screen` ← `ViewModel` (StateFlow) ← `Repository` ← Room DAO / DataStore.

### بنية المشروع

```
android/
├── app/
│   ├── src/main/java/com/oiltracker/app/
│   │   ├── data/            Room وDataStore والمستودعات والبذور والنسخ الاحتياطي
│   │   ├── domain/          النماذج وحسابات الإحصاءات والتذكير
│   │   └── ui/              الشاشات وViewModels والمكونات والثيم
│   ├── src/main/res/        الموارد والنصوص العربية والخطوط والأيقونات
│   ├── src/main/assets/     seed.json (بيانات تجريبية عند أول تشغيل)
│   ├── src/test/            اختبارات وحدات (الإحصاءات، التذكير، النسخ الاحتياطي)
│   └── schemas/             مخططات Room المصدَّرة
├── gradle/wrapper/          Gradle wrapper
├── build.gradle.kts
├── settings.gradle.kts
└── README.md                ملاحظات تقنية مفصّلة
```

### التشغيل والبناء

**المتطلبات:** JDK 17 وAndroid SDK 35.

```bash
# 1) استنسخ المستودع ثم ادخل إلى مجلد التطبيق
git clone https://github.com/fahad4x4/oil-tracker-android.git
cd oil-tracker-android

# 2) ابنِ النسخة (من جذر مجلد التطبيق)
./gradlew assembleDebug     # نسخة تصحيح
./gradlew assembleRelease   # نسخة إصدار (تتطلب keystore.properties)

# 3) شغّل اختبارات الوحدة
./gradlew :app:testDebugUnitTest
```

يمكنك أيضاً فتح المشروع في Android Studio والبناء منه مباشرة.

### التوقيع

ملف التوقيع وكلماته **لا تُرفع إلى المستودع أبداً** — يمنع `.gitignore` الملفات `*.jks` و`*.keystore` و`keystore.properties` في أي مستوى من الشجرة.

جذر مشروع Gradle هو مجلد `android/` (حيث يوجد `settings.gradle.kts`)، لذلك يُنشأ الملف في المسار **`android/keystore.properties`** — وليس في جذر المستودع — وكل مسار داخله يُحسب نسبةً إلى `android/`:

```properties
storeFile=keystore/release.jks   # → android/keystore/release.jks
storePassword=********
keyAlias=********
keyPassword=********
```

ابدأ من القالب المضمَّن في المستودع (قيم وهمية فقط):

```bash
cp android/keystore.properties.example android/keystore.properties
```

وتحقّق من أنه مستثنى قبل أي commit:

```bash
git check-ignore -v android/keystore.properties
# → .gitignore:12:keystore.properties	android/keystore.properties
```

بدون هذا الملف يُبنى المشروع بنجاح لكن ملف APK الناتج غير موقّع. **احتفظ بنسخة احتياطية منفصلة من مفتاح التوقيع** — فضياعه يعني عدم قدرتك على تحديث التطبيق لمستخدميه الحاليين.

### التحميل

تُنشر ملفات APK الموقّعة والجاهزة في قسم [الإصدارات](https://github.com/fahad4x4/oil-tracker-android/releases/latest). التطبيق غير موزَّع عبر Google Play، لذا قد يظهر تنبيه Play Protect للتطبيقات المثبَّتة يدوياً.

### ملاحظات الأمان

- الملفات `*.jks` و`*.keystore` و`keystore.properties` و`local.properties` مستثناة عبر `.gitignore` في أي مستوى من الشجرة — **مفتاح التوقيع ليس في هذا المستودع ولن يكون**.
- ملفات APK المنشورة في قسم الإصدارات موقّعة بمفتاح خاص يبقى بعيداً عن الشبكة. نشر ملف APK يكشف الشهادة العامة فقط (وهو ما يفعله كل تطبيق أندرويد)، ولا يمكّن أحداً من توقيع تحديث لمستخدميك المثبَّتين.
- مخرجات البناء (`.gradle/`، `build/`، `.kotlin/`) وملفات التوزيع (`*.apk`، `*.aab`، `*.zip`) ولقطات الشاشة مستثناة أيضاً.
- التطبيق لا يطلب صلاحية الشبكة ويحفظ كل شيء محلياً على الجهاز.
- النسخ الاحتياطية بصيغة JSON عادية؛ تعامل مع الملفات المصدَّرة كبيانات خاصة.

### الترخيص

منشور تحت **ترخيص MIT** — انظر ملف [LICENSE](LICENSE). يمكنك الاستخدام والتعديل وإعادة التوزيع، بما في ذلك الاستخدام التجاري، شرط الإبقاء على إشعار حقوق النشر.

لكن الترخيص **لا يمنحك** شيئين:

- **مفتاح التوقيع.** مخزن مفاتيح الإصدار وكلماته ليسا جزءاً من هذا المستودع ولن يُنشرا أبداً. أي نسخة متفرّعة يجب توقيعها بمفتاح خاص بها، وهذا يعني أن أندرويد يعاملها كتطبيق مختلف: تُثبَّت بجانب النسخة الرسمية ولا تستطيع تحديثها.
- **هوية التطبيق.** اسم *مراقب الزيت / Oil Tracker* وأيقوناته تُميّز هذا المشروع؛ على النسخ المتفرّعة أن تظهر باسم وأيقونة مختلفين.

