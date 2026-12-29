"""Vibe Launcher for Windows (Pinux console shell).
Pure Python stdlib; built to .exe with PyInstaller.
"""
import os, sys, glob, time, webbrowser, subprocess, random, tkinter as tk
from tkinter import ttk, messagebox

W, H = 420, 860
PURPLE = '#7C4DFF'
DEEP = '#311B92'
ORANGE = '#FF6B00'
BLUE = '#2962FF'
GREEN = '#2E7D32'
RED = '#E53935'

def resource_path(name):
    if hasattr(sys, '_MEIPASS'):
        return os.path.join(sys._MEIPASS, name)
    return os.path.join(os.path.dirname(os.path.abspath(__file__)), name)

def hex_gradient(c1, c2, steps=24):
    def rgb(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5))
    a, b = rgb(c1), rgb(c2)
    out = []
    for i in range(steps):
        t = i / max(1, steps - 1)
        c = tuple(int(a[j] + (b[j] - a[j]) * t) for j in range(3))
        out.append('#%02x%02x%02x' % c)
    return out

class VibePC:
    def __init__(self, root):
        self.root = root
        self.root.title('Vibe Launcher · Pinux')
        self.root.geometry(f'{W}x{H}+120+40')
        self.root.resizable(True, True)
        self.root.configure(bg='#000000')
        self.screen = 'boot'
        self.boot_step = 0
        self.onboard_step = 0
        self.light = True
        self.glass = True
        self.pinned = []
        self.console_win = None
        self.console_text = None
        self.console_blink = 0
        self.custom_commands = []
        self.power_mode = None
        self.power_drag_y = 0
        self.drag_item = None
        self.canvas = tk.Canvas(root, width=W, height=H, highlightthickness=0, bg='#000000')
        self.canvas.pack(fill='both', expand=True)
        self.canvas.bind('<Configure>', self._on_resize)
        self.bind_screen_events()
        self.start_boot()

    # ---------- Console ----------
    def log(self, text, level='INFO'):
        if self.console_text is None:
            return
        stamp = time.strftime('%H:%M:%S')
        self.console_text.insert('end', f'[{stamp}] {level}: {text}\n')
        self.console_text.see('end')
        self.console_blink += 1
        if self.console_win is not None and self.console_blink % 3 == 0:
            try: self.console_win.attributes('-alpha', 0.86)
            except Exception: pass
            self.root.after(70, lambda: self.console_win and self.console_win.attributes('-alpha', 1.0))

    def boot_logs(self):
        lines = [
            ('Pinux kernel 6.6.30-vibe booting...', 'KERN'),
            ('CPU: virtual ARM64 x4 @ 3.0GHz  |  RAM: 4096MB', 'KERN'),
            ('[ OK ] Mounted /system (ext4, ro)', 'OK'),
            ('[ OK ] Mounted /vendor (erofs)', 'OK'),
            ('[ OK ] Started pinux-init.service', 'OK'),
            ('[ OK ] Started hyperos.bootanim.service', 'OK'),
            ('[ OK ] Started vibe.glassd (AGSL runtime)', 'OK'),
            ('[ OK ] Started vibe.gestured', 'OK'),
            ('[ OK ] Started notification-daemon', 'OK'),
            ('[ OK ] Started package-manager', 'OK'),
            ('Redmi bootloader: verified', 'BOOT'),
            ('HyperOS 4.0.2 frame pipeline ready', 'BOOT'),
            ('Vibe Launcher surface created', 'UI'),
        ]
        for i, (msg, lvl) in enumerate(lines):
            self.root.after(110 * i, lambda m=msg, l=lvl: self.log(m, l))

    def open_console(self):
        if self.console_win is not None and self.console_win.winfo_exists():
            self.console_win.lift()
            return
        win = tk.Toplevel(self.root)
        win.title('Pinux Console')
        win.geometry('640x420+560+60')
        win.configure(bg='#0B0D12')
        self.console_win = win
        top = tk.Frame(win, bg='#141824')
        top.pack(fill='x')
        tk.Label(top, text='Pinux · Vibe Launcher console', fg='#82E9FF', bg='#141824',
                 font=('Consolas', 11, 'bold')).pack(side='left', padx=12, pady=8)
        tk.Button(top, text='✎', width=3, fg='white', bg='#2962FF', activebackground='#448AFF',
                  relief='flat', command=self.jump_console_bottom).pack(side='right', padx=4, pady=6)
        tk.Button(top, text='+ Добавить команду', fg='white', bg='#7C4DFF', activebackground='#9575FF',
                  relief='flat', command=self.open_command_editor).pack(side='right', padx=4, pady=6)
        text = tk.Text(win, bg='#0B0D12', fg='#D7E3FF', insertbackground='white',
                       font=('Consolas', 10), wrap='word', relief='flat')
        text.pack(fill='both', expand=True, padx=8, pady=8)
        self.console_text = text
        self.log('Pinux console attached.', 'SYS')
        self.log('Use "+ Добавить команду" to send a command.', 'SYS')
        self.boot_logs()

    def jump_console_bottom(self):
        self.log('--- cursor moved to bottom ---', 'EDIT')
        if self.console_text:
            self.console_text.see('end')

    def open_command_editor(self):
        ed = tk.Toplevel(self.console_win or self.root)
        ed.title('Новая команда')
        ed.geometry('520x240+600+500')
        ed.configure(bg='#11131A')
        tk.Label(ed, text='Команда Pinux', fg='white', bg='#11131A',
                 font=('Segoe UI', 11, 'bold')).pack(anchor='w', padx=14, pady=(12, 4))
        var = tk.StringVar()
        entry = tk.Entry(ed, textvariable=var, bg='#1C1F2B', fg='white',
                         insertbackground='white', relief='flat', font=('Consolas', 11))
        entry.pack(fill='x', padx=14)
        tk.Label(ed, text='Пример: unlock_bootloader, reboot, shutdown, pinux pm list packages',
                 fg='#8892A8', bg='#11131A', font=('Segoe UI', 9)).pack(anchor='w', padx=14, pady=6)
        def send():
            cmd = var.get().strip()
            if not cmd:
                return
            self.custom_commands.append(cmd)
            self.log('$ ' + cmd, 'CMD')
            ed.destroy()
            self.console_blink = 0
            for i in range(3):
                self.root.after(120 * i, lambda: self.log('...', 'WAIT'))
            self.root.after(420, lambda: self.run_command(cmd))
        tk.Button(ed, text='Отправить в консоль', fg='white', bg=BLUE, relief='flat',
                  command=send).pack(pady=16)
        entry.focus()

    def run_command(self, cmd):
        c = cmd.lower().strip()
        if any(k in c for k in ('reboot', 'перезагруз')):
            self.log('Restarting system services...', 'SYS')
            self.log('Broadcast: ACTION_REBOOT', 'SYS')
            self.ask_power('reboot')
        elif any(k in c for k in ('shutdown', 'poweroff', 'выключ')):
            self.log('Shutdown requested', 'SYS')
            self.ask_power('shutdown')
        elif 'unlock_bootloader' in c:
            self.log('fastboot oem unlock', 'FASTBOOT')
            self.log('Bootloader unlock token accepted', 'FASTBOOT')
            self.ask_power('reboot')
        else:
            outputs = [
                'pinux: command accepted',
                'service: vibe.sys executed (0.014s)',
                'kernel: no errors reported',
            ]
            for o in outputs:
                self.root.after(100, lambda m=o: self.log(m, 'OK'))

    # ---------- Drawing helpers ----------
    def clear(self, bg='#000000'):
        self.canvas.delete('all')
        self.canvas.configure(bg=bg)
        cw = self.canvas.winfo_width() or W
        ch = self.canvas.winfo_height() or H
        self.W, self.H = cw, ch
        return cw, ch

    def grad_bg(self, c1, c2):
        cw, ch = self.clear(c1)
        steps = 30
        cols = hex_gradient(c1, c2, steps)
        for i, col in enumerate(cols):
            y0 = int(ch * i / steps); y1 = int(ch * (i + 1) / steps) + 1
            self.canvas.create_rectangle(0, y0, cw, y1, fill=col, outline='')

    def round_rect(self, x0, y0, x1, y1, r=20, fill='#222', outline='', width=1):
        r = min(r, (x1 - x0) / 2, (y1 - y0) / 2)
        pts = [x0+r, y0, x1-r, y0, x1, y0+r, x1, y1-r,
               x1-r, y1, x0+r, y1, x0, y1-r, x0, y0+r]
        return self.canvas.create_polygon(pts, fill=fill, outline=outline, smooth=True, width=width)

    def _on_resize(self, ev):
        if self.screen not in ('boot', 'power'):
            self.render()

    def render(self):
        {'onboard': self.draw_onboard, 'lock': self.draw_lock, 'home': self.draw_home,
         'drawer': self.draw_drawer, 'settings': self.draw_settings, 'phone': self.draw_phone,
         'power_ask': self.draw_power_ask, 'power_slider': self.draw_power_slider,
         'power_loading': self.draw_power_loading, 'off': self.draw_off}.get(self.screen, lambda: None)()

    # ---------- Boot ----------
    def start_boot(self):
        self.screen = 'boot'
        self.boot_step = 0
        self.clear('#000000')
        self.log('Boot animation started', 'BOOT')
        self.boot_logs()
        self.tick_boot()

    def tick_boot(self):
        cw, ch = self.clear('#000000')
        s = self.boot_step
        cx, cy = cw / 2, ch / 2
        if s < 6:
            self.canvas.create_text(cx, cy + 10, text='REDMI', fill='white',
                                    font=('Segoe UI', 36 + s * 2, 'bold'))
            self.canvas.create_rectangle(cx - 50, cy + 34, cx + 50, cy + 40, fill=ORANGE)
        elif s < 13:
            colors = [ORANGE, PURPLE, '#29B6F6', '#FFFFFF']
            for i in range(4):
                x = -cw + (cw * 2) * ((s - 6) / 7.0) - i * 120
                self.canvas.create_rectangle(x, 0, x + 180, ch, fill=colors[i])
            self.canvas.create_text(cx, cy, text='HyperOS', fill='white', font=('Segoe UI', 30, 'bold'))
        else:
            self.canvas.create_text(cx, cy, text='Vibe Launcher', fill='white', font=('Segoe UI', 28, 'bold'))
        self.boot_step += 1
        if self.boot_step < 21:
            self.root.after(130, self.tick_boot)
        else:
            self.onboard_step = 0
            self.screen = 'onboard'
            self.render()

    # ---------- Onboarding ----------
    def draw_onboard(self):
        self.grad_bg('#F6F2FF', '#EAF3FF')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, 90, text='Vibe Launcher', fill='#222033',
                                font=('Segoe UI', 26, 'bold'))
        titles = [
            ('Добро пожаловать', 'Лёгкая, плавная оболочка\nс жидким стеклом и Pinux-консолью.'),
            ('Конфиденциальность', 'Все настройки и данные остаются\nна этом компьютере.'),
            ('Готово', 'Нажмите «Далее», чтобы перейти\nк экрану блокировки.'),
        ]
        t, sub = titles[min(self.onboard_step, 2)]
        self.round_rect(cw * 0.08, ch * 0.28, cw * 0.92, ch * 0.62, 28, '#FFFFFF', '#CFD8FF', 2)
        self.canvas.create_text(cw / 2, ch * 0.36, text=t, fill='#222033',
                                font=('Segoe UI', 22, 'bold'))
        self.canvas.create_text(cw / 2, ch * 0.48, text=sub, fill='#5C6478',
                                font=('Segoe UI', 12), justify='center')
        self.round_rect(cw * 0.14, ch * 0.84, cw * 0.86, ch * 0.84 + 58, 29, BLUE)
        self.canvas.create_text(cw / 2, ch * 0.84 + 29, text='Далее', fill='white',
                                font=('Segoe UI', 15, 'bold'), tags=('btn_next',))
        self.canvas.tag_bind('btn_next', '<Button-1>', self.onboard_next)
        self.log(f'Onboarding step {self.onboard_step + 1}/3', 'UI')

    def onboard_next(self, ev=None):
        self.onboard_step += 1
        if self.onboard_step >= 3:
            self.screen = 'lock'
            self.log('Onboarding complete', 'UI')
        self.render()

    # ---------- Lock ----------
    def draw_lock(self):
        self.grad_bg('#141A2E', '#08090F')
        cw, ch = self.W, self.H
        now = time.strftime('%H:%M')
        self.canvas.create_text(cw / 2, ch * 0.34, text=now, fill='white', font=('Segoe UI Light', 68))
        self.canvas.create_text(cw / 2, ch * 0.42, text=time.strftime('%A, %d %B'),
                                fill='#BBB', font=('Segoe UI', 14))
        self.canvas.create_text(cw / 2, ch * 0.86, text='⌃  Свайп вверх',
                                fill='#99AABB', font=('Segoe UI', 13))
        self.log('Lock screen shown', 'UI')

    # ---------- Shell chrome ----------
    def draw_chrome(self):
        cw, ch = self.W, self.H
        # top quick arrow
        self.round_rect(cw / 2 - 18, 8, cw / 2 + 18, 44, 18, '#222633', '#6688FF', 1)
        self.canvas.create_text(cw / 2, 26, text='⌄', fill='white', font=('Segoe UI', 18), tags=('top_arrow',))
        self.canvas.tag_bind('top_arrow', '<Button-1>', self.open_quick_menu)
        # gesture bar
        bar = '#111111' if self.light else '#FFFFFF'
        self.round_rect(cw / 2 - 70, ch - 14, cw / 2 + 70, ch - 8, 3, bar)

    def open_quick_menu(self, ev=None):
        menu = tk.Menu(self.root, tearoff=0, bg='#1C1F2B', fg='white', activebackground=PURPLE)
        menu.add_command(label='⌨  Консоль Pinux', command=self.open_console)
        menu.add_command(label='⛶  Полный экран', command=self.toggle_fullscreen)
        menu.add_command(label='☀  Светлая / тёмная', command=self.toggle_theme)
        menu.add_command(label='⏻  Питание', command=lambda: self.ask_power('shutdown'))
        menu.tk_popup(ev.widget.winfo_rootx() + ev.x if ev else 120, 60)

    def toggle_fullscreen(self):
        self.root.attributes('-fullscreen', not self.root.attributes('-fullscreen'))

    def toggle_theme(self):
        self.light = not self.light
        self.log('Theme switched to ' + ('light' if self.light else 'dark'), 'UI')
        self.render()

    # ---------- Home ----------
    def windows_apps(self):
        found = []
        roots = [os.environ.get('ProgramFiles', r'C:\Program Files'),
                 os.environ.get('SystemRoot', r'C:\Windows')]
        for base in roots:
            if not base or not os.path.isdir(base):
                continue
            for p in glob.glob(os.path.join(base, '*', '*.exe'))[:40]:
                name = os.path.splitext(os.path.basename(p))[0]
                if name.lower() not in ('msedge', 'cmd', 'powershell'):
                    found.append((name, p))
        return found[:24]

    def draw_home(self):
        self.grad_bg('#E8F0FF' if self.light else '#101322', '#FFFFFF' if self.light else '#07080E')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, 110, text=time.strftime('%H:%M'),
                                fill='#222' if self.light else 'white', font=('Segoe UI Light', 56))
        self.canvas.create_text(cw / 2, 165, text=time.strftime('%A, %d %B'),
                                fill='#556' if self.light else '#AAB', font=('Segoe UI', 14))
        # pinned / home icons
        apps = self.pinned or [('Телефон', 'phone'), ('Сообщения', 'messages'),
                               ('Браузер', 'browser'), ('Камера', 'camera'),
                               ('Консоль', 'console'), ('Меню', 'drawer')]
        for i, (name, kind) in enumerate(apps[:16]):
            r, col = i // 4, i % 4
            x = 36 + col * 92; y = 220 + r * 104
            self.round_rect(x, y, x + 64, y + 64, 18, PURPLE if kind != 'console' else '#1C2233', '#FFFFFF55', 1)
            self.canvas.create_text(x + 32, y + 32, text={'phone':'☎','messages':'✉','browser':'🌐','camera':'◉','console':'⌨','drawer':'▦'}.get(kind, '◆'),
                                    fill='white', font=('Segoe UI', 24))
            self.canvas.create_text(x + 32, y + 80, text=name,
                                    fill='#222' if self.light else '#DDD', font=('Segoe UI', 10),
                                    tags=(f'app_{i}',))
            self.canvas.tag_bind(f'app_{i}', '<Button-1>', lambda e, n=name, k=kind: self.open_item(n, k))
        # dock
        dock = [('Телефон','phone'), ('Сообщения','messages'), ('Браузер','browser'), ('Камера','camera')]
        self.round_rect(18, ch - 124, cw - 18, ch - 44, 26,
                        '#FFFFFFCC' if self.light else '#1C1F2BCC', '#B388FF', 1)
        for i, (name, kind) in enumerate(dock):
            x = 34 + i * 92; y = ch - 114
            self.round_rect(x, y, x + 60, y + 60, 16, ['#4CAF50','#2196F3','#FF9800','#1C1C1E'][i])
            self.canvas.create_text(x + 30, y + 30, text=['☎','✉','🌐','◉'][i],
                                    fill='white', font=('Segoe UI', 22), tags=(f'dock_{i}',))
            self.canvas.tag_bind(f'dock_{i}', '<Button-1>', lambda e, n=name, k=kind: self.open_item(n, k))
        self.draw_chrome()
        self.log('Home screen rendered', 'UI')

    def open_item(self, name, kind):
        self.log(f'launch {name} ({kind})', 'APP')
        if kind == 'console': self.open_console(); return
        if kind == 'drawer': self.screen = 'drawer'; self.render(); return
        if kind == 'phone': self.screen = 'phone'; self.render(); return
        if kind == 'browser':
            try: webbrowser.open('https://www.google.com')
            except Exception: pass
            return
        if kind == 'camera':
            messagebox.showinfo('Камера', 'Камера Windows не предоставляет прямого API из Python.\nОткройте приложение «Камера» Windows.')
            return
        if kind == 'messages':
            try: os.startfile('ms-settings:')
            except Exception: pass
            return
        # real Windows exe pinned from drawer
        path = next((p for n, p in self.pinned if n == name and p.endswith('.exe')), None)
        if path:
            try: os.startfile(path); self.log(f'started {path}', 'EXEC')
            except Exception as e: self.log(str(e), 'ERR')

    # ---------- Drawer ----------
    def draw_drawer(self):
        self.grad_bg('#F3F0FF' if self.light else '#141624', '#FFFFFF' if self.light else '#0A0B12')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, 70, text='Меню приложений', fill='#222' if self.light else 'white',
                                font=('Segoe UI', 20, 'bold'))
        self.round_rect(cw / 2 - 80, ch - 76, cw / 2 + 80, ch - 40, 18, '#DDD8FF' if self.light else '#222633')
        self.canvas.create_text(cw / 2, ch - 58, text='‹ Назад', fill='#222' if self.light else 'white',
                                font=('Segoe UI', 12), tags=('back_drawer',))
        self.canvas.tag_bind('back_drawer', '<Button-1>', lambda e: self.go_home())
        apps = self.windows_apps()
        for i, (name, path) in enumerate(apps[:14]):
            r, col = i // 3, i % 3
            x = 22 + col * 130; y = 120 + r * 92
            self.round_rect(x, y, x + 110, y + 70, 16, '#FFFFFF' if self.light else '#1E2230', '#CFD8DC', 1)
            self.canvas.create_text(x + 55, y + 26, text='▣', fill=PURPLE, font=('Segoe UI', 20))
            self.canvas.create_text(x + 55, y + 52, text=name[:16], fill='#222' if self.light else 'white',
                                    font=('Segoe UI', 9), tags=(f'winapp_{i}',))
            self.canvas.tag_bind(f'winapp_{i}', '<Button-1>', lambda e, n=name, p=path: self.launch_windows_app(n, p))
            self.canvas.tag_bind(f'winapp_{i}', '<B1-Motion>', lambda e, n=name, k='win', p=path: self.drag_to_home(e, n, k, p))
        self.draw_chrome()

    def launch_windows_app(self, name, path):
        self.log(f'os.startfile {path}', 'EXEC')
        try: os.startfile(path)
        except Exception as e: messagebox.showerror('Ошибка запуска', str(e))

    def drag_to_home(self, ev, name, kind, path=None):
        self.drag_item = (name, kind, path)
        self.screen = 'home'; self.render()
        self.pinned.append((name, kind if path is None else name, path))
        if path:
            self.pinned[-1] = (name, name, path)
        self.log(f'pinned {name} to home', 'UI')

    # ---------- Settings ----------
    def draw_settings(self):
        self.grad_bg('#F6F2FF', '#EAF3FF')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, 76, text='Vibe Launcher', fill='#222033', font=('Segoe UI', 22, 'bold'))
        self.canvas.create_text(cw / 2, 106, text='Настройки Pinux', fill='#6C7080', font=('Segoe UI', 12))
        opts = [('Жидкое стекло', self.glass), ('Светлый режим', self.light), ('Консоль Pinux', True)]
        for i, (label, val) in enumerate(opts):
            y = 160 + i * 76
            self.round_rect(24, y, cw - 24, y + 62, 18, '#FFFFFF', '#D0D6F0', 1)
            self.canvas.create_text(44, y + 31, text=label, anchor='w', fill='#222', font=('Segoe UI', 13), tags=(f'opt_{i}',))
            self.round_rect(cw - 78, y + 17, cw - 32, y + 45, 14, BLUE if val else '#B0BEC5')
            self.canvas.tag_bind(f'opt_{i}', '<Button-1>', lambda e, idx=i: self.toggle_setting(idx))
        self.round_rect(24, ch - 120, cw - 24, ch - 64, 22, BLUE)
        self.canvas.create_text(cw / 2, ch - 92, text='Открыть консоль', fill='white',
                                font=('Segoe UI', 13, 'bold'), tags=('open_console_btn',))
        self.canvas.tag_bind('open_console_btn', '<Button-1>', lambda e: self.open_console())
        self.round_rect(cw / 2 - 80, ch - 52, cw / 2 + 80, ch - 20, 16, '#E0E0EE')
        self.canvas.create_text(cw / 2, ch - 36, text='‹ Домой', fill='#222', font=('Segoe UI', 12), tags=('back_home',))
        self.canvas.tag_bind('back_home', '<Button-1>', lambda e: self.go_home())
        self.draw_chrome()

    def toggle_setting(self, idx):
        if idx == 0: self.glass = not self.glass
        if idx == 1: self.light = not self.light
        self.log('settings toggled ' + str(idx), 'UI')
        self.render()

    # ---------- Built-in Phone ----------
    def draw_phone(self):
        self.grad_bg('#0E1118', '#05070B')
        cw, ch = self.W, self.H
        self.canvas.create_text(36, 40, text='‹ Назад', anchor='w', fill='white', font=('Segoe UI', 14), tags=('phone_back',))
        self.canvas.tag_bind('phone_back', '<Button-1>', lambda e: self.go_home())
        self.canvas.create_text(cw / 2, 44, text='Телефон', fill='white', font=('Segoe UI', 18, 'bold'))
        self.canvas.create_text(cw / 2, 120, text=self.number if hasattr(self, 'number') and self.number else 'Введите номер',
                                fill='white', font=('Segoe UI', 28))
        keys = ['1','2','3','4','5','6','7','8','9','*','0','#']
        for i, k in enumerate(keys):
            r, col = i // 3, i % 3
            x = 56 + col * 110; y = 200 + r * 96
            self.canvas.create_oval(x - 34, y - 34, x + 34, y + 34, fill='#1E2433', outline='#3C4660')
            self.canvas.create_text(x, y, text=k, fill='white', font=('Segoe UI', 22), tags=(f'key_{i}',))
            self.canvas.tag_bind(f'key_{i}', '<Button-1>', lambda e, kk=k: self.phone_key(kk))
        self.round_rect(60, ch - 180, cw - 60, ch - 126, 27, GREEN)
        self.canvas.create_text(cw / 2, ch - 153, text='Позвонить', fill='white',
                                font=('Segoe UI', 15, 'bold'), tags=('call_btn',))
        self.canvas.tag_bind('call_btn', '<Button-1>', lambda e: self.phone_call())
        self.draw_chrome()

    def phone_key(self, k):
        if not hasattr(self, 'number'): self.number = ''
        if len(self.number) < 15: self.number += k
        self.log('dial key ' + k, 'DIAL')
        self.render()

    def phone_call(self):
        num = getattr(self, 'number', '')
        self.log('ACTION_DIAL tel:' + num, 'DIAL')
        try: os.startfile(f'dial:{num}')
        except Exception:
            try: webbrowser.open(f'tel:{num}')
            except Exception: pass
        messagebox.showinfo('Телефон', f'Вызов: {num or "(пусто)"}')

    # ---------- Power flow ----------
    def ask_power(self, mode=None):
        self.power_mode = mode or 'shutdown'
        self.screen = 'power_ask'
        self.render()
        self.log('power dialog: ' + self.power_mode, 'SYS')

    def draw_power_ask(self):
        self.grad_bg('#1A1A22', '#0C0C12')
        cw, ch = self.W, self.H
        self.round_rect(36, ch * 0.34, cw - 36, ch * 0.62, 26, '#1C1F2C', '#6677AA', 2)
        self.canvas.create_text(cw / 2, ch * 0.42, text='Вы хотите перезагрузить телефон?',
                                fill='white', font=('Segoe UI', 15, 'bold'), justify='center')
        self.round_rect(60, ch * 0.50, cw / 2 - 10, ch * 0.50 + 48, 22, '#2A2E3D')
        self.canvas.create_text((60 + cw / 2 - 10) / 2, ch * 0.50 + 24, text='Нет',
                                fill='white', font=('Segoe UI', 13), tags=('power_no',))
        self.canvas.tag_bind('power_no', '<Button-1>', lambda e: self.go_home())
        self.round_rect(cw / 2 + 10, ch * 0.50, cw - 60, ch * 0.50 + 48, 22,
                        GREEN if self.power_mode == 'reboot' else RED)
        self.canvas.create_text((cw / 2 + 10 + cw - 60) / 2, ch * 0.50 + 24, text='Да',
                                fill='white', font=('Segoe UI', 13, 'bold'), tags=('power_yes',))
        self.canvas.tag_bind('power_yes', '<Button-1>', lambda e: self.power_slider())

    def power_slider(self):
        self.screen = 'power_slider'
        self.power_drag_y = 0
        self.render()

    def draw_power_slider(self):
        self.clear('#08080C')
        cw, ch = self.W, self.H
        active = self.power_drag_y > 90
        color = (GREEN if self.power_mode == 'reboot' else RED) if active else '#333847'
        self.canvas.create_text(cw / 2, ch * 0.22, text='Свайп вверх', fill='#8890A0', font=('Segoe UI', 13))
        y0 = ch * 0.58 - self.power_drag_y
        self.round_rect(cw / 2 - 46, y0, cw / 2 + 46, y0 + 200, 46, color, '#FFFFFF44', 2)
        self.canvas.create_text(cw / 2, y0 + 100, text='⏻' if active else '⌃',
                                fill='white', font=('Segoe UI', 40), tags=('power_knob',))
        self.canvas.create_text(cw / 2, ch * 0.80,
                                text='Перезагрузка' if self.power_mode == 'reboot' else 'Выключение',
                                fill='white' if active else '#667', font=('Segoe UI', 15))

    def power_loading(self):
        self.screen = 'power_loading'
        self.clear('#000000')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, ch / 2, text='Vibe Launcher', fill='white', font=('Segoe UI', 26, 'bold'))
        self.log('Pinux shutdown sequence...' if self.power_mode == 'shutdown' else 'Pinux reboot sequence...', 'SYS')
        if self.power_mode == 'reboot':
            self.root.after(3000, self.start_boot)
        else:
            self.root.after(3000, lambda: (self.screen == 'off', self.render()))

    def draw_power_loading(self):
        cw, ch = self.clear('#000000')
        for i in range(3):
            self.canvas.create_text(cw / 2, ch / 2 + 40 + i * 28, text='•  •  •', fill='#666', font=('Segoe UI', 20))

    def draw_off(self):
        self.clear('#000000')
        cw, ch = self.W, self.H
        self.canvas.create_text(cw / 2, ch / 2, text='Выключено\nНажмите, чтобы включить',
                                fill='#444', font=('Segoe UI', 16), justify='center')
        self.canvas.bind('<Button-1>', lambda e: self.start_boot())

    # ---------- Events ----------
    def go_home(self):
        self.screen = 'home'
        self.render()

    def bind_screen_events(self):
        self.canvas.bind('<ButtonPress-1>', self.on_down)
        self.canvas.bind('<B1-Motion>', self.on_drag)
        self.canvas.bind('<ButtonRelease-1>', self.on_up)

    def on_down(self, ev):
        self.down_y = ev.y
        if self.screen == 'power_slider':
            self.drag_power = True

    def on_drag(self, ev):
        if self.screen == 'power_slider' and getattr(self, 'drag_power', False):
            self.power_drag_y = max(0, self.down_y - ev.y)
            self.draw_power_slider()

    def on_up(self, ev):
        self.drag_power = False
        if self.screen == 'lock' and self.down_y - ev.y > 90:
            self.log('unlock swipe', 'UI')
            self.go_home()
        elif self.screen == 'power_slider':
            if self.power_drag_y > 90:
                self.power_loading()
            else:
                self.power_drag_y = 0
                self.draw_power_slider()
        elif self.screen == 'off':
            self.start_boot()

def main():
    root = tk.Tk()
    try:
        root.iconbitmap(resource_path('icon.ico'))
    except Exception:
        pass
    VibePC(root)
    root.mainloop()

if __name__ == '__main__':
    main()
