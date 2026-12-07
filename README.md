# TheMax Themes — Android Native Java

هذه نسخة Android Native مستقلة بلغة Java من تطبيق TheMax Themes. افتح المجلد في Android Studio ثم انتظر مزامنة Gradle.

## المزايا

- واجهة عربية داكنة حديثة.
- اختيار ملفات `.xth` و`.zth` عبر Android DocumentsUI.
- مكتبة محلية محفوظة في SharedPreferences.
- شاشة تفاصيل وحذف الثيم.
- زر واحد للتثبيت والتطبيق من داخل TheMax: بعد تفعيل Shizuku ومنح التطبيق الصلاحية، ينسخ الملف مباشرة إلى مسارات Theme/DIY المحتملة للانشر ويرسل إشارات التحديث، بدون فتح Theme Store أو مدير الملفات.
- اكتشاف تلقائي مبدئي للانشرات: XOS وHiOS وitel Launcher وLauncher3 الخاص بأجهزة Transsion.

## البناء

ثبّت Android Studio مع Android SDK 35 وJDK 17 أو أحدث، ثم افتح مجلد المشروع. من Android Studio اختر **Build > Build APK(s)**. يمكن أيضًا تشغيل `./gradlew assembleDebug` بعد إضافة Gradle Wrapper من Android Studio.

## Shizuku والتثبيت الداخلي

يحتاج التثبيت الفعلي إلى تطبيق Shizuku على الهاتف، مع تشغيل الخدمة ومنح TheMax إذن Shizuku عند أول محاولة. هذا ليس Root، لكنه مطلوب لأن مجلدات بيانات اللانشر محمية في إصدارات Android الحديثة. يظل اختيار الملف عبر DocumentsUI، لكن بعد ذلك لا يفتح TheMax Theme Store أو مدير الملفات أثناء التثبيت؛ يتم نسخ الملف وتشغيل إشارات تحديث اللانشر من داخل التطبيق.

يوجد كود SAF قديم داخل المشروع كمرجع/خطة بديلة، لكنه ليس المسار الأساسي الذي يستعمله زر «تثبيت وتطبيق الثيم» عند توفر Shizuku.

ملاحظة: بيئة إنشاء المشروع الحالية ARM64، بينما نسخة AAPT2 المتاحة للمشروع x86_64؛ لذلك لم يتم توليد APK داخل هذه الجلسة. افتح المشروع في Android Studio على جهاز تطوير مناسب وابنِ `assembleDebug`.
