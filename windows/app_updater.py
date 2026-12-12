# -*- coding: utf-8 -*-
"""App Updater for Windows - Persian (RTL) desktop UI built with PySide6."""
import os
import subprocess
import sys
import threading
from concurrent.futures import ThreadPoolExecutor

import core

if len(sys.argv) >= 3 and sys.argv[1] == "--selftest":
    core.selftest(sys.argv[2])
    sys.exit(0)

from PySide6.QtCore import Qt, QThread, Signal, QUrl, QSize, QFileInfo, QObject
from PySide6.QtGui import QAction, QColor, QDesktopServices, QFont, QIcon, QPainter, QPixmap, QBrush, QPen
from PySide6.QtWidgets import (
    QAbstractItemView, QApplication, QCheckBox, QDialog, QDialogButtonBox, QFileIconProvider,
    QFormLayout, QGroupBox, QHBoxLayout, QHeaderView, QInputDialog, QLabel, QLineEdit, QListWidget,
    QListWidgetItem, QMainWindow, QMenu, QMessageBox, QProgressBar, QProgressDialog, QPushButton,
    QSizePolicy, QSpinBox, QTableWidget, QTableWidgetItem, QTextBrowser, QToolBar, QToolButton, QVBoxLayout, QWidget,
)

FA_DIGITS = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")


def fa(n):
    return str(n).translate(FA_DIGITS)


SOURCE_COLORS = {"soft98": "#e53935", "yasdl": "#1e88e5", "mihan": "#2e7d32", "github": "#24292f"}
SOURCE_LETTERS = {"soft98": "S", "yasdl": "Y", "mihan": "M", "github": "GH"}
STATE_TEXT = {
    "update": "نسخهٔ جدید دارد",
    "ok": "پیدا شد؛ به‌روز است",
    "none": "پیدا نشد",
    "blocked": "سایت بررسی امنیتی خواست (با IP ایران معمولاً مشکلی نیست)",
    "error": "خطا در اتصال",
    None: "بررسی نشد",
}


def badge(src, state, size=26):
    pm = QPixmap(size, size)
    pm.fill(Qt.transparent)
    p = QPainter(pm)
    p.setRenderHint(QPainter.Antialiasing)
    if state == "update":
        bg, fg = QColor(SOURCE_COLORS[src]), QColor("white")
    elif state == "ok":
        bg, fg = QColor("#bdbdbd"), QColor("white")
    else:
        bg, fg = QColor("#eeeeee"), QColor("#b0b0b0")
    p.setBrush(QBrush(bg))
    p.setPen(QPen(Qt.NoPen))
    p.drawEllipse(1, 1, size - 2, size - 2)
    f = QFont("Segoe UI", 8 if len(SOURCE_LETTERS[src]) > 1 else 10)
    f.setBold(True)
    p.setFont(f)
    p.setPen(fg)
    p.drawText(pm.rect(), Qt.AlignCenter, SOURCE_LETTERS[src])
    p.end()
    return QIcon(pm)


def app_icon():
    pm = QPixmap(64, 64)
    pm.fill(Qt.transparent)
    p = QPainter(pm)
    p.setRenderHint(QPainter.Antialiasing)
    p.setBrush(QColor("#1e88e5"))
    p.setPen(Qt.NoPen)
    p.drawRoundedRect(2, 2, 60, 60, 14, 14)
    p.setPen(QPen(QColor("white"), 6, Qt.SolidLine, Qt.RoundCap, Qt.RoundJoin))
    p.drawLine(32, 16, 32, 44)
    p.drawLine(20, 30, 32, 16)
    p.drawLine(44, 30, 32, 16)
    p.drawLine(18, 50, 46, 50)
    p.end()
    return QIcon(pm)


def open_url(url):
    QDesktopServices.openUrl(QUrl(url))


def reveal(path):
    if sys.platform == "win32":
        subprocess.Popen(["explorer", "/select,", os.path.normpath(path)])
    else:
        open_url(QUrl.fromLocalFile(os.path.dirname(path)).toString())

# ---------------------------------------------------------------- worker


