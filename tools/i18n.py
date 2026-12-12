# persian literal -> (key, ar, en, es)
T = {
"گیت‌هاب": ("gh","غيت هاب","GitHub","GitHub"),
"گوگل‌پلی": ("play","جوجل بلاي","Google Play","Google Play"),
"کافه‌بازار": ("bazaar","كافه بازار","Cafe Bazaar","Cafe Bazaar"),
"مایکت": ("myket","مايكت","Myket","Myket"),
"App Updater": ("app","App Updater","App Updater","App Updater"),
"اسکن": ("scan","فحص","Scan","Escanear"),
"همه": ("all","الكل","All","Todas"),
"آپدیت دارند": ("f_upd","لها تحديث","Updates","Con actualización"),
"روی گیت‌هاب": ("f_gh","على غيت هاب","On GitHub","En GitHub"),
"نصب دستی": ("f_man","تثبيت يدوي","Sideloaded","Instalación manual"),
"جدید": ("f_new","جديد","New","Nuevas"),
"نامشخص": ("unknown","غير معروف","Unknown","Desconocido"),
"GetApps شیائومی": ("getapps","GetApps شاومي","Xiaomi GetApps","Xiaomi GetApps"),
"نصب دستی (APK)": ("manual_apk","تثبيت يدوي (APK)","Manual install (APK)","Instalación manual (APK)"),
"دستی": ("by_hand","يدوي","manual","manual"),
"فهرست داخلی": ("builtin","القائمة المدمجة","built-in list","lista interna"),
"فهرست F-Droid/Izzy": ("fdlist","قائمة F-Droid/Izzy","F-Droid/Izzy list","lista F-Droid/Izzy"),
"جستجو (احتمالی)": ("searched","بحث (محتمل)","search (probable)","búsqueda (probable)"),
"جستجو": ("search_prefix","بحث","search","búsqueda"),
"فایل APK در این ریلیز نیست": ("no_apk","لا يوجد ملف APK في هذا الإصدار","No APK file in this release","No hay APK en esta versión"),
"مخزن با جستجو پیدا شده؛ مطمئن نیست": ("unsure","تم العثور على المستودع بالبحث؛ غير مؤكد","Repo found by search; not certain","Repositorio encontrado por búsqueda; no es seguro"),
"گیت‌هاب: ": ("gh_colon","غيت هاب: ","GitHub: ","GitHub: "),
"محدودیت گیت‌هاب؛ کمی بعد دوباره اسکن کن یا توکن بذار": ("ratelimit","حد غيت هاب؛ أعد الفحص لاحقاً أو أضف رمزاً","GitHub limit reached; rescan later or add a token","Límite de GitHub; vuelve a escanear luego o añade un token"),
"ریلیز پیدا نشد": ("no_rel","لم يُعثر على إصدار","Release not found","No se encontró versión"),
"ریلیز ندارد": ("no_rel2","لا توجد إصدارات","No releases","Sin versiones"),
"پلی: صفحه خوانده نشد": ("play_err1","بلاي: تعذّرت قراءة الصفحة","Play: page not readable","Play: no se pudo leer la página"),
"پلی: داده ناقص": ("play_err2","بلاي: بيانات ناقصة","Play: incomplete data","Play: datos incompletos"),
"متغیر با دستگاه": ("varies","يختلف حسب الجهاز","Varies with device","Varía según el dispositivo"),
"پلی نسخه رو نشون نمی‌ده؛ تاریخ به‌روزرسانی جدیدتر از نصب شماست": ("play_date","بلاي لا يعرض الإصدار؛ تاريخ التحديث أحدث من تثبيتك","Play hides the version; its update date is newer than your install","Play no muestra la versión; su fecha de actualización es posterior a tu instalación"),
"پلی: ": ("play_colon","بلاي: ","Play: ","Play: "),
" اپ · ": ("s_apps"," تطبيق · "," apps · "," apps · "),
" آپدیت · ": ("s_upd"," تحديث · "," updates · "," actualizaciones · "),
" روی گیت‌هاب": ("s_gh"," على غيت هاب"," on GitHub"," en GitHub"),
" جدید": ("s_new"," جديد"," new"," nuevas"),
" · در حال بررسی ": ("s_checking"," · جارٍ الفحص "," · checking "," · comprobando "),
"آپدیت": ("update","تحديث","Update","Actualizar"),
"برو ": ("go","اذهب إلى ","Go to ","Ir a "),
"اطلاعات این منبع گرفته نشد (شاید فیلتر یا قطعی اینترنت). دوباره اسکن کن.": ("ph_note","تعذّر جلب معلومات هذا المصدر (ربما حجب أو انقطاع). أعد الفحص.","Couldn't read this source (maybe blocked or offline). Scan again.","No se pudo leer esta fuente (bloqueo o sin conexión). Escanea de nuevo."),
"نسخهٔ روی گوشی: ": ("on_phone","الإصدار على الهاتف: ","Installed version: ","Versión instalada: "),
"نسخهٔ ": ("ver_of","إصدار ","Version on ","Versión en "),
"✅ آپدیت جدید هست": ("has_upd","✅ يوجد تحديث جديد","✅ Update available","✅ Hay una actualización"),
"به‌روز است": ("uptodate","محدّث","Up to date","Actualizada"),
"مقایسه ممکن نشد": ("nocmp","تعذّرت المقارنة","Couldn't compare","No se pudo comparar"),
"مخزن: ": ("repo_colon","المستودع: ","Repo: ","Repositorio: "),
"\\nاین اپ از جای دیگه نصب شده؛ اگه امضای APK فرق کنه اندروید آپدیت رو قبول نمی‌کنه.": ("sig_warn","\\nهذا التطبيق مثبّت من مصدر آخر؛ إذا اختلف توقيع APK سيرفض أندرويد التحديث.","\\nThis app was installed from elsewhere; if the APK signature differs, Android will refuse the update.","\\nEsta app se instaló desde otro sitio; si la firma del APK difiere, Android rechazará la actualización."),
"دانلود و آپدیت": ("dl_upd","تنزيل وتحديث","Download & update","Descargar y actualizar"),
"دانلود و نصب": ("dl_inst","تنزيل وتثبيت","Download & install","Descargar e instalar"),
"باز کردن ": ("open_x","فتح ","Open ","Abrir "),
"صفحهٔ وب": ("webpage","صفحة الويب","Web page","Página web"),
"بستن": ("close","إغلاق","Close","Cerrar"),
"مرورگری پیدا نشد": ("nobrowser","لا يوجد متصفح","No browser found","No se encontró navegador"),
"\\nنسخه: ": ("d_ver","\\nالإصدار: ","\\nVersion: ","\\nVersión: "),
")\\nنصب از: ": ("d_from",")\\nمصدر التثبيت: ",")\\nInstalled from: ",")\\nInstalada desde: "),
"در حال بررسی…": ("checking","جارٍ الفحص…","Checking…","Comprobando…"),
"در هیچ منبعی پیدا نشد.": ("nowhere","لم يُعثر عليه في أي مصدر.","Not found in any source.","No se encontró en ninguna fuente."),
" (جدیدتر)": ("newer"," (أحدث)"," (newer)"," (más nueva)"),
"\\nخطاها: ": ("errors","\\nالأخطاء: ","\\nErrors: ","\\nErrores: "),
"، ": ("comma","، ",", ",", "),
"\\nروی آیکون هر منبع بزن تا آپدیت کنی. برای تعیین مخزن گیت‌هاب، روی اپ نگه دار.": ("d_hint","\\nاضغط على أيقونة أي مصدر للتحديث. اضغط مطولاً على التطبيق لتحديد مستودع غيت هاب.","\\nTap a source icon to update. Long-press an app to set its GitHub repo.","\\nToca el icono de una fuente para actualizar. Mantén pulsada una app para fijar su repositorio de GitHub."),
"مخزن گیت‌هاب": ("gh_repo","مستودع غيت هاب","GitHub repo","Repositorio de GitHub"),
"owner/repo یا لینک گیت‌هاب": ("repo_hint","owner/repo أو رابط غيت هاب","owner/repo or GitHub link","owner/repo o enlace de GitHub"),
"مخزن گیت‌هاب ": ("gh_repo_sp","مستودع غيت هاب ","GitHub repo · ","Repositorio de GitHub · "),
"ذخیره": ("save","حفظ","Save","Guardar"),
"به شکل owner/repo بنویس": ("repo_fmt","اكتبه بصيغة owner/repo","Write it as owner/repo","Escríbelo como owner/repo"),
"روی گیت‌هاب نیست": ("not_gh","ليس على غيت هاب","Not on GitHub","No está en GitHub"),
"خودکار": ("auto","تلقائي","Automatic","Automático"),
"حالت کم‌مصرف: فروشگاه‌ها فقط برای اپ‌هایی که از همون‌جا نصب شدن چک بشن": ("allsrc","البحث في جميع المصادر لكل التطبيقات","Search all sources for every app","Buscar en todas las fuentes para cada app"),
"اپ‌های سیستمی هم نشون بده": ("showsys","إظهار تطبيقات النظام أيضاً","Show system apps too","Mostrar también apps del sistema"),
"\\nتوکن گیت‌هاب (اختیاری، برای وقتی گیت‌هاب محدودیت می‌ده):": ("token","\\nرمز غيت هاب (اختياري، عند بلوغ الحد):","\\nGitHub token (optional, for rate limits):","\\nToken de GitHub (opcional, por límites):"),
"تنظیمات": ("settings","الإعدادات","Settings","Ajustes"),
"ذخیره و اسکن": ("save_scan","حفظ وفحص","Save & scan","Guardar y escanear"),
"پاک کردن حافظهٔ جستجو": ("clear","مسح ذاكرة البحث","Clear search cache","Borrar caché de búsqueda"),
"اول اجازهٔ «نصب برنامه‌های ناشناس» رو به App Updater بده، بعد دوباره بزن": ("perm","امنح أولاً إذن «تثبيت التطبيقات غير المعروفة» ثم أعد المحاولة","First allow \"Install unknown apps\" for this app, then tap again","Primero permite \"Instalar apps desconocidas\" y vuelve a tocar"),
"در حال دانلود…": ("downloading","جارٍ التنزيل…","Downloading…","Descargando…"),
"٪ · ": ("pct","٪ · ","% · ","% · "),
" از ": ("of"," من "," of "," de "),
" مگ": ("mb"," م.ب"," MB"," MB"),
"در حال دانلود… ": ("downloading_sp","جارٍ التنزيل… ","Downloading… ","Descargando… "),
"در حال آماده‌سازی نصب…": ("preparing","جارٍ تجهيز التثبيت…","Preparing install…","Preparando instalación…"),
"دانلود نشد: ": ("dl_fail","فشل التنزيل: ","Download failed: ","Falló la descarga: "),
" آپدیت شد ✅": ("updated"," تم تحديثه ✅"," updated ✅"," actualizada ✅"),
"امضای این APK با نسخهٔ نصب‌شده فرق داره. باید اول اپ قبلی رو حذف کنی (داده‌هاش پاک می‌شه)، یا از همون منبع قبلی آپدیت کنی.": ("e_conflict","توقيع هذا الـAPK يختلف عن المثبّت. احذف التطبيق القديم أولاً (ستُحذف بياناته) أو حدّث من المصدر الأصلي.","This APK's signature differs from the installed one. Uninstall the old app first (its data is erased) or update from the original source.","La firma de este APK difiere de la instalada. Desinstala la app antigua primero (se borran sus datos) o actualiza desde la fuente original."),
"این APK با گوشیت سازگار نیست (معماری یا نسخهٔ اندروید).": ("e_incompat","هذا الـAPK غير متوافق مع هاتفك.","This APK isn't compatible with your phone.","Este APK no es compatible con tu teléfono."),
"نصب لغو شد.": ("e_abort","أُلغي التثبيت.","Install cancelled.","Instalación cancelada."),
"فضای کافی نیست.": ("e_storage","لا توجد مساحة كافية.","Not enough storage.","No hay espacio suficiente."),
"سیستم جلوی نصب رو گرفت (در شیائومی گاهی باید «MIUI optimization» یا هشدار امنیتی رو تأیید کنی).": ("e_blocked","منع النظام التثبيت (في شاومي قد تحتاج لتأكيد تحذير الأمان).","The system blocked the install (on Xiaomi you may need to confirm the security warning).","El sistema bloqueó la instalación (en Xiaomi quizá debas confirmar la advertencia de seguridad)."),
"نصب نشد": ("e_title","فشل التثبيت","Install failed","No se instaló"),
"باشه": ("ok","حسناً","OK","Aceptar"),
}

