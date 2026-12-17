# نظام إدارة وتتبع طلبات الغسيل — Laundry Order Management & Tracking System
**المرحلة الثالثة — Backend CRUD, Business Logic & Frontend UI (Swing)**
Team 22 | هندسة البرمجيات 901341 | جامعة آل البيت

## ⚠️ متطلبات التسليم الرسمية (من صفحة المقرر على Moodle)
- **الموعد النهائي: السبت 2026/12/12 الساعة 11:59 مساءً.**
- بنية المستودع المطلوبة حرفياً: `/src`، `database/schema.sql`، `/tests`، و`README.md` — هذا المشروع مطابق لها.
- **Commits منفصلة لكل عضو** على GitHub توضح مساهمته الفعلية (وليس commit واحد مجمّع من شخص واحد).
- المستودع **Public**، أو إن كان **Private** يُضاف الحساب `dromali123-lang` كمتعاون عبر `Settings > Collaborators > Add people`.
- على **Moodle**: يُدرج قائد الفريق رابط المستودع مباشرة + يرفع ملف PDF يتضمن أدلة الاختبار وتوثيق المساهمة الفردية (انظر `evidence/Stage3_Submission_Team22.pdf` المُعدّ مسبقاً أدناه)، ثم **يضغط على تأكيد التسليم النهائي** (لا يُترك مسودة).
- القالب المرجعي للمدرّس: `github.com/dromali123-lang/se901341-stage3-mvp-template`.

## نظرة عامة
تنفيذ Java لطبقتي **Business Logic** و **Data** حسب الهيكلية الثلاثية المعتمدة في المرحلة
الثانية، يغطي عمليات **CRUD** الأساسية على الجداول الأربعة (`users`, `services`, `orders`,
`orders_items`) والمتطلبات الوظيفية **FR-1 إلى FR-5**، وملف مستقل من اختبارات الوحدة (JUnit4).

**طبقتا العرض (Presentation Tier) -- بدون أي تداخل بينهما:**
- `Main.java`: واجهة Console نصية (للتجربة السريعة).
- **`ui/` -- واجهة رسومية فعلية (Swing)**: Frontend UI & User Flows -- نوافذ وجداول وأزرار
  حقيقية تغطي كل تدفقات الاستخدام (تسجيل الدخول، استعراض/إنشاء/بحث/إلغاء الطلبات للمستخدم،
  وتحديث الحالة/إدارة الخدمات/التقارير للمدير). لا يوجد أي كود منطق أعمال داخل `ui/` --
  كل شاشة تستدعي فقط `AuthService` / `CatalogService` / `OrderService` / `AdminService`
  الموجودة في `business/`، دون تكرار أي منطق.

لا تضمين لأي وظيفة خارج نطاق الـ MVP المحدد لهذه المرحلة.

⚠️ **قيد بيئة الإعداد:** واجهة Swing (`ui/`) لم يتسنَّ اختبارها بصرياً في بيئة الإعداد
(لا تتوفر شاشة عرض حقيقية هنا)؛ الكود مُجمَّع بنجاح (0 أخطاء) وروجعت كل استدعاءات طبقة
الأعمال يدوياً وتطابقت تماماً مع توقيعات الدوال الفعلية. يُرجى تجربتها فعلياً على جهازكم
(الذي يملك شاشة حقيقية) والتبليغ عن أي ملاحظة لتعديلها فوراً.

## بنية المشروع
```
.
├── database/
│   └── schema.sql                 # مخطط قاعدة البيانات (SQLite) — مطابق لـ ERD المرحلة 2
├── lib/                           # مكتبات خارجية (sqlite-jdbc, junit4, hamcrest, slf4j)
├── src/com/team22/laundry/
│   ├── Main.java                  # واجهة Console تجريبية
│   ├── model/                     # User, ServiceItem, Order, OrderItem
│   ├── data/                      # DatabaseManager + DAOs (Data Tier — CRUD كامل لكل جدول)
│   ├── business/                  # AuthService, CatalogService, OrderService, AdminService
│   │                               # (Business Logic Tier — FR-1 إلى FR-5)
│   └── ui/                        # GuiMain, LoginFrame, UserDashboardFrame,
│                                   # AdminDashboardFrame, UiTheme, AppContext (Swing GUI)
├── tests/com/team22/laundry/      # JUnit4 Unit Tests (TC-01 إلى TC-14)
└── evidence/                      # أدلة تنفيذ فعلية (نتائج تشغيل حقيقية، وليست افتراضية)
    ├── test-results.txt           # ناتج تشغيل الاختبارات الأربعة عشر كاملة
    ├── demo_input.txt             # سيناريو مدخلات تجريبي شامل لكل الوظائف
    ├── demo_output.txt            # ناتج تشغيل Main.java بهذا السيناريو
    └── Stage3_Submission_Team22.pdf  # الملف الجاهز للرفع على Moodle (أدلة + مساهمة فردية)
```