class ScanWorker(QThread):
    apps_loaded = Signal(list)
    app_checked = Signal(int, dict)
    finished_all = Signal(dict)

    def __init__(self, settings, apps=None):
        super().__init__()
        self.settings = settings
        self.apps = apps
        self.stop = False

    def run(self):
        apps = self.apps if self.apps is not None else core.read_installed(self.settings.get("show_system"))
        self.apps_loaded.emit(apps)
        checker = core.Checker(self.settings)

        def one(i):
            if self.stop:
                return
            try:
                res = checker.check(apps[i])
            except Exception as e:  # never let one program stop the scan
                res = {"_error": str(e)}
            if not self.stop:
                self.app_checked.emit(i, res)
        with ThreadPoolExecutor(max_workers=max(1, int(self.settings.get("threads", 6)))) as ex:
            list(ex.map(one, range(len(apps))))
        self.finished_all.emit(dict(checker.blocked))


class DownloadWorker(QThread):
    progress = Signal(int, int)
    done = Signal(str, str)  # path, error

    def __init__(self, url, name):
        super().__init__()
        self.url, self.name = url, name
        self.cancel = False

    def run(self):
        try:
            path = core.download(self.url, core.downloads_dir(), self.name,
                                 progress=lambda d, t: self.progress.emit(d, t),
                                 cancelled=lambda: self.cancel)
            self.done.emit(path or "", "" if path else "cancelled")
        except Exception as e:
            self.done.emit("", str(e))

# ---------------------------------------------------------------- dialogs


class SettingsDialog(QDialog):
    def __init__(self, settings, parent=None):
        super().__init__(parent)
        self.setWindowTitle("تنظیمات")
        self.s = settings
        lay = QVBoxLayout(self)

        box = QGroupBox("منابع (به همین ترتیب بررسی می‌شوند)")
        bl = QVBoxLayout(box)
        self.src = {}
        for i, src in enumerate(core.SOURCE_ORDER, 1):
            cb = QCheckBox("%s. %s" % (fa(i), core.SOURCE_NAMES[src]))
            cb.setChecked(settings["enabled"].get(src, True))
            self.src[src] = cb
            bl.addWidget(cb)
        lay.addWidget(box)

        form = QFormLayout()
        self.search_all = QCheckBox("جستجو در همهٔ منابع (به‌جای توقف در اولین منبعی که آپدیت دارد؛ کندتر)")
        self.search_all.setChecked(settings.get("search_all", False))
        form.addRow(self.search_all)
        self.show_system = QCheckBox("نمایش اجزای سیستمی و به‌روزرسانی‌های ویندوز")
        self.show_system.setChecked(settings.get("show_system", False))
        form.addRow(self.show_system)
        self.threads = QSpinBox()
        self.threads.setRange(1, 16)
        self.threads.setValue(int(settings.get("threads", 6)))
        form.addRow("تعداد بررسی هم‌زمان:", self.threads)
        self.token = QLineEdit(settings.get("github_token", ""))
        self.token.setEchoMode(QLineEdit.Password)
        self.token.setPlaceholderText("اختیاری – ghp_… یا github_pat_…")
        self.token.setLayoutDirection(Qt.LeftToRight)
        form.addRow("توکن گیت‌هاب:", self.token)
        self.gh_search = QCheckBox("پیدا کردن خودکار مخزن گیت‌هاب برنامه‌ها (نیاز به توکن)")
        self.gh_search.setChecked(settings.get("github_search", True))
        form.addRow(self.gh_search)
        lay.addLayout(form)
        note = QLabel("توکن فقط روی همین کامپیوتر ذخیره می‌شود و محدودیت درخواست گیت‌هاب را بالا می‌برد.")
        note.setWordWrap(True)
        note.setStyleSheet("color:#666")
        lay.addWidget(note)

        bb = QDialogButtonBox(QDialogButtonBox.Save | QDialogButtonBox.Cancel)
        bb.button(QDialogButtonBox.Save).setText("ذخیره")
        bb.button(QDialogButtonBox.Cancel).setText("انصراف")
        bb.accepted.connect(self.accept)
        bb.rejected.connect(self.reject)
        lay.addWidget(bb)
        self.resize(520, 0)

    def values(self):
        s = dict(self.s)
        s["enabled"] = {k: cb.isChecked() for k, cb in self.src.items()}
        s["search_all"] = self.search_all.isChecked()
        s["show_system"] = self.show_system.isChecked()
        s["threads"] = self.threads.value()
        s["github_token"] = self.token.text().strip()
        s["github_search"] = self.gh_search.isChecked()
        return s


