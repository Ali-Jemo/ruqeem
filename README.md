<div align="right" dir="rtl">

<h1>رقيم — رفيقك الإسلامي اليومي</h1>

<p>
  <strong>رقيم</strong> تطبيق أندرويد شامل ومصمم بعناية لمرافقة المستخدم المسلم في حياته اليومية.
  يجمع التطبيق أوقات الصلاة، القرآن الكريم والتفسير والتلاوة، الأدعية والزيارات، المسبحة، التقويم الهجري، وأدوات متعددة ضمن تجربة واحدة هادئة وسريعة.
</p>

<p>
  <a href="https://github.com/Ali-Jemo/ruqeem/actions/workflows/android-build.yml"><img alt="Android Cloud Build" src="https://github.com/Ali-Jemo/ruqeem/actions/workflows/android-build.yml/badge.svg" /></a>
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4" />
  <img alt="Min SDK" src="https://img.shields.io/badge/Min%20SDK-24-5A67D8" />
  <img alt="Version" src="https://img.shields.io/badge/Version-1.6.0-blue" />
</p>

<hr />

<h2>نبذة عن التطبيق</h2>

<p>
  يهدف <strong>رقيم</strong> إلى تقديم محتوى إسلامي موثوق وتجربة استخدام يومية متكاملة، مع واجهات حديثة مبنية بـ Jetpack Compose، ودعم للوضع العربي واتجاه الكتابة من اليمين إلى اليسار، وتخزين محلي لتقليل الاعتماد على الاتصال بالإنترنت.
</p>

<h2>الميزات الرئيسية</h2>

<ul>
  <li>📿 <strong>مصحف رقمي متكامل:</strong> استعراض القرآن الكريم، سور مختارة، التفسير، والمفضلة.</li>
  <li>🕌 <strong>أوقات الصلاة والأذان:</strong> حساب المواقيت، جدولة التنبيهات، وتشغيل الأذان.</li>
  <li>🧭 <strong>اتجاه القبلة والمواقيت المحسوبة للموقع:</strong> تحديد الموقع ودعم أدوات المسافر والمستخدمين الميدانيين.</li>
  <li>🤲 <strong>الأدعية والزيارات والأذكار:</strong> مكتبات مبوبة ومحتوى موسمي ومنظم.</li>
  <li>📅 <strong>التقويم الهجري:</strong> تحويل واعرض التاريخ الهجري والحكمة اليومية.</li>
  <li>📿 <strong>المسبحة التفاعلية وعداد الركعات:</strong> أدوات عملية للاستخدام اليومي.</li>
  <li>🎵 <strong>استوديو الرقية والصوت:</strong> مشغّل وإضافات صوتية وتجارب مزج وتأثيرات.</li>
  <li>⬇️ <strong>دعم المحتوى دون اتصال:</strong> قواعد بيانات ومحفوظات وقوائم للمدن والقرآن والعمل دون اتصال قدر الإمكان.</li>
  <li>🧩 <strong>أدوات واجهة إضافية:</strong> مربعات شاشة رئيسية، أجهزة سطح المكتب، والمواضيع والمظاهر المتنوعة.</li>
</ul>

<h2>التقنيات والبنية</h2>

<table>
  <thead>
    <tr>
      <th align="right">المجال</th>
      <th align="right">التقنية</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>اللغة</td>
      <td>Kotlin 2.4.21</td>
    </tr>
    <tr>
      <td>واجهات المستخدم</td>
      <td>Jetpack Compose وMaterial 3</td>
    </tr>
    <tr>
      <td>التخزين المحلي</td>
      <td>Room وDataStore Preferences</td>
    </tr>
    <tr>
      <td>الشبكات وواجهات API</td>
      <td>Retrofit وOkHttp وMoshi</td>
    </tr>
    <tr>
      <td>تشغيل الوسائط</td>
      <td>AndroidX Media3</td>
    </tr>
    <tr>
      <td>المهام والمزامنة</td>
      <td>Kotlin Coroutines</td>
    </tr>
    <tr>
      <td>الاختبارات</td>
      <td>JUnit وRobolectric وCompose UI Tests</td>
    </tr>
    <tr>
      <td>التصحيح والتشغيل الآلي</td>
      <td>GitHub Actions وGradle وR8</td>
    </tr>
  </tbody>
</table>

<h2>متطلبات التشغيل</h2>