## المتطلبات
- JDK 17 أو أحدث (تم التطوير والاختبار على JDK 21).
- **لا حاجة لـ Maven/Gradle** — كل المكتبات اللازمة مرفقة جاهزة في `lib/`.

## التشغيل (الأوامر من المجلد الرئيسي للمشروع دائماً)

### 1) الترجمة (Compile)
```bash
javac -cp "lib/*" -d bin $(find src -name "*.java")
```
على Windows (PowerShell):
```powershell
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java | % FullName)
```

### 2) تشغيل البرنامج
```bash
java -cp "lib/*:bin" com.team22.laundry.Main
```
على Windows استبدل الفاصل `:` بـ `;` في classpath:
```powershell
java -cp "lib/*;bin" com.team22.laundry.Main
```
> **ملاحظة Windows:** إذا ظهر النص العربي بشكل غير صحيح في cmd، نفّذ أولاً `chcp 65001`
> أو استخدم Windows Terminal.

عند أول تشغيل يُنشأ ملف `laundry.db` تلقائياً مع بيانات تجريبية:

| الدور | اسم المستخدم | كلمة المرور |
|---|---|---|
| Admin | admin | admin123 |
| User | user1 | user123 |

### 3) تشغيل الواجهة الرسومية (GUI)
```bash
java -cp "lib/*:bin" com.team22.laundry.ui.GuiMain
```
على Windows: نفس أمر الخطوة 2 لكن مع `ui.GuiMain` بدل `Main`، وبنفس استبدال الفاصل `;`.
تفتح نافذة تسجيل الدخول بنفس بيانات الدخول التجريبية أعلاه، ثم تنتقل تلقائياً للوحة
المستخدم أو لوحة المدير حسب الدور. **ملاحظة:** هذه الواجهة تحتاج بيئة تملك شاشة عرض
(أي حاسوب عادي بنظام رسومي) ولن تعمل في بيئة طرفية بلا واجهة رسومية (headless)،
ولهذا لم تُختبر بصرياً هنا — راجع الملاحظة أعلى هذا الملف.

### 4) ترجمة وتشغيل اختبارات الوحدة
```bash
javac -cp "lib/*:bin" -d bin-test $(find tests -name "*.java")
java -cp "lib/*:bin:bin-test" org.junit.runner.JUnitCore \
  com.team22.laundry.AuthServiceTest \
  com.team22.laundry.CatalogServiceTest \
  com.team22.laundry.OrderServiceTest \
  com.team22.laundry.AdminServiceTest
```
كل اختبار يستخدم قاعدة بيانات SQLite مستقلة في الذاكرة (`jdbc:sqlite::memory:`)، فلا
يؤثر على `laundry.db` الفعلي. النتيجة الفعلية لهذا التشغيل موجودة في
`evidence/test-results.txt` (14 اختبار، 14 نجاح).