EXTRA = {
"guide": ("راهنما","الدليل","Guide","Guía"),
"about": ("درباره ما","من نحن","About us","Acerca de"),
"language": ("زبان","اللغة","Language","Idioma"),
"about_text": ("App Updater: پیدا کردن آپدیت اپ‌های گوشی از گوگل‌پلی، کافه‌بازار، مایکت، گیت‌هاب، F-Droid و IzzyOnDroid.",
               "App Updater: يجد تحديثات تطبيقات هاتفك من جوجل بلاي وكافه بازار ومايكت وغيت هاب وF-Droid وIzzyOnDroid.",
               "Update Finder: finds updates for your phone's apps on Google Play, Cafe Bazaar, Myket, GitHub, F-Droid and IzzyOnDroid.",
               "Buscador de actualizaciones: encuentra actualizaciones de tus apps en Google Play, Cafe Bazaar, Myket, GitHub, F-Droid e IzzyOnDroid."),
"guide_text": (
"""• با زدن «اسکن» همهٔ اپ‌های نصب‌شده بررسی می‌شن. هر وقت اپ تازه نصب کنی، اسکن دوباره اون رو با برچسب «جدید» نشون می‌ده.

• ترتیب بررسی: اول گوگل‌پلی، بعد کافه‌بازار و مایکت. اگه اپ توی یکی از این‌ها بود، گیت‌هاب بررسی نمی‌شه. اگه نبود، گیت‌هاب و بعد F-Droid و IzzyOnDroid بررسی می‌شن.

• جلوی هر اپ آیکون منبع‌هایی که اپ توشون هست میاد: رنگی یعنی آپدیت جدید داره، خاکستری یعنی نداره.

• روی آیکون هر منبع بزن: برای گیت‌هاب، F-Droid و Izzy فایل دانلود و نصب می‌شه؛ برای پلی، بازار و مایکت همون فروشگاه باز می‌شه.

• اگه نصب خطای «امضا» داد، یعنی اپ از منبع دیگه‌ای نصب شده و باید از همون منبع آپدیت کنی.

• اگه مخزن گیت‌هاب اشتباه پیدا شد، روی اپ نگه دار و مخزن درست رو بنویس (owner/repo).

• فیلترهای بالای فهرست: همه، آپدیت دارند، روی گیت‌هاب، نصب دستی، جدید.

• توی تنظیمات می‌تونی جستجو در همهٔ منابع رو خاموش کنی (کم‌مصرف‌تر) یا توکن گیت‌هاب بذاری.""",
"""• اضغط «فحص» لفحص كل التطبيقات المثبّتة. عند تثبيت تطبيق جديد، يظهر بعد الفحص بعلامة «جديد».

• ترتيب الفحص: جوجل بلاي أولاً، ثم كافه بازار ومايكت. إذا وُجد التطبيق في أحدها لا يُفحص غيت هاب. وإلا يُفحص غيت هاب ثم F-Droid وIzzyOnDroid.

• بجانب كل تطبيق تظهر أيقونات المصادر التي يوجد فيها: الملوّنة تعني وجود تحديث، والرمادية تعني لا يوجد.

• اضغط على أيقونة المصدر: من غيت هاب وF-Droid وIzzy يُنزَّل الملف ويُثبَّت؛ ومن بلاي وبازار ومايكت يُفتح المتجر.

• إذا ظهر خطأ «التوقيع» فالتطبيق مثبّت من مصدر آخر ويجب تحديثه من المصدر نفسه.

• إذا كان مستودع غيت هاب خاطئاً، اضغط مطولاً على التطبيق واكتب المستودع الصحيح (owner/repo).

• المرشّحات أعلى القائمة: الكل، لها تحديث، على غيت هاب، تثبيت يدوي، جديد.

• من الإعدادات يمكنك إيقاف البحث في جميع المصادر (استهلاك أقل) أو إضافة رمز غيت هاب.""",
"""• Tap "Scan" to check every installed app. When you install something new, the next scan marks it "New".

• Check order: Google Play first, then Cafe Bazaar and Myket. If the app is in one of them, GitHub is skipped. If not, GitHub is checked, then F-Droid and IzzyOnDroid.

• Next to each app you see the icons of the sources it's in: colored means an update is available, grey means none.

• Tap a source icon: GitHub, F-Droid and Izzy download and install the APK; Play, Bazaar and Myket open that store.

• A "signature" error means the app came from a different source; update it from that source.

• If the GitHub repo is wrong, long-press the app and type the right one (owner/repo).

• Filters above the list: All, Updates, On GitHub, Sideloaded, New.

• In Settings you can turn off searching all sources (uses less data) or add a GitHub token.""",
"""• Pulsa «Escanear» para revisar todas las apps instaladas. Cuando instales una app nueva, el siguiente escaneo la marca como «Nueva».

• Orden de búsqueda: primero Google Play, luego Cafe Bazaar y Myket. Si la app está en alguna, no se revisa GitHub. Si no, se revisa GitHub y después F-Droid e IzzyOnDroid.

• Junto a cada app verás los iconos de las fuentes donde está: en color significa que hay actualización, en gris que no.

• Toca un icono de fuente: GitHub, F-Droid e Izzy descargan e instalan el APK; Play, Bazaar y Myket abren esa tienda.

• Un error de «firma» significa que la app vino de otra fuente; actualízala desde esa fuente.

• Si el repositorio de GitHub es incorrecto, mantén pulsada la app y escribe el correcto (owner/repo).

• Filtros sobre la lista: Todas, Con actualización, En GitHub, Instalación manual, Nuevas.

• En Ajustes puedes desactivar la búsqueda en todas las fuentes (menos datos) o añadir un token de GitHub."""),
}