<ul>
  <li>Android 7.0 أو أحدث (Min SDK 24).</li>
  <li>JDK 21 لبناء المشروع وتشغيل Gradle.</li>
  <li>Android Studio حديث يدعم Android Gradle Plugin وCompose.</li>
  <li>اتصال بالإنترنت عند استدعاء البيانات البعيدة أو تحديث الخدمات المتوفرة عبر الشبكة.</li>
</ul>

<h2>تشغيل المشروع</h2>

<h3>1. استنساخ المستودع</h3>

<pre><code class="language-bash">git clone https://github.com/Ali-Jemo/ruqeem.git
cd ruqeem</code></pre>

<h3>2. إعداد متغيرات البيئة</h3>

<p>
  استخدم ملف <code>.env.example</code> كمرجع. أنشئ ملف <code>.env</code> في جذر المشروع وأضف المفاتيح المطلوبة من مزودي الخدمة، دون حفظ الأسرار داخل Git.
</p>

<h3>3. تشغيل التطبيق Debug</h3>

<pre><code class="language-bash">chmod +x gradlew
./gradlew :app:assembleDebug</code></pre>

<p>
  سيكون ملف APK الناتج في:
  <code>app/build/outputs/apk/debug/app-debug.apk</code>
</p>

<h3>تشغيل الاختبارات</h3>

<pre><code class="language-bash">./gradlew :app:testDebugUnitTest</code></pre>

<h3>بناء الإصدار Release</h3>

<pre><code class="language-bash">./gradlew :app:assembleRelease</code></pre>

<p>
  يتطلب الإصدار Release إعداد مسار التوقيع ومتغيرات البيئة الخاصة به، أو استخدام توقيع CI الذي تم تكوينه في GitHub Actions.
</p>

<h2>بنية المشروع المختصرة</h2>

<pre><code>app/
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── data/       # المستودعات والتخزين والبيانات البعيدة
│   │   │   ├── domain/     # النماذج والمحركات الحسابية
│   │   │   ├── service/    # الأذان والصوت والتنزيلات والتصدير
│   │   │   ├── ui/         # Compose والشاشات والمكوّنات والموضوع
│   │   │   └── widget/     # عناصر الشاشة الرئيسية
│   │   └── res/            # الموارد والخطوط والصور والأيقونات
│   ├── test/               # اختبارات Unit وRobolectric
│   └── androidTest/        # اختبارات جهاز Android
├── build.gradle.kts
public/                     # موارد عامة مرتبطة بالمشروع
.github/workflows/          # أتمتة بناء واختبار Android
</code></pre>

<h2>الأذونات</h2>

<p>قد يطلب التطبيق الأذونات التالية عند الحاجة إلى ميزة معينة:</p>

<ul>
  <li>الموقع لاحتساب المواقيت واتجاه القبلة بدقة.</li>
  <li>الكاميرا للميزات التي تستخدم الرؤية أو الواقع المعزز، مع عدم إلزامها كشرط أساسي للتثبيت.</li>
  <li>الإشعارات لتنبيه المستخدم بمواعيد الصلاة والأذكار.</li>
  <li>التشغيل في الخلفية والصوت لخدمات الأذان والموسيقى.</li>
</ul>

<h2>المساهمون والمساهمة</h2>

<p>
  المساهمة مرحب بها عبر Pull Requests. يفضّل إنشاء فرع مستقل للتغيير، وتشغيل الاختبارات وبناء APK قبل إرسال المساهمة.
</p>

<pre><code class="language-bash">git checkout -b feat/your-feature
# قم بالتعديل
./gradlew :app:testDebugUnitTest :app:assembleDebug
git add .
git commit -m "feat: add your feature"
git push origin feat/your-feature</code></pre>

<h2>الحالة والإصدارات</h2>

<ul>
  <li>الإصدار الحالي في إعدادات التطبيق: <code>1.6.0</code>.</li>
  <li>Codebase الحالي: Kotlin + Jetpack Compose.</li>
  <li>مسار البناء: GitHub Actions لبناء واختبار Debug وRelease واستخراج APK/AAB.</li>
</ul>

<hr />

<p align="center">
  صُنع لمرافقة يومك، ولسهولة الوصول إلى ما يعينك على عبادة الله.<br />
  <strong>رقيم — رفيق المؤمن اليومي</strong>
</p>

</div>