HELP_HTML = """
<div dir="rtl" style="font-family:'Segoe UI',Tahoma; font-size:10.5pt; line-height:170%">
<h3>راهنمای App Updater ویندوز</h3>
<p>برنامه بعد از باز شدن، فهرست برنامه‌های نصب‌شده را از رجیستری ویندوز (HKLM و HKCU، نسخه‌های ۶۴ و ۳۲ بیتی) می‌خواند و برای هر کدام دنبال نسخهٔ جدیدتر می‌گردد.</p>
<p><b>ترتیب منابع:</b> اول <b>سافت۹۸</b>، بعد <b>یاس دانلود</b>، بعد <b>میهن دانلود</b> و در آخر <b>گیت‌هاب</b>. به محض اینکه در یک منبع نسخهٔ جدیدتر پیدا شود، منابع بعدی بررسی نمی‌شوند (مگر «جستجو در همهٔ منابع» را در تنظیمات روشن کنی).</p>
<p><b>آیکون‌ها:</b> جلوی هر برنامه چهار آیکون منبع هست. <span style="color:#e53935">رنگی</span> یعنی آن منبع نسخهٔ جدید دارد؛ خاکستری یعنی برنامه آنجا هست ولی جدیدتر نیست؛ کم‌رنگ یعنی پیدا نشد یا بررسی نشد. نشانگر موس را روی آیکون نگه دار تا جزئیات را ببینی.</p>
<p><b>آپدیت:</b> برای سافت۹۸، یاس دانلود و میهن دانلود، صفحهٔ دانلود همان سایت در مرورگر باز می‌شود. برای گیت‌هاب می‌توانی فایل ویندوزی ریلیز (exe، msi یا zip؛ ترجیحاً ۶۴ بیتی) را داخل خود برنامه دانلود کنی؛ فایل با نوار پیشرفت در پوشهٔ Downloads ذخیره و پوشه باز می‌شود. نصب خودکار انجام نمی‌شود. اگر چند فایل مناسب باشد، خودت انتخاب می‌کنی. گزینهٔ «باز کردن صفحهٔ ریلیز» هم هست.</p>
<p><b>مخزن گیت‌هاب:</b> روی برنامه کلیک راست کن و «تعیین مخزن گیت‌هاب» را بزن و <code>owner/repo</code> را بنویس. برای پیدا کردن خودکار مخزن‌ها، توکن گیت‌هاب را در تنظیمات وارد کن.</p>
<p><b>اسکن دوباره:</b> دکمهٔ «اسکن دوباره» فهرست برنامه‌ها و نسخه‌ها را از نو می‌خواند.</p>
<p><b>نکته:</b> سافت۹۸ و یاس دانلود برای IP خارج از ایران صفحهٔ «بررسی امنیتی» نشان می‌دهند. اگر از VPN استفاده می‌کنی و این پیام را دیدی، برای بررسی این دو منبع VPN را خاموش کن.</p>
</div>
"""


def about_html():
    return """
<div dir="rtl" style="font-family:'Segoe UI',Tahoma; font-size:10.5pt; line-height:170%%">
<h3>App Updater برای ویندوز – نسخهٔ %s</h3>
<p>بررسی آپدیت برنامه‌های نصب‌شدهٔ ویندوز از سافت۹۸، یاس دانلود، میهن دانلود و گیت‌هاب. رایگان، بدون تبلیغ و بدون ردیابی.</p>
<p>سازنده:<br>
گیت‌هاب: <a href="%s">@amirkhorasani08</a><br>
ایکس (توییتر): <a href="%s">@amirkhorasani63</a></p>
<p>کد منبع و نسخهٔ اندروید: <a href="%s">%s</a></p>
</div>""" % (core.APP_VERSION, core.AUTHOR_GITHUB, core.AUTHOR_X, core.REPO_URL, core.REPO_URL.replace("https://", ""))


def text_dialog(parent, title, body, w=560, h=520):
    d = QDialog(parent)
    d.setWindowTitle(title)
    lay = QVBoxLayout(d)
    tb = QTextBrowser()
    tb.setOpenExternalLinks(True)
    tb.setHtml(body)
    lay.addWidget(tb)
    bb = QDialogButtonBox(QDialogButtonBox.Close)
    bb.button(QDialogButtonBox.Close).setText("بستن")
    bb.rejected.connect(d.reject)
    lay.addWidget(bb)
    d.resize(w, h)
    d.exec()


