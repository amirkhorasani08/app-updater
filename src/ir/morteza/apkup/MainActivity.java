package ir.morteza.apkup;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {

    // ---------- i18n: fa, ar, en, es ----------
    static final String[] LANGS = {"fa", "ar", "en", "es"};
    static final String[] LANG_NAMES = {"فارسی", "العربية", "English", "Español"};
    static int lang = 0;
    static final Map<String, String[]> S = new HashMap<>();
    static {
        S.put("gh", new String[]{"گیت‌هاب", "غيت هاب", "GitHub", "GitHub"});
        S.put("play", new String[]{"گوگل‌پلی", "جوجل بلاي", "Google Play", "Google Play"});
        S.put("bazaar", new String[]{"کافه‌بازار", "كافه بازار", "Cafe Bazaar", "Cafe Bazaar"});
        S.put("myket", new String[]{"مایکت", "مايكت", "Myket", "Myket"});
        S.put("app", new String[]{"App Updater", "App Updater", "App Updater", "App Updater"});
        S.put("scan", new String[]{"اسکن", "فحص", "Scan", "Escanear"});
        S.put("all", new String[]{"همه", "الكل", "All", "Todas"});
        S.put("f_upd", new String[]{"آپدیت دارند", "لها تحديث", "Updates", "Con actualización"});
        S.put("f_gh", new String[]{"روی گیت‌هاب", "على غيت هاب", "On GitHub", "En GitHub"});
        S.put("f_man", new String[]{"نصب دستی", "تثبيت يدوي", "Sideloaded", "Instalación manual"});
        S.put("f_new", new String[]{"جدید", "جديد", "New", "Nuevas"});
        S.put("unknown", new String[]{"نامشخص", "غير معروف", "Unknown", "Desconocido"});
        S.put("getapps", new String[]{"GetApps شیائومی", "GetApps شاومي", "Xiaomi GetApps", "Xiaomi GetApps"});
        S.put("manual_apk", new String[]{"نصب دستی (APK)", "تثبيت يدوي (APK)", "Manual install (APK)", "Instalación manual (APK)"});
        S.put("by_hand", new String[]{"دستی", "يدوي", "manual", "manual"});
        S.put("builtin", new String[]{"فهرست داخلی", "القائمة المدمجة", "built-in list", "lista interna"});
        S.put("fdlist", new String[]{"فهرست F-Droid/Izzy", "قائمة F-Droid/Izzy", "F-Droid/Izzy list", "lista F-Droid/Izzy"});
        S.put("searched", new String[]{"جستجو (احتمالی)", "بحث (محتمل)", "search (probable)", "búsqueda (probable)"});
        S.put("search_prefix", new String[]{"جستجو", "بحث", "search", "búsqueda"});
        S.put("no_apk", new String[]{"فایل APK در این ریلیز نیست", "لا يوجد ملف APK في هذا الإصدار", "No APK file in this release", "No hay APK en esta versión"});
        S.put("unsure", new String[]{"مخزن با جستجو پیدا شده؛ مطمئن نیست", "تم العثور على المستودع بالبحث؛ غير مؤكد", "Repo found by search; not certain", "Repositorio encontrado por búsqueda; no es seguro"});
        S.put("gh_colon", new String[]{"گیت‌هاب: ", "غيت هاب: ", "GitHub: ", "GitHub: "});
        S.put("ratelimit", new String[]{"محدودیت گیت‌هاب؛ کمی بعد دوباره اسکن کن یا توکن بذار", "حد غيت هاب؛ أعد الفحص لاحقاً أو أضف رمزاً", "GitHub limit reached; rescan later or add a token", "Límite de GitHub; vuelve a escanear luego o añade un token"});
        S.put("no_rel", new String[]{"ریلیز پیدا نشد", "لم يُعثر على إصدار", "Release not found", "No se encontró versión"});
        S.put("no_rel2", new String[]{"ریلیز ندارد", "لا توجد إصدارات", "No releases", "Sin versiones"});
        S.put("play_err1", new String[]{"پلی: صفحه خوانده نشد", "بلاي: تعذّرت قراءة الصفحة", "Play: page not readable", "Play: no se pudo leer la página"});
        S.put("play_err2", new String[]{"پلی: داده ناقص", "بلاي: بيانات ناقصة", "Play: incomplete data", "Play: datos incompletos"});
        S.put("varies", new String[]{"متغیر با دستگاه", "يختلف حسب الجهاز", "Varies with device", "Varía según el dispositivo"});
        S.put("play_date", new String[]{"پلی نسخه رو نشون نمی‌ده؛ تاریخ به‌روزرسانی جدیدتر از نصب شماست", "بلاي لا يعرض الإصدار؛ تاريخ التحديث أحدث من تثبيتك", "Play hides the version; its update date is newer than your install", "Play no muestra la versión; su fecha de actualización es posterior a tu instalación"});
        S.put("play_colon", new String[]{"پلی: ", "بلاي: ", "Play: ", "Play: "});
        S.put("s_apps", new String[]{" اپ · ", " تطبيق · ", " apps · ", " apps · "});
        S.put("s_upd", new String[]{" آپدیت · ", " تحديث · ", " updates · ", " actualizaciones · "});
        S.put("s_gh", new String[]{" روی گیت‌هاب", " على غيت هاب", " on GitHub", " en GitHub"});
        S.put("s_new", new String[]{" جدید", " جديد", " new", " nuevas"});
        S.put("s_checking", new String[]{" · در حال بررسی ", " · جارٍ الفحص ", " · checking ", " · comprobando "});
        S.put("update", new String[]{"آپدیت", "تحديث", "Update", "Actualizar"});
        S.put("go", new String[]{"برو ", "اذهب إلى ", "Go to ", "Ir a "});
        S.put("ph_note", new String[]{"اطلاعات این منبع گرفته نشد (شاید فیلتر یا قطعی اینترنت). دوباره اسکن کن.", "تعذّر جلب معلومات هذا المصدر (ربما حجب أو انقطاع). أعد الفحص.", "Couldn't read this source (maybe blocked or offline). Scan again.", "No se pudo leer esta fuente (bloqueo o sin conexión). Escanea de nuevo."});
        S.put("on_phone", new String[]{"نسخهٔ روی گوشی: ", "الإصدار على الهاتف: ", "Installed version: ", "Versión instalada: "});
        S.put("ver_of", new String[]{"نسخهٔ ", "إصدار ", "Version on ", "Versión en "});
        S.put("has_upd", new String[]{"✅ آپدیت جدید هست", "✅ يوجد تحديث جديد", "✅ Update available", "✅ Hay una actualización"});
        S.put("uptodate", new String[]{"به‌روز است", "محدّث", "Up to date", "Actualizada"});
        S.put("nocmp", new String[]{"مقایسه ممکن نشد", "تعذّرت المقارنة", "Couldn't compare", "No se pudo comparar"});
        S.put("repo_colon", new String[]{"مخزن: ", "المستودع: ", "Repo: ", "Repositorio: "});
        S.put("sig_warn", new String[]{"\nاین اپ از جای دیگه نصب شده؛ اگه امضای APK فرق کنه اندروید آپدیت رو قبول نمی‌کنه.", "\nهذا التطبيق مثبّت من مصدر آخر؛ إذا اختلف توقيع APK سيرفض أندرويد التحديث.", "\nThis app was installed from elsewhere; if the APK signature differs, Android will refuse the update.", "\nEsta app se instaló desde otro sitio; si la firma del APK difiere, Android rechazará la actualización."});
        S.put("dl_upd", new String[]{"دانلود و آپدیت", "تنزيل وتحديث", "Download & update", "Descargar y actualizar"});
        S.put("dl_inst", new String[]{"دانلود و نصب", "تنزيل وتثبيت", "Download & install", "Descargar e instalar"});
        S.put("open_x", new String[]{"باز کردن ", "فتح ", "Open ", "Abrir "});
        S.put("webpage", new String[]{"صفحهٔ وب", "صفحة الويب", "Web page", "Página web"});
        S.put("close", new String[]{"بستن", "إغلاق", "Close", "Cerrar"});
        S.put("nobrowser", new String[]{"مرورگری پیدا نشد", "لا يوجد متصفح", "No browser found", "No se encontró navegador"});
        S.put("d_ver", new String[]{"\nنسخه: ", "\nالإصدار: ", "\nVersion: ", "\nVersión: "});
        S.put("d_from", new String[]{")\nنصب از: ", ")\nمصدر التثبيت: ", ")\nInstalled from: ", ")\nInstalada desde: "});
        S.put("checking", new String[]{"در حال بررسی…", "جارٍ الفحص…", "Checking…", "Comprobando…"});
        S.put("nowhere", new String[]{"در هیچ منبعی پیدا نشد.", "لم يُعثر عليه في أي مصدر.", "Not found in any source.", "No se encontró en ninguna fuente."});
        S.put("newer", new String[]{" (جدیدتر)", " (أحدث)", " (newer)", " (más nueva)"});
        S.put("errors", new String[]{"\nخطاها: ", "\nالأخطاء: ", "\nErrors: ", "\nErrores: "});
        S.put("comma", new String[]{"، ", "، ", ", ", ", "});
        S.put("d_hint", new String[]{"\nروی آیکون هر منبع بزن تا آپدیت کنی. برای تعیین مخزن گیت‌هاب، روی اپ نگه دار.", "\nاضغط على أيقونة أي مصدر للتحديث. اضغط مطولاً على التطبيق لتحديد مستودع غيت هاب.", "\nTap a source icon to update. Long-press an app to set its GitHub repo.", "\nToca el icono de una fuente para actualizar. Mantén pulsada una app para fijar su repositorio de GitHub."});
        S.put("gh_repo", new String[]{"مخزن گیت‌هاب", "مستودع غيت هاب", "GitHub repo", "Repositorio de GitHub"});
        S.put("repo_hint", new String[]{"owner/repo یا لینک گیت‌هاب", "owner/repo أو رابط غيت هاب", "owner/repo or GitHub link", "owner/repo o enlace de GitHub"});
        S.put("gh_repo_sp", new String[]{"مخزن گیت‌هاب ", "مستودع غيت هاب ", "GitHub repo · ", "Repositorio de GitHub · "});
        S.put("save", new String[]{"ذخیره", "حفظ", "Save", "Guardar"});
        S.put("repo_fmt", new String[]{"به شکل owner/repo بنویس", "اكتبه بصيغة owner/repo", "Write it as owner/repo", "Escríbelo como owner/repo"});
        S.put("not_gh", new String[]{"روی گیت‌هاب نیست", "ليس على غيت هاب", "Not on GitHub", "No está en GitHub"});
        S.put("auto", new String[]{"خودکار", "تلقائي", "Automatic", "Automático"});
        S.put("allsrc", new String[]{"حالت کم‌مصرف: فروشگاه‌ها فقط برای اپ‌هایی که از همون‌جا نصب شدن چک بشن", "البحث في جميع المصادر لكل التطبيقات", "Search all sources for every app", "Buscar en todas las fuentes para cada app"});
        S.put("showsys", new String[]{"اپ‌های سیستمی هم نشون بده", "إظهار تطبيقات النظام أيضاً", "Show system apps too", "Mostrar también apps del sistema"});
        S.put("token", new String[]{"\nتوکن گیت‌هاب (اختیاری، برای وقتی گیت‌هاب محدودیت می‌ده):", "\nرمز غيت هاب (اختياري، عند بلوغ الحد):", "\nGitHub token (optional, for rate limits):", "\nToken de GitHub (opcional, por límites):"});
        S.put("settings", new String[]{"تنظیمات", "الإعدادات", "Settings", "Ajustes"});
        S.put("save_scan", new String[]{"ذخیره و اسکن", "حفظ وفحص", "Save & scan", "Guardar y escanear"});
        S.put("clear", new String[]{"پاک کردن حافظهٔ جستجو", "مسح ذاكرة البحث", "Clear search cache", "Borrar caché de búsqueda"});
        S.put("perm", new String[]{"اول اجازهٔ «نصب برنامه‌های ناشناس» رو به App Updater بده، بعد دوباره بزن", "امنح أولاً إذن «تثبيت التطبيقات غير المعروفة» ثم أعد المحاولة", "First allow \"Install unknown apps\" for this app, then tap again", "Primero permite \"Instalar apps desconocidas\" y vuelve a tocar"});
        S.put("downloading", new String[]{"در حال دانلود…", "جارٍ التنزيل…", "Downloading…", "Descargando…"});
        S.put("pct", new String[]{"٪ · ", "٪ · ", "% · ", "% · "});
        S.put("of", new String[]{" از ", " من ", " of ", " de "});
        S.put("mb", new String[]{" مگ", " م.ب", " MB", " MB"});
        S.put("downloading_sp", new String[]{"در حال دانلود… ", "جارٍ التنزيل… ", "Downloading… ", "Descargando… "});
        S.put("preparing", new String[]{"در حال آماده‌سازی نصب…", "جارٍ تجهيز التثبيت…", "Preparing install…", "Preparando instalación…"});
        S.put("dl_fail", new String[]{"دانلود نشد: ", "فشل التنزيل: ", "Download failed: ", "Falló la descarga: "});
        S.put("updated", new String[]{" آپدیت شد ✅", " تم تحديثه ✅", " updated ✅", " actualizada ✅"});
        S.put("e_conflict", new String[]{"امضای این APK با نسخهٔ نصب‌شده فرق داره. باید اول اپ قبلی رو حذف کنی (داده‌هاش پاک می‌شه)، یا از همون منبع قبلی آپدیت کنی.", "توقيع هذا الـAPK يختلف عن المثبّت. احذف التطبيق القديم أولاً (ستُحذف بياناته) أو حدّث من المصدر الأصلي.", "This APK's signature differs from the installed one. Uninstall the old app first (its data is erased) or update from the original source.", "La firma de este APK difiere de la instalada. Desinstala la app antigua primero (se borran sus datos) o actualiza desde la fuente original."});
        S.put("e_incompat", new String[]{"این APK با گوشیت سازگار نیست (معماری یا نسخهٔ اندروید).", "هذا الـAPK غير متوافق مع هاتفك.", "This APK isn't compatible with your phone.", "Este APK no es compatible con tu teléfono."});
        S.put("e_abort", new String[]{"نصب لغو شد.", "أُلغي التثبيت.", "Install cancelled.", "Instalación cancelada."});
        S.put("e_storage", new String[]{"فضای کافی نیست.", "لا توجد مساحة كافية.", "Not enough storage.", "No hay espacio suficiente."});
        S.put("e_blocked", new String[]{"سیستم جلوی نصب رو گرفت (در شیائومی گاهی باید «MIUI optimization» یا هشدار امنیتی رو تأیید کنی).", "منع النظام التثبيت (في شاومي قد تحتاج لتأكيد تحذير الأمان).", "The system blocked the install (on Xiaomi you may need to confirm the security warning).", "El sistema bloqueó la instalación (en Xiaomi quizá debas confirmar la advertencia de seguridad)."});
        S.put("e_title", new String[]{"نصب نشد", "فشل التثبيت", "Install failed", "No se instaló"});
        S.put("ok", new String[]{"باشه", "حسناً", "OK", "Aceptar"});
        S.put("guide", new String[]{"راهنما", "الدليل", "Guide", "Guía"});
        S.put("about", new String[]{"درباره ما", "من نحن", "About us", "Acerca de"});
        S.put("language", new String[]{"زبان", "اللغة", "Language", "Idioma"});
        S.put("about_text", new String[]{"App Updater: پیدا کردن آپدیت اپ‌های گوشی از گوگل‌پلی، کافه‌بازار، مایکت، گیت‌هاب، F-Droid و IzzyOnDroid.", "App Updater: يجد تحديثات تطبيقات هاتفك من جوجل بلاي وكافه بازار ومايكت وغيت هاب وF-Droid وIzzyOnDroid.", "App Updater: finds updates for your phone's apps on Google Play, Cafe Bazaar, Myket, GitHub, F-Droid and IzzyOnDroid.", "App Updater: encuentra actualizaciones de tus apps en Google Play, Cafe Bazaar, Myket, GitHub, F-Droid e IzzyOnDroid."});
        S.put("guide_text", new String[]{"• با زدن «اسکن» همهٔ اپ‌های نصب‌شده بررسی می‌شن. هر وقت اپ تازه نصب کنی، اسکن دوباره اون رو با برچسب «جدید» نشون می‌ده.\n\n• ترتیب بررسی: اول گوگل‌پلی، بعد کافه‌بازار و مایکت. اگه اپ توی یکی از این‌ها بود، گیت‌هاب بررسی نمی‌شه. اگه نبود، گیت‌هاب و بعد F-Droid و IzzyOnDroid بررسی می‌شن.\n\n• جلوی هر اپ آیکون منبع‌هایی که اپ توشون هست میاد: رنگی یعنی آپدیت جدید داره، خاکستری یعنی نداره.\n\n• روی آیکون هر منبع بزن: برای گیت‌هاب، F-Droid و Izzy فایل دانلود و نصب می‌شه؛ برای پلی، بازار و مایکت همون فروشگاه باز می‌شه.\n\n• اگه نصب خطای «امضا» داد، یعنی اپ از منبع دیگه‌ای نصب شده و باید از همون منبع آپدیت کنی.\n\n• اگه مخزن گیت‌هاب اشتباه پیدا شد، روی اپ نگه دار و مخزن درست رو بنویس (owner/repo).\n\n• فیلترهای بالای فهرست: همه، آپدیت دارند، روی گیت‌هاب، نصب دستی، جدید.\n\n• توی تنظیمات می‌تونی جستجو در همهٔ منابع رو خاموش کنی (کم‌مصرف‌تر) یا توکن گیت‌هاب بذاری.", "• اضغط «فحص» لفحص كل التطبيقات المثبّتة. عند تثبيت تطبيق جديد، يظهر بعد الفحص بعلامة «جديد».\n\n• ترتيب الفحص: جوجل بلاي أولاً، ثم كافه بازار ومايكت. إذا وُجد التطبيق في أحدها لا يُفحص غيت هاب. وإلا يُفحص غيت هاب ثم F-Droid وIzzyOnDroid.\n\n• بجانب كل تطبيق تظهر أيقونات المصادر التي يوجد فيها: الملوّنة تعني وجود تحديث، والرمادية تعني لا يوجد.\n\n• اضغط على أيقونة المصدر: من غيت هاب وF-Droid وIzzy يُنزَّل الملف ويُثبَّت؛ ومن بلاي وبازار ومايكت يُفتح المتجر.\n\n• إذا ظهر خطأ «التوقيع» فالتطبيق مثبّت من مصدر آخر ويجب تحديثه من المصدر نفسه.\n\n• إذا كان مستودع غيت هاب خاطئاً، اضغط مطولاً على التطبيق واكتب المستودع الصحيح (owner/repo).\n\n• المرشّحات أعلى القائمة: الكل، لها تحديث، على غيت هاب، تثبيت يدوي، جديد.\n\n• من الإعدادات يمكنك إيقاف البحث في جميع المصادر (استهلاك أقل) أو إضافة رمز غيت هاب.", "• Tap \"Scan\" to check every installed app. When you install something new, the next scan marks it \"New\".\n\n• Check order: Google Play first, then Cafe Bazaar and Myket. If the app is in one of them, GitHub is skipped. If not, GitHub is checked, then F-Droid and IzzyOnDroid.\n\n• Next to each app you see the icons of the sources it's in: colored means an update is available, grey means none.\n\n• Tap a source icon: GitHub, F-Droid and Izzy download and install the APK; Play, Bazaar and Myket open that store.\n\n• A \"signature\" error means the app came from a different source; update it from that source.\n\n• If the GitHub repo is wrong, long-press the app and type the right one (owner/repo).\n\n• Filters above the list: All, Updates, On GitHub, Sideloaded, New.\n\n• In Settings you can turn off searching all sources (uses less data) or add a GitHub token.", "• Pulsa «Escanear» para revisar todas las apps instaladas. Cuando instales una app nueva, el siguiente escaneo la marca como «Nueva».\n\n• Orden de búsqueda: primero Google Play, luego Cafe Bazaar y Myket. Si la app está en alguna, no se revisa GitHub. Si no, se revisa GitHub y después F-Droid e IzzyOnDroid.\n\n• Junto a cada app verás los iconos de las fuentes donde está: en color significa que hay actualización, en gris que no.\n\n• Toca un icono de fuente: GitHub, F-Droid e Izzy descargan e instalan el APK; Play, Bazaar y Myket abren esa tienda.\n\n• Un error de «firma» significa que la app vino de otra fuente; actualízala desde esa fuente.\n\n• Si el repositorio de GitHub es incorrecto, mantén pulsada la app y escribe el correcto (owner/repo).\n\n• Filtros sobre la lista: Todas, Con actualización, En GitHub, Instalación manual, Nuevas.\n\n• En Ajustes puedes desactivar la búsqueda en todas las fuentes (menos datos) o añadir un token de GitHub."});
    }
    static String t(String k) { String[] v = S.get(k); return v == null ? k : v[lang]; }

    // ---------- colors ----------
    static final int BG = 0xFF0B1020, CARD = 0xFF141C33, TXT = 0xFFE8ECF7, SUB = 0xFF8D97B5, ACC = 0xFF3DDC97, WARN = 0xFFFFB547, BLUE = 0xFF6EA8FF;

    // ---------- sources ----------
    static final String GH = "github", FD = "fdroid", IZ = "izzy", PL = "play", BZ = "bazaar", MK = "myket";
    static final String[] SRC_ORDER = {PL, BZ, MK, GH, FD, IZ};

    static String srcName(String s) {
        switch (s) {
            case GH: return t("gh");
            case FD: return "F-Droid";
            case IZ: return "IzzyOnDroid";
            case PL: return t("play");
            case BZ: return t("bazaar");
            case MK: return t("myket");
        }
        return s;
    }

    int srcIcon(String s) {
        switch (s) {
            case GH: return R.drawable.src_github;
            case FD: return R.drawable.src_fdroid;
            case IZ: return R.drawable.src_izzy;
            case PL: return R.drawable.src_play;
            case BZ: return R.drawable.src_bazaar;
            default: return R.drawable.src_myket;
        }
    }

    // Known GitHub repos for popular sideloaded apps (package -> owner/repo)
    static final Map<String, String> KNOWN = new HashMap<>();
    static {
        KNOWN.put("com.v2ray.ang", "2dust/v2rayNG");
        KNOWN.put("moe.nb4a", "MatsuriDayo/NekoBoxForAndroid");
        KNOWN.put("app.hiddify.com", "hiddify/hiddify-app");
        KNOWN.put("com.github.metacubex.clash.meta", "MetaCubeX/ClashMetaForAndroid");
        KNOWN.put("com.github.shadowsocks", "shadowsocks/shadowsocks-android");
        KNOWN.put("com.termux", "termux/termux-app");
        KNOWN.put("com.junkfood.seal", "JunkFood02/Seal");
        KNOWN.put("dev.imranr.obtainium", "ImranR98/Obtainium");
        KNOWN.put("org.schabi.newpipe", "TeamNewPipe/NewPipe");
        KNOWN.put("ir.morteza.mahvareh", "amirkhorasani08/mahvareh-online");
        KNOWN.put("ir.morteza.apkup", "amirkhorasani08/app-updater");
        KNOWN.put("io.nekohasekai.sagernet", "SagerNet/SagerNet");
        KNOWN.put("org.bepass.oblivion", "bepass-org/oblivion");
        KNOWN.put("com.deniscerri.ytdl", "deniscerri/ytdlnis");
        KNOWN.put("com.github.libretube", "libre-tube/LibreTube");
        KNOWN.put("app.revanced.manager.flutter", "revanced/revanced-manager");
    }

    static class Src {
        String id, ver, apkUrl, page, market, note;
        long vc = -1;
        int state; // 1 newer, 0 same/older, -1 unknown
        boolean probable;
    }

    static class App {
        String pkg, label, verName, installer, installerLabel;
        long verCode, lastUpdate;
        boolean system, isNew, checking;
        String repo, repoFrom;
        final Map<String, Src> src = new HashMap<>();
        final List<String> errors = new ArrayList<>();
        void err(String e) { synchronized (this) { errors.add(e); } }
        boolean hasUpdate() { for (Src s : src.values()) if (s.state == 1) return true; return false; }
        boolean onGithub() { return src.containsKey(GH); }
    }

    static final List<App> all = new ArrayList<>();
    static MainActivity cur;
    final List<App> shown = new ArrayList<>();
    final Handler ui = new Handler(Looper.getMainLooper());
    static ExecutorService pool = Executors.newFixedThreadPool(6);
    static final ExecutorService searchQ = Executors.newSingleThreadExecutor();
    SharedPreferences prefs;
    PackageManager pm;
    Adapter adapter;
    TextView summary;
    ProgressBar bar;
    int filter = 0;
    final List<TextView> chips = new ArrayList<>();
    static final AtomicInteger pending = new AtomicInteger();
    static int scanGen = 0;
    ColorMatrixColorFilter grey;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("p", MODE_PRIVATE);
        pm = getPackageManager();
        lang = prefs.getInt("lang", 0);
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0);
        grey = new ColorMatrixColorFilter(cm);
        cur = this;
        buildUi();
        if (!all.isEmpty() || loadCache()) {
            bar.setVisibility(pending.get() > 0 ? View.VISIBLE : View.GONE);
            refreshList();
        } else {
            scan();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cur = this;
        if (!all.isEmpty() && pending.get() == 0) syncInstalled();
    }

    // ---------- keep results: memory + disk ----------
    File cacheFile() { return new File(getFilesDir(), "scan.json"); }

    void saveCache() {
        try {
            JSONArray arr = new JSONArray();
            synchronized (all) {
                for (App a : all) {
                    JSONObject o = new JSONObject();
                    o.put("pkg", a.pkg); o.put("label", a.label); o.put("vn", a.verName); o.put("vc", a.verCode);
                    o.put("lu", a.lastUpdate); o.put("sys", a.system); o.put("new", a.isNew);
                    if (a.installer != null) o.put("ins", a.installer);
                    if (a.repo != null) o.put("repo", a.repo);
                    if (a.repoFrom != null) o.put("rf", a.repoFrom);
                    JSONArray ss = new JSONArray();
                    synchronized (a) {
                        for (Src x : a.src.values()) {
                            JSONObject j = new JSONObject();
                            j.put("id", x.id); j.put("st", x.state); j.put("vc", x.vc); j.put("pr", x.probable);
                            if (x.ver != null) j.put("ver", x.ver);
                            if (x.apkUrl != null) j.put("apk", x.apkUrl);
                            if (x.page != null) j.put("page", x.page);
                            if (x.market != null) j.put("mk", x.market);
                            if (x.note != null) j.put("note", x.note);
                            ss.put(j);
                        }
                        JSONArray er = new JSONArray();
                        for (String e : a.errors) er.put(e);
                        o.put("err", er);
                    }
                    o.put("src", ss);
                    arr.put(o);
                }
            }
            java.io.FileOutputStream fo = new java.io.FileOutputStream(cacheFile());
            fo.write(arr.toString().getBytes("UTF-8"));
            fo.close();
        } catch (Throwable ignored) {}
    }

    boolean loadCache() {
        try {
            File f = cacheFile();
            if (!f.exists()) return false;
            byte[] b = new byte[(int) f.length()];
            FileInputStream in = new FileInputStream(f);
            int off = 0, n;
            while (off < b.length && (n = in.read(b, off, b.length - off)) > 0) off += n;
            in.close();
            JSONArray arr = new JSONArray(new String(b, "UTF-8"));
            List<App> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                App a = new App();
                a.pkg = o.getString("pkg"); a.label = o.optString("label", a.pkg); a.verName = o.optString("vn", "");
                a.verCode = o.optLong("vc"); a.lastUpdate = o.optLong("lu"); a.system = o.optBoolean("sys");
                a.isNew = o.optBoolean("new"); a.installer = o.has("ins") ? o.getString("ins") : null;
                a.installerLabel = installerLabel(a.installer);
                a.repo = o.has("repo") ? o.getString("repo") : null; a.repoFrom = o.has("rf") ? o.getString("rf") : null;
                JSONArray ss = o.optJSONArray("src");
                if (ss != null) for (int k = 0; k < ss.length(); k++) {
                    JSONObject j = ss.getJSONObject(k);
                    Src x = new Src();
                    x.id = j.getString("id"); x.state = j.optInt("st", -1); x.vc = j.optLong("vc", -1); x.probable = j.optBoolean("pr");
                    x.ver = j.has("ver") ? j.getString("ver") : null; x.apkUrl = j.has("apk") ? j.getString("apk") : null;
                    x.page = j.has("page") ? j.getString("page") : null; x.market = j.has("mk") ? j.getString("mk") : null;
                    x.note = j.has("note") ? j.getString("note") : null;
                    a.src.put(x.id, x);
                }
                JSONArray er = o.optJSONArray("err");
                if (er != null) for (int k = 0; k < er.length(); k++) a.errors.add(er.getString(k));
                list.add(a);
            }
            if (list.isEmpty()) return false;
            synchronized (all) { all.clear(); all.addAll(list); }
            syncInstalled();
            return true;
        } catch (Throwable e) { return false; }
    }

    // re-check only apps that were installed, updated or removed since the last look
    void syncInstalled() {
        boolean showSys = prefs.getBoolean("sys", false);
        Map<String, App> byPkg = new HashMap<>();
        synchronized (all) { for (App a : all) byPkg.put(a.pkg, a); }
        Set<String> known = prefs.getStringSet("known", new HashSet<>());
        Set<String> now = new HashSet<>();
        List<App> toCheck = new ArrayList<>();
        List<App> fresh = new ArrayList<>();
        for (PackageInfo pi : pm.getInstalledPackages(0)) {
            ApplicationInfo ai = pi.applicationInfo;
            if (ai == null) continue;
            boolean sys = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
            if (sys && !showSys) continue;
            if (pm.getLaunchIntentForPackage(pi.packageName) == null && !showSys) continue;
            now.add(pi.packageName);
            long vc = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
            App a = byPkg.get(pi.packageName);
            if (a == null) {
                a = new App();
                a.pkg = pi.packageName;
                a.label = String.valueOf(ai.loadLabel(pm));
                a.system = sys;
                a.isNew = !known.contains(a.pkg);
                fresh.add(a);
            } else if (a.verCode == vc && a.lastUpdate == pi.lastUpdateTime) {
                continue;
            }
            a.verName = pi.versionName == null ? "" : pi.versionName;
            a.verCode = vc;
            a.lastUpdate = pi.lastUpdateTime;
            a.installer = installerOf(a.pkg);
            a.installerLabel = installerLabel(a.installer);
            toCheck.add(a);
        }
        boolean changed = !toCheck.isEmpty();
        synchronized (all) {
            for (java.util.Iterator<App> it = all.iterator(); it.hasNext(); )
                if (!now.contains(it.next().pkg)) { it.remove(); changed = true; }
            all.addAll(fresh);
            Collections.sort(all, (x, y) -> x.label.compareToIgnoreCase(y.label));
        }
        Set<String> merged = new HashSet<>(known); merged.addAll(now);
        prefs.edit().putStringSet("known", merged).apply();
        if (!changed) return;
        for (App a : toCheck) {
            synchronized (a) { a.src.clear(); a.errors.clear(); }
            if (a.repoFrom != null && a.repoFrom.startsWith(t("search_prefix"))) a.repo = null;
            a.checking = true;
            pending.incrementAndGet();
        }
        if (pool.isShutdown()) pool = Executors.newFixedThreadPool(6);
        bar.setVisibility(pending.get() > 0 ? View.VISIBLE : View.GONE);
        refreshList();
        final int gen = scanGen;
        for (final App a : toCheck) pool.execute(() -> check(a, gen));
        if (toCheck.isEmpty()) saveCache();
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    TextView tv(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void buildUi() {
        chips.clear();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setLayoutDirection(dir());
        root.setPadding(dp(12), dp(14), dp(12), 0);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = tv(t("app"), 22, TXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button scanBtn = btn(t("scan"), ACC, 0xFF06281A);
        scanBtn.setOnClickListener(v -> scan());
        top.addView(scanBtn);
        Button lb = btn("🌐 " + LANGS[lang].toUpperCase(), CARD, TXT);
        lb.setOnClickListener(v -> pickLang());
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
        llp.setMarginEnd(dp(8));
        top.addView(lb, 1, llp);
        Button set = btn("⚙", CARD, TXT);
        set.setOnClickListener(v -> settings());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), -2);
        lp.setMarginStart(dp(8));
        top.addView(set, lp);
        root.addView(top);

        summary = tv("", 13, SUB);
        summary.setPadding(0, dp(6), 0, dp(6));
        root.addView(summary);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(true);
        root.addView(bar, new LinearLayout.LayoutParams(-1, dp(4)));

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout ch = new LinearLayout(this);
        String[] names = {t("all"), t("f_upd"), t("f_gh"), t("f_man"), t("f_new")};
        for (int i = 0; i < names.length; i++) {
            final int f = i;
            TextView c = tv(names[i], 13, TXT);
            c.setPadding(dp(14), dp(7), dp(14), dp(7));
            c.setOnClickListener(v -> { filter = f; refreshList(); });
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
            cl.setMarginEnd(dp(6));
            ch.addView(c, cl);
            chips.add(c);
        }
        hs.addView(ch);
        hs.setPadding(0, dp(8), 0, dp(8));
        root.addView(hs);

        ListView lv = new ListView(this);
        lv.setDivider(null);
        lv.setDividerHeight(dp(8));
        lv.setClipToPadding(false);
        lv.setPadding(0, 0, 0, dp(16));
        adapter = new Adapter();
        lv.setAdapter(adapter);
        lv.setOnItemClickListener((p, v, pos, id) -> details(shown.get(pos)));
        lv.setOnItemLongClickListener((p, v, pos, id) -> { editRepo(shown.get(pos)); return true; });
        root.addView(lv, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    Button btn(String s, int bg, int fg) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(14);
        b.setBackground(round(bg, 12));
        b.setMinHeight(dp(38));
        b.setMinimumHeight(dp(38));
        b.setPadding(dp(14), 0, dp(14), 0);
        return b;
    }

    // ---------- scanning ----------
    void scan() {
        scanGen++;
        final int gen = scanGen;
        pool.shutdownNow();
        pool = Executors.newFixedThreadPool(6);
        synchronized (all) { all.clear(); }
        pending.set(0);
        boolean showSys = prefs.getBoolean("sys", false);
        Set<String> known = prefs.getStringSet("known", null);
        boolean firstRun = known == null;
        Set<String> now = new HashSet<>();
        List<PackageInfo> pkgs = pm.getInstalledPackages(0);
        for (PackageInfo pi : pkgs) {
            ApplicationInfo ai = pi.applicationInfo;
            if (ai == null) continue;
            boolean sys = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
            if (sys && !showSys) continue;
            if (pm.getLaunchIntentForPackage(pi.packageName) == null && !showSys) continue;
            App a = new App();
            a.pkg = pi.packageName;
            a.label = String.valueOf(ai.loadLabel(pm));
            a.verName = pi.versionName == null ? "" : pi.versionName;
            a.verCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
            a.lastUpdate = pi.lastUpdateTime;
            a.system = sys;
            a.installer = installerOf(a.pkg);
            a.installerLabel = installerLabel(a.installer);
            a.isNew = !firstRun && !known.contains(a.pkg);
            a.checking = true;
            now.add(a.pkg);
            synchronized (all) { all.add(a); }
        }
        Set<String> merged = new HashSet<>(now);
        if (known != null) merged.addAll(known);
        prefs.edit().putStringSet("known", merged).apply();
        Collections.sort(all, (x, y) -> x.label.compareToIgnoreCase(y.label));
        pending.set(all.size());
        bar.setVisibility(View.VISIBLE);
        refreshList();
        for (final App a : all) pool.execute(() -> check(a, gen));
    }

    String installerOf(String pkg) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                InstallSourceInfo i = pm.getInstallSourceInfo(pkg);
                String s = i.getInstallingPackageName();
                if (s == null) s = i.getInitiatingPackageName();
                return s;
            }
            return pm.getInstallerPackageName(pkg);
        } catch (Throwable t) { return null; }
    }

    static String installerLabel(String i) {
        if (i == null) return t("unknown");
        switch (i) {
            case "com.android.vending": return t("play");
            case "com.farsitel.bazaar": return t("bazaar");
            case "ir.mservices.market": return t("myket");
            case "org.fdroid.fdroid": case "org.fdroid.basic": return "F-Droid";
            case "com.looker.droidify": return "Droid-ify";
            case "com.machiav3lli.fdroid": return "Neo Store";
            case "dev.imranr.obtainium": return "Obtainium";
            case "com.xiaomi.market": case "com.xiaomi.mipicks": return t("getapps");
            case "com.google.android.packageinstaller": case "com.android.packageinstaller":
            case "com.miui.packageinstaller": case "com.samsung.android.packageinstaller":
                return t("manual_apk");
            case "ir.morteza.apkup": return t("app");
            case "com.android.shell": return "ADB";
        }
        return i;
    }

    static boolean manual(App a) {
        return a.installer == null || a.installerLabel.startsWith(t("f_man")) || "dev.imranr.obtainium".equals(a.installer)
                || "ir.morteza.apkup".equals(a.installer) || "com.android.shell".equals(a.installer);
    }

    void check(App a, int gen) {
        try {
            boolean allSrc = prefs.getBoolean("all", true);
            String ins0 = a.installer == null ? "" : a.installer;
            // 1) stores first: Google Play, then Cafe Bazaar, then Myket
            if (allSrc || ins0.equals("com.android.vending")) play(a);
            if (allSrc || ins0.equals("com.farsitel.bazaar")) bazaar(a);
            if (allSrc || ins0.equals("ir.mservices.market")) myket(a);
            boolean inStore;
            synchronized (a) { inStore = a.src.containsKey(PL) || a.src.containsKey(BZ) || a.src.containsKey(MK); }
            String override = prefs.getString("repo:" + a.pkg, null);
            boolean forceGh = override != null && !override.equals("-");
            // 2) only when not in a store (or the user pinned a repo): GitHub, then F-Droid and IzzyOnDroid
            if (!inStore || forceGh) {
                String repo = findRepo(a);
                if (repo != null) github(a, repo);
            }
            if (!inStore) {
                fdroidLike(a, FD, "https://f-droid.org/api/v1/packages/", "https://f-droid.org/repo/", "https://f-droid.org/packages/");
                fdroidLike(a, IZ, "https://apt.izzysoft.de/fdroid/api/v1/packages/", "https://apt.izzysoft.de/fdroid/repo/", "https://apt.izzysoft.de/fdroid/index/apk/");
            }
        } catch (Throwable ignored) {
        } finally {
            a.checking = false;
            int left = pending.decrementAndGet();
            if (gen == scanGen) {
                MainActivity m = cur != null ? cur : this;
                if (left <= 0) m.saveCache();
                ui.post(() -> { MainActivity c = cur; if (c == null) return; if (left <= 0) c.bar.setVisibility(View.GONE); c.refreshList(); });
            }
        }
    }

    // ---------- network ----------
    String get(String url, boolean gh) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(25000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124 Mobile Safari/537.36");
        c.setRequestProperty("Accept-Language", "en-US,en;q=0.8");
        if (gh) {
            c.setRequestProperty("Accept", "application/vnd.github+json");
            String tok = prefs.getString("token", "");
            if (!tok.isEmpty()) c.setRequestProperty("Authorization", "Bearer " + tok);
        }
        int code = c.getResponseCode();
        if ((code == 403 || code == 429) && gh) throw new RateLimit();
        if (code >= 400) return null;
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        in.close();
        return bo.toString("UTF-8");
    }

    static class RateLimit extends Exception {}
    volatile long rateLimitedUntil = 0;

    void fdroidLike(App a, String id, String api, String repo, String page) {
        try {
            String s = get(api + a.pkg, false);
            if (s == null) return;
            JSONObject o = new JSONObject(s);
            long sug = Long.parseLong(o.optString("suggestedVersionCode", "-1"));
            JSONArray ps = o.optJSONArray("packages");
            String vn = null;
            if (ps != null) for (int i = 0; i < ps.length(); i++) {
                JSONObject p = ps.getJSONObject(i);
                if (Long.parseLong(p.optString("versionCode", "-1")) == sug) { vn = p.optString("versionName"); break; }
            }
            Src x = new Src();
            x.id = id;
            x.vc = sug;
            x.ver = vn != null ? vn : String.valueOf(sug);
            x.apkUrl = repo + a.pkg + "_" + sug + ".apk";
            x.page = page + a.pkg;
            if (id.equals(FD)) x.market = "fdroid.app://details?id=" + a.pkg;
            x.state = sug > a.verCode ? 1 : 0;
            synchronized (a) { a.src.put(id, x); }
        } catch (Throwable t) { a.err(srcName(id) + ": " + t.getClass().getSimpleName()); }
    }

    String findRepo(App a) {
        String ov = prefs.getString("repo:" + a.pkg, null);
        if ("-".equals(ov)) return null;
        if (ov != null) { a.repo = ov; a.repoFrom = t("by_hand"); return ov; }
        if (KNOWN.containsKey(a.pkg)) { a.repo = KNOWN.get(a.pkg); a.repoFrom = t("builtin"); return a.repo; }
        // big package -> GitHub map built from F-Droid + IzzyOnDroid indexes
        JSONObject map = ghMap();
        if (map != null && map.has(a.pkg)) { a.repo = map.optString(a.pkg); a.repoFrom = t("fdlist"); return a.repo; }
        // GitHub search only for manually installed apps
        if (!manual(a)) return null;
        String sk = "gs:" + a.pkg;
        String sc = prefs.getString(sk, null);
        if (sc != null && System.currentTimeMillis() - prefs.getLong(sk + ":t", 0) < 3L * 86400000L) {
            if (sc.isEmpty()) return null;
            a.repo = sc; a.repoFrom = t("searched"); return sc;
        }
        final String[] out = {null};
        try {
            searchQ.submit(() -> {
                try {
                    out[0] = ghSearch(a.pkg);
                    prefs.edit().putString(sk, out[0] == null ? "" : out[0]).putLong(sk + ":t", System.currentTimeMillis()).apply();
                    Thread.sleep(prefs.getString("token", "").isEmpty() ? 6500 : 2200);
                } catch (Throwable ignored) {}
            }).get();
        } catch (Throwable ignored) {}
        if (out[0] != null) { a.repo = out[0]; a.repoFrom = t("searched"); }
        return out[0];
    }

    volatile JSONObject ghMapObj;
    synchronized JSONObject ghMap() {
        if (ghMapObj != null) return ghMapObj;
        File f = new File(getFilesDir(), "github-map.json");
        try {
            if (!f.exists() || System.currentTimeMillis() - f.lastModified() > 3L * 86400000L) {
                String s = get("https://amirkhorasani08.github.io/mahvareh-online/apkup/github-map.json", false);
                if (s != null && s.startsWith("{")) {
                    OutputStream os = new FileOutputStream(f);
                    os.write(s.getBytes("UTF-8"));
                    os.close();
                }
            }
            if (f.exists()) {
                InputStream in = new FileInputStream(f);
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[65536]; int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                in.close();
                ghMapObj = new JSONObject(bo.toString("UTF-8"));
            }
        } catch (Throwable ignored) {}
        return ghMapObj;
    }

    static String ghFrom(String text) {
        Matcher m = Pattern.compile("(?m)^(?:SourceCode|Repo):\\s*https?://github\\.com/([\\w.-]+/[\\w.-]+?)(?:\\.git)?/?\\s*$").matcher(text);
        return m.find() ? m.group(1) : null;
    }

    String ghSearch(String pkg) throws Exception {
        if (System.currentTimeMillis() < rateLimitedUntil) return null;
        try {
            String q = URLEncoder.encode("\"" + pkg + "\" in:name,description,readme fork:false", "UTF-8");
            String s = get("https://api.github.com/search/repositories?per_page=3&q=" + q, true);
            if (s == null) return null;
            JSONArray items = new JSONObject(s).optJSONArray("items");
            if (items == null) return null;
            for (int i = 0; i < items.length(); i++) {
                String full = items.getJSONObject(i).getString("full_name");
                // must publish an APK in its releases to count
                String tag = latestTagHtml(full);
                if (tag != null && apkFromHtml(full, tag) != null) return full;
            }
        } catch (RateLimit r) { rateLimitedUntil = System.currentTimeMillis() + 60000; }
        return null;
    }

    String latestTagHtml(String repo) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL("https://github.com/" + repo + "/releases/latest").openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 apkup");
        int code = c.getResponseCode();
        String loc = c.getHeaderField("Location");
        c.disconnect();
        if (code / 100 == 3 && loc != null && loc.contains("/releases/tag/")) return Uri.decode(loc.substring(loc.indexOf("/releases/tag/") + 14));
        return null;
    }

    String apkFromHtml(String repo, String tag) throws Exception {
        String h = get("https://github.com/" + repo + "/releases/expanded_assets/" + Uri.encode(tag), false);
        if (h == null) return null;
        Matcher m = Pattern.compile("href=\"(/[^\"]+/releases/download/[^\"]+\\.apk)\"").matcher(h);
        JSONArray arr = new JSONArray();
        while (m.find()) {
            String u = m.group(1);
            JSONObject o = new JSONObject();
            o.put("name", Uri.decode(u.substring(u.lastIndexOf('/') + 1)));
            o.put("browser_download_url", "https://github.com" + u);
            arr.put(o);
        }
        return bestApk(arr);
    }

    void github(App a, String repo) {
        // 1) HTML redirect: not limited by the GitHub API quota
        try {
            String tag = latestTagHtml(repo);
            if (tag != null) {
                Src x = new Src();
                x.id = GH;
                x.ver = tag;
                x.page = "https://github.com/" + repo + "/releases/tag/" + Uri.encode(tag);
                x.probable = a.repoFrom != null && a.repoFrom.startsWith(t("search_prefix"));
                int c = cmpVer(tag, a.verName);
                x.state = c > 0 ? 1 : (c == Integer.MIN_VALUE ? -1 : 0);
                if (x.state == 1) {
                    x.apkUrl = apkFromHtml(repo, tag);
                    if (x.apkUrl == null) x.note = t("no_apk");
                }
                if (x.probable) x.note = (x.note == null ? "" : x.note + " · ") + t("unsure");
                synchronized (a) { a.src.put(GH, x); }
                return;
            }
        } catch (Throwable t) { a.err(t("gh_colon") + t.getClass().getSimpleName()); }
        // 2) API (handles repos with only pre-releases)
        if (System.currentTimeMillis() < rateLimitedUntil) { noteGh(a, repo, t("ratelimit")); return; }
        try {
            String s = get("https://api.github.com/repos/" + repo + "/releases?per_page=6", true);
            if (s == null) { noteGh(a, repo, t("no_rel")); return; }
            JSONArray arr = new JSONArray(s);
            JSONObject pick = null, pre = null;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject r = arr.getJSONObject(i);
                if (r.optBoolean("draft")) continue;
                if (r.optBoolean("prerelease")) { if (pre == null) pre = r; continue; }
                pick = r; break;
            }
            if (pick == null) pick = pre;
            if (pick == null) { noteGh(a, repo, t("no_rel2")); return; }
            Src x = new Src();
            x.id = GH;
            x.ver = pick.optString("tag_name");
            x.page = pick.optString("html_url", "https://github.com/" + repo + "/releases");
            x.apkUrl = bestApk(pick.optJSONArray("assets"));
            x.probable = a.repoFrom != null && a.repoFrom.startsWith(t("search_prefix"));
            int c = cmpVer(x.ver, a.verName);
            x.state = c > 0 ? 1 : (c == Integer.MIN_VALUE ? -1 : 0);
            if (x.state == 1 && x.apkUrl == null) x.note = t("no_apk");
            if (x.probable) x.note = (x.note == null ? "" : x.note + " · ") + t("unsure");
            synchronized (a) { a.src.put(GH, x); }
        } catch (RateLimit r) {
            rateLimitedUntil = System.currentTimeMillis() + 60000;
            noteGh(a, repo, t("ratelimit"));
        } catch (Throwable ignored) {}
    }

    void noteGh(App a, String repo, String note) {
        Src x = new Src();
        x.id = GH; x.ver = "?"; x.state = -1; x.note = note;
        x.page = "https://github.com/" + repo;
        synchronized (a) { a.src.put(GH, x); }
    }

    String bestApk(JSONArray assets) throws Exception {
        if (assets == null) return null;
        String abi = Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "arm64-v8a";
        String best = null; int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject as = assets.getJSONObject(i);
            String n = as.optString("name").toLowerCase();
            if (!n.endsWith(".apk")) continue;
            int sc = 0;
            boolean hasAbi = n.contains("arm64") || n.contains("armeabi") || n.contains("arm7") || n.contains("x86") || n.contains("v7a");
            if (abi.startsWith("arm64") && n.contains("arm64")) sc += 5;
            else if (abi.startsWith("armeabi") && (n.contains("armeabi") || n.contains("v7a") || n.contains("arm7"))) sc += 5;
            else if (abi.startsWith("x86_64") && n.contains("x86_64")) sc += 5;
            else if (n.contains("universal")) sc += 3;
            else if (hasAbi) sc -= 10;
            if (n.contains("fdroid") || n.contains("foss")) sc -= 2;
            if (n.contains("tv")) sc -= 4;
            if (n.contains("debug")) sc -= 1;
            if (n.contains("wear")) sc -= 4;
            if (sc > bestScore) { bestScore = sc; best = as.optString("browser_download_url"); }
        }
        return best;
    }

    static final String PLAY_HELPER = "https://apkup-play.5s45ut8udt.workers.dev/?id=";

    void play(App a) {
        String ver = null; long upd = 0; boolean found = false, gone = false;
        // 1) helper on Cloudflare (reads Play from the US, works where Google blocks the phone's IP)
        try {
            String js = get(PLAY_HELPER + a.pkg, false);
            if (js != null) {
                JSONObject o = new JSONObject(js);
                int st = o.optInt("s");
                if (st == 404) gone = true;
                if (st == 200 && (o.has("v") || o.has("u"))) {
                    found = true;
                    ver = o.optString("v", null);
                    upd = o.optLong("u", 0) * 1000L;
                }
            }
        } catch (Throwable ignored) {}
        // 2) Play directly
        if (!found && !gone) {
            try {
                String h = get("https://play.google.com/store/apps/details?id=" + a.pkg + "&hl=en&gl=US", false);
                if (h != null) {
                    int k = h.indexOf("key: 'ds:5'");
                    if (k >= 0) {
                        String js = bracket(h, h.indexOf("data:", k) + 5);
                        if (js != null) {
                            JSONArray info = new JSONArray(js).getJSONArray(1).getJSONArray(2);
                            try { ver = info.getJSONArray(140).getJSONArray(0).getJSONArray(0).getString(0); } catch (Throwable ignored) {}
                            try { upd = info.getJSONArray(145).getJSONArray(0).getJSONArray(1).getLong(0) * 1000L; } catch (Throwable ignored) {}
                            found = ver != null || upd > 0;
                        }
                    }
                }
            } catch (Throwable t) { a.err(t("play_colon") + t.getClass().getSimpleName()); }
            if (!found && "com.android.vending".equals(a.installer)) a.err(t("play_err1"));
        }
        if (!found) return;
        Src x = new Src();
        x.id = PL;
        x.page = "https://play.google.com/store/apps/details?id=" + a.pkg;
        x.market = "market://details?id=" + a.pkg;
        int c = Integer.MIN_VALUE;
        if (ver != null && !ver.equals("null") && !ver.isEmpty()) {
            x.ver = ver;
            c = cmpVer(ver, a.verName);
        }
        if (c != Integer.MIN_VALUE) {
            x.state = c > 0 ? 1 : 0;
        } else if (upd > 0) {
            // Play hides the version ("varies with device"): compare its last update with this phone's install time
            if (x.ver == null) x.ver = t("varies");
            x.probable = true;
            x.state = upd > a.lastUpdate + 2 * 3600000L ? 1 : 0;
            if (x.state == 1) x.note = t("play_date");
        } else return;
        synchronized (a) { a.src.put(PL, x); }
    }

    // extract a balanced JSON array starting at index i (skips strings)
    static String bracket(String s, int i) {
        while (i < s.length() && s.charAt(i) != '[') i++;
        int depth = 0; boolean str = false;
        for (int j = i; j < s.length(); j++) {
            char ch = s.charAt(j);
            if (str) { if (ch == '\\') j++; else if (ch == '"') str = false; continue; }
            if (ch == '"') str = true;
            else if (ch == '[') depth++;
            else if (ch == ']') { depth--; if (depth == 0) return s.substring(i, j + 1); }
        }
        return null;
    }

    void storePage(App a, String id, String url, String market) {
        try {
            String h = get(url, false);
            if (h == null) return;
            Matcher m = Pattern.compile("\"softwareVersion\"\\s*:\\s*\"([^\"]+)\"").matcher(h);
            if (!m.find()) return;
            Src x = new Src();
            x.id = id; x.ver = m.group(1); x.page = url; x.market = market;
            int c = cmpVer(x.ver, a.verName);
            x.state = c > 0 ? 1 : (c == Integer.MIN_VALUE ? -1 : 0);
            synchronized (a) { a.src.put(id, x); }
        } catch (Throwable t) { a.err(srcName(id) + ": " + t.getClass().getSimpleName()); }
    }

    void bazaar(App a) { storePage(a, BZ, "https://cafebazaar.ir/app/" + a.pkg, "bazaar://details?id=" + a.pkg); }
    void myket(App a) { storePage(a, MK, "https://myket.ir/app/" + a.pkg, "myket://details?id=" + a.pkg); }

    // version compare: returns MIN_VALUE when unknown
    static int cmpVer(String a, String b) {
        List<Long> x = nums(a), y = nums(b);
        if (x == null || y == null) return Integer.MIN_VALUE;
        for (int i = 0; i < Math.max(x.size(), y.size()); i++) {
            long p = i < x.size() ? x.get(i) : 0, q = i < y.size() ? y.get(i) : 0;
            if (p != q) return p > q ? 1 : -1;
        }
        return 0;
    }

    static List<Long> nums(String s) {
        if (s == null) return null;
        Matcher m = Pattern.compile("\\d+(?:\\.\\d+)*").matcher(s);
        if (!m.find()) return null;
        List<Long> r = new ArrayList<>();
        for (String p : m.group().split("\\.")) {
            try { r.add(Long.parseLong(p.length() > 15 ? p.substring(0, 15) : p)); } catch (Exception e) { r.add(0L); }
        }
        return r;
    }

    // ---------- list ----------
    void refreshList() {
        shown.clear();
        int upd = 0, gh = 0, newc = 0;
        List<App> snap; synchronized (all) { snap = new ArrayList<>(all); }
        for (App a : snap) {
            if (a.hasUpdate()) upd++;
            if (a.onGithub()) gh++;
            if (a.isNew) newc++;
            boolean ok = filter == 0 || (filter == 1 && a.hasUpdate()) || (filter == 2 && a.onGithub()) || (filter == 3 && manual(a)) || (filter == 4 && a.isNew);
            if (ok) shown.add(a);
        }
        Collections.sort(shown, new Comparator<App>() {
            public int compare(App x, App y) {
                int s = Boolean.compare(y.hasUpdate(), x.hasUpdate());
                if (s != 0) return s;
                s = Boolean.compare(y.isNew, x.isNew);
                if (s != 0) return s;
                s = Integer.compare(y.src.size() > 0 ? 1 : 0, x.src.size() > 0 ? 1 : 0);
                if (s != 0) return s;
                return x.label.compareToIgnoreCase(y.label);
            }
        });
        String sm = all.size() + t("s_apps") + upd + t("s_upd") + gh + t("s_gh") + (newc > 0 ? " · " + newc + t("s_new") : "");
        if (pending.get() > 0) sm += t("s_checking") + pending.get();
        summary.setText(sm);
        for (int i = 0; i < chips.size(); i++) chips.get(i).setBackground(round(i == filter ? 0xFF234A3A : CARD, 16));
        adapter.notifyDataSetChanged();
    }

    class Adapter extends BaseAdapter {
        public int getCount() { return shown.size(); }
        public Object getItem(int i) { return shown.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int pos, View cv, ViewGroup parent) {
            Holder h;
            if (cv == null) {
                h = new Holder();
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(10), dp(12), dp(10));
                row.setBackground(round(CARD, 16));
                row.setLayoutDirection(dir());
                h.icon = new ImageView(MainActivity.this);
                row.addView(h.icon, new LinearLayout.LayoutParams(dp(44), dp(44)));
                LinearLayout mid = new LinearLayout(MainActivity.this);
                mid.setOrientation(LinearLayout.VERTICAL);
                mid.setPadding(dp(10), 0, dp(10), 0);
                h.name = tv("", 15, TXT);
                h.name.setTypeface(Typeface.DEFAULT_BOLD);
                h.name.setSingleLine(true);
                h.meta = tv("", 12, SUB);
                h.meta.setSingleLine(true);
                h.srcs = new LinearLayout(MainActivity.this);
                h.srcs.setPadding(0, dp(6), 0, 0);
                mid.addView(h.name);
                mid.addView(h.meta);
                mid.addView(h.srcs);
                row.addView(mid, new LinearLayout.LayoutParams(0, -2, 1));
                h.action = btn("", ACC, 0xFF06281A);
                h.action.setTextSize(13);
                row.addView(h.action, new LinearLayout.LayoutParams(-2, dp(38)));
                cv = row;
                cv.setTag(h);
            } else h = (Holder) cv.getTag();
            final App a = shown.get(pos);
            try { h.icon.setImageDrawable(pm.getApplicationIcon(a.pkg)); } catch (Throwable t) { h.icon.setImageDrawable(null); }
            h.name.setText((a.isNew ? "🆕 " : "") + a.label);
            h.meta.setText("v" + a.verName + " · " + a.installerLabel + (a.checking ? " · ⏳" : ""));
            h.srcs.removeAllViews();
            synchronized (a) {
                for (final String id : SRC_ORDER) {
                    Src s0 = a.src.get(id);
                    if (s0 == null && !a.checking && id.equals(homeSrc(a)) && !id.equals(GH)) s0 = placeholder(a, id);
                    if (s0 == null) continue;
                    final Src s = s0;
                    ImageView iv = new ImageView(MainActivity.this);
                    iv.setImageResource(srcIcon(id));
                    if (s.state != 1) { iv.setColorFilter(grey); iv.setAlpha(0.55f); }
                    iv.setOnClickListener(v -> srcAction(a, s));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(24), dp(24));
                    lp.setMarginEnd(dp(6));
                    h.srcs.addView(iv, lp);
                }
            }
            h.srcs.setVisibility(h.srcs.getChildCount() > 0 ? View.VISIBLE : View.GONE);
            final Src best = bestUpdate(a);
            if (best != null) {
                h.action.setVisibility(View.VISIBLE);
                boolean direct = best.apkUrl != null && (best.id.equals(GH) || best.id.equals(FD) || best.id.equals(IZ));
                h.action.setText(direct ? t("update") : t("go") + srcName(best.id));
                h.action.setBackground(round(direct ? ACC : WARN, 12));
                h.action.setOnClickListener(v -> srcAction(a, best));
            } else h.action.setVisibility(View.GONE);
            return cv;
        }
    }

    static class Holder { ImageView icon; TextView name, meta; LinearLayout srcs; Button action; }

    static String homeSrc(App a) {
        String ins = a.installer == null ? "" : a.installer;
        return ins.equals("com.android.vending") ? PL : ins.equals("com.farsitel.bazaar") ? BZ : ins.equals("ir.mservices.market") ? MK
                : (ins.startsWith("org.fdroid") || ins.equals("com.looker.droidify") || ins.equals("com.machiav3lli.fdroid")) ? FD : GH;
    }

    static Src placeholder(App a, String id) {
        Src x = new Src();
        x.id = id; x.ver = "?"; x.state = -1;
        x.note = t("ph_note");
        if (id.equals(PL)) { x.page = "https://play.google.com/store/apps/details?id=" + a.pkg; x.market = "market://details?id=" + a.pkg; }
        else if (id.equals(BZ)) { x.page = "https://cafebazaar.ir/app/" + a.pkg; x.market = "bazaar://details?id=" + a.pkg; }
        else if (id.equals(MK)) { x.page = "https://myket.ir/app/" + a.pkg; x.market = "myket://details?id=" + a.pkg; }
        else { x.page = "https://f-droid.org/packages/" + a.pkg; }
        return x;
    }

    // Prefer the source the app was installed from, then direct-install sources
    Src bestUpdate(App a) {
        synchronized (a) {
            String home = homeSrc(a);
            Src h = a.src.get(home);
            if (h != null && h.state == 1) return h;
            for (String id : SRC_ORDER) { Src s = a.src.get(id); if (s != null && s.state == 1 && !s.probable) return s; }
            for (String id : SRC_ORDER) { Src s = a.src.get(id); if (s != null && s.state == 1) return s; }
        }
        return null;
    }

    void srcAction(final App a, final Src s) {
        StringBuilder msg = new StringBuilder();
        msg.append(t("on_phone")).append(a.verName).append("\n");
        msg.append(t("ver_of")).append(srcName(s.id)).append(": ").append(s.ver == null ? "?" : s.ver).append("\n");
        msg.append(s.state == 1 ? t("has_upd") : s.state == 0 ? t("uptodate") : t("nocmp")).append("\n");
        if (s.id.equals(GH) && a.repo != null) msg.append(t("repo_colon")).append(a.repo).append(" (").append(a.repoFrom).append(")\n");
        if (s.note != null) msg.append(s.note).append("\n");
        boolean direct = s.apkUrl != null && (s.id.equals(GH) || s.id.equals(FD) || s.id.equals(IZ));
        if (direct && !installerMatches(a, s.id)) msg.append(t("sig_warn"));
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(a.label + " · " + srcName(s.id)).setMessage(msg.toString());
        if (direct) b.setPositiveButton(s.state == 1 ? t("dl_upd") : t("dl_inst"), (d, w) -> download(a, s));
        else if (s.market != null) b.setPositiveButton(t("open_x") + srcName(s.id), (d, w) -> openStore(s));
        b.setNeutralButton(t("webpage"), (d, w) -> open(s.page));
        b.setNegativeButton(t("close"), null);
        b.show();
    }

    boolean installerMatches(App a, String id) {
        String ins = a.installer == null ? "" : a.installer;
        if (id.equals(FD)) return ins.startsWith("org.fdroid") || ins.equals("com.looker.droidify") || ins.equals("com.machiav3lli.fdroid");
        return manual(a);
    }

    void openStore(Src s) {
        try { Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(s.market)); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
        catch (Throwable t) { open(s.page); }
    }

    void open(String url) {
        if (url == null) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Throwable t) { toast(t("nobrowser")); }
    }

    void details(App a) {
        StringBuilder m = new StringBuilder();
        m.append(a.pkg).append(t("d_ver")).append(a.verName).append(" (").append(a.verCode).append(t("d_from")).append(a.installerLabel).append("\n");
        if (a.repo != null) m.append(t("gh_colon")).append(a.repo).append(" (").append(a.repoFrom).append(")\n");
        m.append("\n");
        synchronized (a) {
            if (a.src.isEmpty()) m.append(a.checking ? t("checking") : t("nowhere"));
            for (String id : SRC_ORDER) {
                Src s = a.src.get(id);
                if (s == null) continue;
                m.append(s.state == 1 ? "🟢 " : "⚪ ").append(srcName(id)).append(": ").append(s.ver).append(s.state == 1 ? t("newer") : "").append("\n");
            }
        }
        synchronized (a) { if (!a.errors.isEmpty()) m.append(t("errors")).append(android.text.TextUtils.join(t("comma"), a.errors)).append("\n"); }
        m.append(t("d_hint"));
        new AlertDialog.Builder(this).setTitle(a.label).setMessage(m.toString())
                .setPositiveButton(t("gh_repo"), (d, w) -> editRepo(a))
                .setNegativeButton(t("close"), null).show();
    }

    void editRepo(final App a) {
        final EditText e = new EditText(this);
        e.setHint(t("repo_hint"));
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        String cur = prefs.getString("repo:" + a.pkg, a.repo);
        if (cur != null && !cur.equals("-")) e.setText(cur);
        new AlertDialog.Builder(this).setTitle(t("gh_repo_sp") + a.label).setView(e)
                .setPositiveButton(t("save"), (d, w) -> {
                    String v = e.getText().toString().trim().replaceFirst("^https?://github\\.com/", "").replaceAll("\\.git$|/+$", "");
                    String[] p = v.split("/");
                    if (p.length >= 2) { prefs.edit().putString("repo:" + a.pkg, p[0] + "/" + p[1]).apply(); recheck(a); }
                    else toast(t("repo_fmt"));
                })
                .setNeutralButton(t("not_gh"), (d, w) -> { prefs.edit().putString("repo:" + a.pkg, "-").apply(); synchronized (a) { a.src.remove(GH); } a.repo = null; refreshList(); })
                .setNegativeButton(t("auto"), (d, w) -> { prefs.edit().remove("repo:" + a.pkg).remove("gs:" + a.pkg).apply(); recheck(a); })
                .show();
    }

    void recheck(final App a) {
        synchronized (a) { a.src.clear(); }
        a.repo = null; a.checking = true;
        pending.incrementAndGet();
        bar.setVisibility(View.VISIBLE);
        refreshList();
        final int gen = scanGen;
        pool.execute(() -> check(a, gen));
    }

    void settings() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(8), dp(20), 0);
        l.setLayoutDirection(dir());
        final CheckBox full = new CheckBox(this);
        full.setText(t("allsrc"));
        full.setChecked(prefs.getBoolean("all", true));
        final CheckBox sys = new CheckBox(this);
        sys.setText(t("showsys"));
        sys.setChecked(prefs.getBoolean("sys", false));
        TextView t = new TextView(this);
        t.setText(t("token"));
        final EditText tok = new EditText(this);
        tok.setSingleLine(true);
        tok.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tok.setText(prefs.getString("token", ""));
        l.addView(full); l.addView(sys); l.addView(t); l.addView(tok);
        LinearLayout links = new LinearLayout(this);
        links.setPadding(0, dp(14), 0, dp(4));
        Button g = btn("📖 " + t("guide"), 0xFF22305A, Color.WHITE);
        g.setOnClickListener(v -> guide());
        Button ab = btn("ℹ️ " + t("about"), 0xFF22305A, Color.WHITE);
        ab.setOnClickListener(v -> about());
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, -2, 1);
        bl.setMarginEnd(dp(8));
        links.addView(g, bl);
        links.addView(ab, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(links);
        new AlertDialog.Builder(this).setTitle(t("settings")).setView(l)
                .setPositiveButton(t("save_scan"), (d, w) -> {
                    prefs.edit().putBoolean("all", full.isChecked()).putBoolean("sys", sys.isChecked())
                            .putString("token", tok.getText().toString().trim()).apply();
                    scan();
                })
                .setNeutralButton(t("clear"), (d, w) -> {
                    SharedPreferences.Editor ed = prefs.edit();
                    for (String k : prefs.getAll().keySet()) if (k.startsWith("gs:") || k.startsWith("fdmeta:")) ed.remove(k);
                    ed.apply();
                    new File(getFilesDir(), "github-map.json").delete();
                    ghMapObj = null;
                    scan();
                })
                .setNegativeButton(t("close"), null).show();
    }

    int dir() { return lang <= 1 ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR; }

    void pickLang() {
        new AlertDialog.Builder(this).setTitle(t("language")).setSingleChoiceItems(LANG_NAMES, lang, (d, w) -> {
            d.dismiss();
            if (w == lang) return;
            prefs.edit().putInt("lang", w).apply();
            lang = w;
            buildUi();
            bar.setVisibility(pending.get() > 0 ? View.VISIBLE : View.GONE);
            refreshList();
        }).show();
    }

    void guide() {
        TextView tv = tv(t("guide_text"), 15, 0xFFE8E8F2);
        tv.setPadding(dp(22), dp(12), dp(22), dp(8));
        tv.setLineSpacing(0, 1.25f);
        tv.setTextDirection(lang <= 1 ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.addView(tv);
        new AlertDialog.Builder(this).setTitle(t("guide")).setView(sv).setPositiveButton(t("ok"), null).show();
    }

    void about() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(22), dp(12), dp(22), dp(4));
        l.setLayoutDirection(dir());
        TextView tx = tv(t("about_text") + "\n\nv" + versionName(), 15, 0xFFE8E8F2);
        l.addView(tx);
        Button gh = btn("GitHub · amirkhorasani08", 0xFF24292F, Color.WHITE);
        gh.setOnClickListener(v -> open("https://github.com/amirkhorasani08"));
        Button tw = btn("X (Twitter) · @amirkhorasani63", 0xFF000000, Color.WHITE);
        tw.setOnClickListener(v -> open("https://x.com/amirkhorasani63"));
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(-1, -2);
        p1.topMargin = dp(14);
        l.addView(gh, p1);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(-1, -2);
        p2.topMargin = dp(8);
        l.addView(tw, p2);
        new AlertDialog.Builder(this).setTitle(t("about")).setView(l).setPositiveButton(t("close"), null).show();
    }

    String versionName() {
        try { return pm.getPackageInfo(getPackageName(), 0).versionName; } catch (Throwable e) { return ""; }
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    // ---------- download & install ----------
    AlertDialog progressDlg;
    TextView progressTxt;

    void download(final App a, final Src s) {
        if (Build.VERSION.SDK_INT >= 26 && !pm.canRequestPackageInstalls()) {
            toast(t("perm"));
            try { startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()))); } catch (Throwable ignored) {}
            return;
        }
        registerReceiverOnce();
        progressTxt = tv(t("downloading"), 15, 0xFFE8E8F2);
        progressTxt.setPadding(dp(24), dp(20), dp(24), dp(10));
        progressDlg = new AlertDialog.Builder(this).setTitle(a.label).setView(progressTxt).setCancelable(false).show();
        new Thread(() -> {
            try {
                File dir = new File(getCacheDir(), "apk");
                dir.mkdirs();
                for (File f : dir.listFiles()) f.delete();
                File out = new File(dir, a.pkg + ".apk");
                HttpURLConnection c = (HttpURLConnection) new URL(s.apkUrl).openConnection();
                c.setInstanceFollowRedirects(true);
                c.setConnectTimeout(20000);
                c.setReadTimeout(60000);
                c.setRequestProperty("User-Agent", "Mozilla/5.0 apkup");
                int code = c.getResponseCode();
                if (code >= 400) throw new Exception("HTTP " + code);
                long total = c.getContentLengthLong();
                InputStream in = c.getInputStream();
                OutputStream os = new FileOutputStream(out);
                byte[] buf = new byte[65536];
                long got = 0; int n; long lastUi = 0;
                while ((n = in.read(buf)) > 0) {
                    os.write(buf, 0, n);
                    got += n;
                    if (System.currentTimeMillis() - lastUi > 300) {
                        lastUi = System.currentTimeMillis();
                        final String p = total > 0 ? (got * 100 / total) + t("pct") + (got / 1048576) + t("of") + (total / 1048576) + t("mb") : (got / 1048576) + t("mb");
                        ui.post(() -> progressTxt.setText(t("downloading_sp") + p));
                    }
                }
                os.close(); in.close();
                ui.post(() -> progressTxt.setText(t("preparing")));
                install(a, out);
            } catch (final Throwable t) {
                ui.post(() -> { if (progressDlg != null) progressDlg.dismiss(); toast(t("dl_fail") + t.getMessage()); });
            }
        }).start();
    }

    static final String ACTION_INSTALL = "ir.morteza.apkup.INSTALL_STATUS";
    BroadcastReceiver receiver;

    void install(final App a, File apk) throws Exception {
        PackageInstaller pi = pm.getPackageInstaller();
        PackageInstaller.SessionParams p = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        p.setAppPackageName(a.pkg);
        if (Build.VERSION.SDK_INT >= 31) p.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        int id = pi.createSession(p);
        PackageInstaller.Session ses = pi.openSession(id);
        OutputStream os = ses.openWrite("base.apk", 0, apk.length());
        InputStream in = new FileInputStream(apk);
        byte[] buf = new byte[65536]; int n;
        while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        ses.fsync(os);
        in.close(); os.close();
        Intent i = new Intent(ACTION_INSTALL).setPackage(getPackageName()).putExtra("pkg", a.pkg).putExtra("label", a.label);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
        PendingIntent pend = PendingIntent.getBroadcast(this, id, i, flags);
        ses.commit(pend.getIntentSender());
        ses.close();
    }

    void registerReceiverOnce() {
        if (receiver != null) return;
        receiver = new BroadcastReceiver() {
            public void onReceive(Context c, Intent in) {
                int st = in.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
                String label = in.getStringExtra("label");
                if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    Intent confirm = in.getParcelableExtra(Intent.EXTRA_INTENT);
                    if (confirm != null) { confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(confirm); }
                    return;
                }
                if (progressDlg != null) progressDlg.dismiss();
                if (st == PackageInstaller.STATUS_SUCCESS) {
                    toast(label + t("updated"));
                    syncInstalled();
                } else {
                    String why;
                    switch (st) {
                        case PackageInstaller.STATUS_FAILURE_CONFLICT: why = t("e_conflict"); break;
                        case PackageInstaller.STATUS_FAILURE_INCOMPATIBLE: why = t("e_incompat"); break;
                        case PackageInstaller.STATUS_FAILURE_ABORTED: why = t("e_abort"); break;
                        case PackageInstaller.STATUS_FAILURE_STORAGE: why = t("e_storage"); break;
                        case PackageInstaller.STATUS_FAILURE_BLOCKED: why = t("e_blocked"); break;
                        default: why = in.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                    }
                    new AlertDialog.Builder(MainActivity.this).setTitle(t("e_title")).setMessage(why).setPositiveButton(t("ok"), null).show();
                }
            }
        };
        IntentFilter f = new IntentFilter(ACTION_INSTALL);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(receiver, f);
    }

    @Override
    protected void onDestroy() {
        if (receiver != null) try { unregisterReceiver(receiver); } catch (Throwable ignored) {}
        if (cur == this) cur = null;
        super.onDestroy();
    }
}