## حالات الاختبار (Test Cases) ← اختبارات الوحدة
| # | المتطلب | السيناريو | النتيجة المتوقعة | الاختبار |
|---|---|---|---|---|
| TC-01 | FR-1 | دخول باسم مستخدم وكلمة مرور صحيحين | نجاح + توجيه حسب الدور | `AuthServiceTest` |
| TC-02 | FR-1 | دخول بكلمة مرور خاطئة | رفض مع رسالة خطأ | `AuthServiceTest` |
| TC-03 | FR-1 | دخول باسم مستخدم غير موجود | رفض مع رسالة خطأ | `AuthServiceTest` |
| TC-04 | FR-2 | استعراض قائمة الخدمات | عرض كل السجلات بأسعارها | `CatalogServiceTest` |
| TC-05 | FR-2 | بحث عن طلب برقم وصل موجود | عرض تفاصيل الطلب وحالته | `CatalogServiceTest` |
| TC-06 | FR-2 | بحث برقم وصل غير موجود | نتيجة فارغة دون خطأ تنفيذي | `CatalogServiceTest` |
| TC-07 | FR-3 | إنشاء طلب بكمية صحيحة | حفظ الطلب واحتساب total_amount تلقائياً | `OrderServiceTest` |
| TC-08 | FR-3 / NFR-4 | إنشاء طلب بكمية 0 | رفض الحفظ بالكامل | `OrderServiceTest` |
| TC-09 | FR-4 | تحديث Admin لحالة الطلب | تحديث status فوراً | `OrderServiceTest` |
| TC-10 | FR-4 | إلغاء طلب حالته Received | نجاح الإلغاء | `OrderServiceTest` |
| TC-11 | FR-4 | إلغاء طلب بعد بدء الغسيل | رفض الإلغاء | `OrderServiceTest` |
| TC-12 | FR-5 / NFR-3 | User عادي يحاول إدارة الأسعار | رفض الوصول (RBAC) | `AdminServiceTest` |
| TC-13 | FR-5 | إضافة/تعديل/حذف خدمة بواسطة Admin | انعكاس التغيير فوراً | `AdminServiceTest` |
| TC-14 | FR-5 | تقرير الإيرادات | احتساب صحيح لمجموع total_amount | `AdminServiceTest` |

## رفع المشروع على GitHub
```bash
git init
git add .
git commit -m "Stage 3: initial backend CRUD, business logic, unit tests"
git branch -M main
git remote add origin <رابط مستودع الفريق على GitHub>
git push -u origin main
```
⚠️ **هام:** يفضَّل أن يقوم كل عضو برفع commit خاص به (مثلاً `git commit --author`، أو كل
عضو يستنسخ المستودع محلياً ويرفع التزاماته من حسابه) بدل أن يدفع شخص واحد كل الكود في
commit واحد — المدرّس يتحقق من مساهمة كل عضو عبر سجل الـ commits نفسه.

إذا كان المستودع **Private**: `Settings > Collaborators > Add people` ثم إضافة الحساب
`dromali123-lang` كمتعاون لضمان إمكانية الفحص والتقييم. وإلا، يُترك المستودع **Public**.

## التسليم على Moodle
1. تحديث رابط المستودع في `README.md` (أعلاه) وفي `evidence/Stage3_Submission_Team22.pdf`.
2. يدرج قائد الفريق (أو المسؤول المحدد) رابط المستودع مباشرة في حقل التسليم.
3. رفع `evidence/Stage3_Submission_Team22.pdf` (يحوي أدلة الاختبار + سجل المساهمة الفردية).
4. **الضغط على زر تأكيد التسليم النهائي** — تجنّب ترك التسليم كمسودة (Draft).
5. قبل الموعد النهائي: **السبت 2026/12/12 الساعة 11:59 مساءً**.

## سجل المساهمة الفردية — المرحلة الثالثة
*(يُستكمل من الفريق حسب التوزيع الفعلي للعمل في هذه المرحلة، على غرار سجل المراحل السابقة)*

| اسم الطالب | الرقم الجامعي | الدور المعتمد | المساهمة الفعلية في المرحلة الثالثة |
|---|---|---|---|
| عبدهللا عمر محمود داود | 2200902042 | Backend CRUD & Business Logic | |
| وسام صباح حميدان الحمد | 2200901007 | Frontend UI & User Flows | بناء واجهة Swing رسومية كاملة (`ui/`): شاشة تسجيل الدخول، لوحة المستخدم (استعراض/إنشاء/بحث/إلغاء الطلبات)، لوحة المدير (بحث، تحديث الحالة، إدارة الخدمات، تقرير الإيرادات) — جميعها تستدعي طبقة business/ مباشرة دون أي منطق أعمال داخل الواجهة. |