class AssetDialog(QDialog):
    def __init__(self, assets, parent=None):
        super().__init__(parent)
        self.setWindowTitle("انتخاب فایل برای دانلود")
        lay = QVBoxLayout(self)
        lay.addWidget(QLabel("چند فایل ویندوزی در این ریلیز هست. کدام را دانلود کنم؟ (اولی پیشنهاد ما است)"))
        self.lst = QListWidget()
        self.lst.setLayoutDirection(Qt.LeftToRight)
        for a in assets:
            size = " (%s MB)" % round(a["size"] / 1048576, 1) if a.get("size") else ""
            it = QListWidgetItem(a["name"] + size)
            it.setData(Qt.UserRole, a)
            self.lst.addItem(it)
        self.lst.setCurrentRow(0)
        self.lst.itemDoubleClicked.connect(lambda *_: self.accept())
        lay.addWidget(self.lst)
        bb = QDialogButtonBox(QDialogButtonBox.Ok | QDialogButtonBox.Cancel)
        bb.button(QDialogButtonBox.Ok).setText("دانلود")
        bb.button(QDialogButtonBox.Cancel).setText("انصراف")
        bb.accepted.connect(self.accept)
        bb.rejected.connect(self.reject)
        lay.addWidget(bb)
        self.resize(520, 320)

    def chosen(self):
        it = self.lst.currentItem()
        return it.data(Qt.UserRole) if it else None

# ---------------------------------------------------------------- main window


COL_NAME, COL_INSTALLED, COL_NEW, COL_SOURCES, COL_ACTION = range(5)