def jstr(s):
    return '"' + s.replace('\\','\\\\').replace('"','\\"').replace('\n','\\n') + '"'

import re
p='/workspace/work/apkup/src/ir/morteza/apkup/MainActivity.java'
src=open(p).read()
rows=[]
for fa,(k,ar,en,es) in T.items():
    # literal in Java source is exactly "fa" with \\n escapes already in our dict keys
    lit='"'+fa+'"'
    if lit not in src: print('MISSING',k)
    src=src.replace(lit,'t("%s")'%k)
    rows.append((k,[fa,ar,en,es]))
for k,v in EXTRA.items(): rows.append((k,list(v)))
def jl(s):  # values from T already contain java escapes (\\n) when needed
    return '"'+s.replace('"','\\"')+'"'
lines=[]
for k,v in rows:
    if k in EXTRA: vals=[jstr(x) for x in v]
    else: vals=[jl(x) for x in v]
    lines.append('        S.put("%s", new String[]{%s});'%(k,', '.join(vals)))
table='''    // ---------- i18n: fa, ar, en, es ----------
    static final String[] LANGS = {"fa", "ar", "en", "es"};
    static final String[] LANG_NAMES = {"فارسی", "العربية", "English", "Español"};
    static int lang = 0;
    static final Map<String, String[]> S = new HashMap<>();
    static {
'''+'\n'.join(lines)+'''
    }
    static String t(String k) { String[] v = S.get(k); return v == null ? k : v[lang]; }

'''
src=src.replace('    // ---------- colors ----------',table+'    // ---------- colors ----------',1)
open(p,'w').write(src)