class Main(QMainWindow):
    def __init__(self):
        super().__init__()
        self.settings = core.load_settings()
        self.apps = []
        self.results = {}
        self.worker = None
        self.dl = None
        self.icon_provider = QFileIconProvider()
        self.setWindowTitle("App Updater – بررسی آپدیت برنامه‌های ویندوز")
        self.setWindowIcon(app_icon())
        self.resize(1080, 680)

        tb = QToolBar()
        tb.setMovable(False)
        tb.setToolButtonStyle(Qt.ToolButtonTextOnly)
        self.addToolBar(tb)
        self.act_scan = QAction("⟳  اسکن دوباره", self)
        self.act_scan.triggered.connect(self.rescan)
        tb.addAction(self.act_scan)
        self.only_updates = QCheckBox("فقط برنامه‌های دارای آپدیت")
        self.only_updates.toggled.connect(self.apply_filter)
        tb.addWidget(self.only_updates)
        self.search = QLineEdit()
        self.search.setPlaceholderText("جستجو در برنامه‌ها…")
        self.search.setClearButtonEnabled(True)
        self.search.setMaximumWidth(260)
        self.search.textChanged.connect(self.apply_filter)
        tb.addWidget(self.search)
        spacer = QWidget()
        spacer.setSizePolicy(QSizePolicy.Expanding, QSizePolicy.Preferred)
        tb.addWidget(spacer)
        for text, fn in (("تنظیمات", self.open_settings), ("راهنما", lambda: text_dialog(self, "راهنما", HELP_HTML)),
                         ("درباره", lambda: text_dialog(self, "درباره", about_html(), 480, 330))):
            a = QAction(text, self)
            a.triggered.connect(fn)
            tb.addAction(a)

        self.table = QTableWidget(0, 5)
        self.table.setHorizontalHeaderLabels(["برنامه", "نسخهٔ نصب‌شده", "نسخهٔ جدید", "منابع", ""])
        self.table.verticalHeader().setVisible(False)
        self.table.setSelectionBehavior(QAbstractItemView.SelectRows)
        self.table.setEditTriggers(QAbstractItemView.NoEditTriggers)
        self.table.setAlternatingRowColors(True)
        self.table.setIconSize(QSize(20, 20))
        self.table.setContextMenuPolicy(Qt.CustomContextMenu)
        self.table.customContextMenuRequested.connect(self.context_menu)
        self.table.setSortingEnabled(False)
        h = self.table.horizontalHeader()
        h.setSectionResizeMode(COL_NAME, QHeaderView.Stretch)
        for c in (COL_INSTALLED, COL_NEW):
            h.setSectionResizeMode(c, QHeaderView.ResizeToContents)
        h.setSectionResizeMode(COL_SOURCES, QHeaderView.Fixed)
        self.table.setColumnWidth(COL_SOURCES, 150)
        h.setSectionResizeMode(COL_ACTION, QHeaderView.Fixed)
        self.table.setColumnWidth(COL_ACTION, 110)
        self.table.verticalHeader().setDefaultSectionSize(36)
        self.setCentralWidget(self.table)

        self.status = QLabel()
        self.progress = QProgressBar()
        self.progress.setMaximumWidth(260)
        self.progress.setTextVisible(False)
        self.statusBar().addWidget(self.status, 1)
        self.statusBar().addPermanentWidget(self.progress)
        self.checked = 0

    # ---- scanning
    def rescan(self, apps=None):
        if self.worker and self.worker.isRunning():
            self.worker.stop = True
            self.worker.wait(100)
        self.results = {}
        self.checked = 0
        self.status.setText("در حال خواندن برنامه‌های نصب‌شده از رجیستری…")
        self.progress.setRange(0, 0)
        self.act_scan.setEnabled(False)
        self.worker = ScanWorker(dict(self.settings), apps if isinstance(apps, list) else None)
        self.worker.apps_loaded.connect(self.on_apps)
        self.worker.app_checked.connect(self.on_checked)
        self.worker.finished_all.connect(self.on_finished)
        self.worker.start()

    def on_apps(self, apps):
        self.apps = apps
        self.table.setRowCount(len(apps))
        for i, a in enumerate(apps):
            it = QTableWidgetItem("\u200e" + a["name"])
            it.setToolTip("%s\n%s\n%s" % (a["name"], a.get("publisher", ""), a.get("hive", "")))
            ic = a.get("icon", "")
            if ic:
                path = ic.split(",")[0].strip().strip('"')
                if os.path.isfile(path):
                    it.setIcon(self.icon_provider.icon(QFileInfo(path)))
            self.table.setItem(i, COL_NAME, it)
            v = QTableWidgetItem(a.get("version") or "—")
            v.setTextAlignment(Qt.AlignCenter)
            self.table.setItem(i, COL_INSTALLED, v)
            n = QTableWidgetItem("…" if a.get("version") else "")
            n.setTextAlignment(Qt.AlignCenter)
            self.table.setItem(i, COL_NEW, n)
            self.table.setCellWidget(i, COL_SOURCES, self.sources_widget(i, {}))
            self.table.setCellWidget(i, COL_ACTION, None)
        self.progress.setRange(0, max(1, len(apps)))
        self.progress.setValue(0)
        self.update_status()
        self.apply_filter()

    def sources_widget(self, row, res):
        w = QWidget()
        lay = QHBoxLayout(w)
        lay.setContentsMargins(4, 0, 4, 0)
        lay.setSpacing(4)
        for src in core.SOURCE_ORDER:
            r = res.get(src) or {}
            st = r.get("state")
            b = QToolButton()
            b.setAutoRaise(True)
            b.setIcon(badge(src, st))
            b.setIconSize(QSize(24, 24))
            tip = "%s: %s" % (core.SOURCE_NAMES[src], STATE_TEXT.get(st, STATE_TEXT[None]))
            if r.get("version"):
                tip += "\nنسخه: " + r["version"]
            b.setToolTip(tip)
            if r.get("url"):
                b.setCursor(Qt.PointingHandCursor)
                b.clicked.connect(lambda _=False, s=src, rr=row: self.do_update(rr, s))
            lay.addWidget(b)
        lay.addStretch(1)
        return w

    def on_checked(self, i, res):
        if i >= len(self.apps):
            return
        self.results[i] = res
        self.checked += 1
        self.progress.setValue(self.checked)
        src, best = core.best_update(res)
        n = self.table.item(i, COL_NEW)
        if best:
            n.setText(best["version"])
            n.setForeground(QColor(SOURCE_COLORS[src]))
            f = n.font()
            f.setBold(True)
            n.setFont(f)
            btn = QPushButton("آپدیت")
            btn.setCursor(Qt.PointingHandCursor)
            btn.setStyleSheet("QPushButton{background:%s;color:white;border:0;border-radius:6px;padding:5px 12px;font-weight:bold}"
                              % SOURCE_COLORS[src])
            btn.setToolTip("از " + core.SOURCE_NAMES[src])
            btn.clicked.connect(lambda _=False, r=i: self.do_update(r, None))
            box = QWidget()
            bl = QHBoxLayout(box)
            bl.setContentsMargins(6, 3, 6, 3)
            bl.addWidget(btn)
            self.table.setCellWidget(i, COL_ACTION, box)
        else:
            found = [r for r in res.values() if isinstance(r, dict) and r.get("state") == "ok"]
            n.setText("به‌روز" if found else ("" if not self.apps[i].get("version") else "—"))
            n.setForeground(QColor("#2e7d32" if found else "#9e9e9e"))
        self.table.setCellWidget(i, COL_SOURCES, self.sources_widget(i, res))
        self.update_status()
        if self.only_updates.isChecked() or self.search.text():
            self.apply_row_filter(i)

    def on_finished(self, blocked):
        self.act_scan.setEnabled(True)
        msg = ""
        if blocked:
            names = "، ".join(core.SOURCE_NAMES[s] for s in blocked)
            msg = " – %s بررسی امنیتی خواست؛ اگر VPN روشن است، خاموشش کن و دوباره اسکن کن." % names
        self.update_status(done=True, extra=msg)

    def update_status(self, done=False, extra=""):
        ups = sum(1 for r in self.results.values() if core.best_update(r)[0])
        if done:
            self.status.setText("%s برنامه بررسی شد، %s آپدیت پیدا شد%s" % (fa(len(self.apps)), fa(ups), extra))
        else:
            self.status.setText("در حال بررسی… %s از %s برنامه – %s آپدیت" % (fa(self.checked), fa(len(self.apps)), fa(ups)))

    # ---- filtering
    def apply_row_filter(self, i):
        q = self.search.text().strip().lower()
        hide = False
        if q and q not in self.apps[i]["name"].lower():
            hide = True
        if self.only_updates.isChecked() and not core.best_update(self.results.get(i, {}))[0]:
            hide = True
        self.table.setRowHidden(i, hide)

    def apply_filter(self, *_):
        for i in range(len(self.apps)):
            self.apply_row_filter(i)

    # ---- actions
    def do_update(self, row, src=None):
        res = self.results.get(row, {})
        if src is None:
            src, r = core.best_update(res)
        else:
            r = res.get(src)
        if not r or not r.get("url"):
            return
        if src != "github":
            open_url(r["url"])
            return
        assets = r.get("assets") or []
        mb = QMessageBox(self)
        mb.setWindowTitle("آپدیت از گیت‌هاب")
        mb.setIcon(QMessageBox.Question)
        app = self.apps[row]
        mb.setText("%s\nنسخهٔ نصب‌شده: %s\nنسخهٔ ریلیز: %s (%s)" % (app["name"], app.get("version"), r.get("version"), r.get("repo")))
        b_dl = None
        if assets:
            b_dl = mb.addButton("دانلود داخل برنامه", QMessageBox.AcceptRole)
        else:
            mb.setInformativeText("فایل ویندوزی (exe/msi/zip) در این ریلیز پیدا نشد.")
        b_page = mb.addButton("باز کردن صفحهٔ ریلیز", QMessageBox.ActionRole)
        mb.addButton("انصراف", QMessageBox.RejectRole)
        mb.exec()
        if mb.clickedButton() == b_page:
            open_url(r["url"])
        elif b_dl is not None and mb.clickedButton() == b_dl:
            asset = assets[0]
            if len(assets) > 1:
                d = AssetDialog(assets, self)
                if d.exec() != QDialog.Accepted or not d.chosen():
                    return
                asset = d.chosen()
            self.start_download(asset)

    def start_download(self, asset):
        if self.dl and self.dl.isRunning():
            QMessageBox.information(self, "دانلود", "یک دانلود در حال انجام است.")
            return
        pd = QProgressDialog("در حال دانلود %s …" % asset["name"], "لغو", 0, 100, self)
        pd.setWindowTitle("دانلود از گیت‌هاب")
        pd.setWindowModality(Qt.WindowModal)
        pd.setMinimumDuration(0)
        pd.setAutoClose(False)
        pd.setAutoReset(False)
        pd.setValue(0)
        self.dl = DownloadWorker(asset["url"], asset["name"])

        def prog(done, total):
            if total:
                pd.setMaximum(100)
                pd.setValue(int(done * 100 / total))
                pd.setLabelText("در حال دانلود %s …\n%s از %s مگابایت" % (asset["name"], fa(round(done / 1048576, 1)), fa(round(total / 1048576, 1))))
            else:
                pd.setMaximum(0)
                pd.setLabelText("در حال دانلود %s …\n%s مگابایت" % (asset["name"], fa(round(done / 1048576, 1))))

        def finished(path, err):
            pd.close()
            if path:
                reveal(path)
                mb = QMessageBox(self)
                mb.setWindowTitle("دانلود تمام شد")
                mb.setIcon(QMessageBox.Information)
                mb.setText("فایل در پوشهٔ Downloads ذخیره شد:\n%s\n\nبرای نصب، خودت فایل را اجرا کن." % path)
                b_open = mb.addButton("اجرای فایل", QMessageBox.ActionRole)
                b_dir = mb.addButton("باز کردن پوشه", QMessageBox.ActionRole)
                mb.addButton("بستن", QMessageBox.RejectRole)
                mb.exec()
                if mb.clickedButton() == b_open:
                    if sys.platform == "win32":
                        os.startfile(path)
                elif mb.clickedButton() == b_dir:
                    reveal(path)
            elif err != "cancelled":
                QMessageBox.warning(self, "خطا", "دانلود انجام نشد:\n" + err)
        self.dl.progress.connect(prog)
        self.dl.done.connect(finished)
        pd.canceled.connect(lambda: setattr(self.dl, "cancel", True))
        self.dl.start()

    def context_menu(self, pos):
        row = self.table.rowAt(pos.y())
        if row < 0:
            return
        app = self.apps[row]
        res = self.results.get(row, {})
        m = QMenu(self)
        a_repo = m.addAction("تعیین مخزن گیت‌هاب…")
        page_actions = {}
        for src in core.SOURCE_ORDER:
            r = res.get(src) or {}
            if r.get("url"):
                page_actions[m.addAction("باز کردن صفحه در %s" % core.SOURCE_NAMES[src])] = r["url"]
        a_check = m.addAction("بررسی دوبارهٔ همین برنامه")
        a_copy = m.addAction("کپی نام برنامه")
        act = m.exec(self.table.viewport().mapToGlobal(pos))
        if act == a_repo:
            key = core.norm_key(app["name"])
            cur = self.settings.get("repos", {}).get(key, (res.get("github") or {}).get("repo", ""))
            text, ok = QInputDialog.getText(self, "مخزن گیت‌هاب", "مخزن «%s» را به شکل owner/repo بنویس (خالی = حذف):" % app["name"], text=cur or "")
            if ok:
                self.settings.setdefault("repos", {})[key] = text.strip().replace("https://github.com/", "").strip("/")
                core.save_settings(self.settings)
                self.recheck(row)
        elif act == a_check:
            self.recheck(row)
        elif act == a_copy:
            QApplication.clipboard().setText(app["name"])
        elif act in page_actions:
            open_url(page_actions[act])

    def recheck(self, row):
        app = self.apps[row]
        s = dict(self.settings)
        sig = Relay(self)
        sig.got.connect(lambda res, r=row: self._single(r, res))

        def run():
            try:
                res = core.Checker(s).check(app)
            except Exception:
                res = {}
            sig.got.emit(res)
        threading.Thread(target=run, daemon=True).start()

    def _single(self, row, res):
        self.checked -= 1 if row in self.results else 0
        self.on_checked(row, res)

    def open_settings(self):
        d = SettingsDialog(self.settings, self)
        if d.exec() == QDialog.Accepted:
            self.settings = d.values()
            core.save_settings(self.settings)
            self.rescan()


class Relay(QObject):
    got = Signal(dict)


def main():
    if sys.platform == "win32":
        try:
            import ctypes
            ctypes.windll.shell32.SetCurrentProcessExplicitAppUserModelID("ir.morteza.appupdater.windows")
        except Exception:
            pass
    app = QApplication(sys.argv)
    app.setLayoutDirection(Qt.RightToLeft)
    app.setFont(QFont("Segoe UI", 10))
    app.setStyle("Fusion")
    app.setWindowIcon(app_icon())
    w = Main()
    w.show()
    w.rescan()
    sys.exit(app.exec())


if __name__ == "__main__":
    main()
