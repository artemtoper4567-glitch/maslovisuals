import os
import random
import shutil
import subprocess
import sys
import threading
import tkinter as tk
from tkinter import messagebox, ttk
import traceback
import uuid

import minecraft_launcher_lib as mcl

APP_TITLE = "maslovisuals"
BASE_DIR = (
    os.path.dirname(sys.executable)
    if getattr(sys, "frozen", False)
    else os.path.dirname(os.path.abspath(__file__))
)
GAME_DIR = os.path.join(BASE_DIR, "maslo_mc_data")
MOD_JAR_NAME = "maslovisuals-1.21.4.jar"
MOD_SUPPORTED_VERSION = "1.21.4"

BG_WHITE = "#FFFFFF"
BG_SOFT = "#F0FDF4"
GREEN_MAIN = "#16A34A"
GREEN_DARK = "#14532D"
GREEN_HOVER = "#15803D"
TEXT_DARK = "#0F291A"
TEXT_MUTED = "#4B6B57"

PREFIXES = ["Maslo", "Fresh", "Olive", "Butter", "Cream", "Mint", "Leaf", "Pure"]
SUFFIXES = ["Visual", "Craft", "Drop", "Glow", "Cube", "Dash", "Wave", "Lite"]

def generate_nick() -> str:
    return f"{random.choice(PREFIXES)}{random.choice(SUFFIXES)}{random.randint(10, 99)}"[:16]

def resource_path(name: str) -> str:
    root = getattr(sys, "_MEIPASS", BASE_DIR)
    return os.path.join(root, name)

def install_bundled_mod_if_compatible(base_version: str) -> bool:
    if base_version != MOD_SUPPORTED_VERSION:
        return False
    src = resource_path(MOD_JAR_NAME)
    if not os.path.exists(src):
        return False
    mods_dir = os.path.join(GAME_DIR, "mods")
    os.makedirs(mods_dir, exist_ok=True)
    shutil.copy2(src, os.path.join(mods_dir, MOD_JAR_NAME))
    return True

class MasloVisualsLauncher(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.title(APP_TITLE)
        self.geometry("560x470")
        self.resizable(False, False)
        self.configure(bg=BG_WHITE)

        ico = resource_path("maslo.ico")
        if os.path.exists(ico):
            try:
                self.iconbitmap(ico)
            except Exception:
                pass

        self.nick_var = tk.StringVar(value=generate_nick())
        self.version_var = tk.StringVar(value=MOD_SUPPORTED_VERSION)
        self.ram_var = tk.IntVar(value=4)
        self.status_var = tk.StringVar(value="Готов к запуску. Для 1.21.4 встроен мод (меню: Right Shift).")
        self.is_busy = False

        self._build_ui()
        threading.Thread(target=self._load_all_versions, daemon=True).start()

    def _build_ui(self) -> None:
        tk.Frame(self, bg=GREEN_MAIN, height=8).pack(fill="x")

        header = tk.Frame(self, bg=BG_WHITE, padx=24, pady=14)
        header.pack(fill="x")

        logo = tk.Canvas(header, width=46, height=46, bg=BG_WHITE, highlightthickness=0)
        logo.pack(side="left", padx=(0, 12))
        logo.create_rectangle(16, 4, 30, 11, fill=GREEN_DARK, outline="")
        logo.create_rectangle(10, 12, 36, 42, fill=BG_SOFT, outline=GREEN_MAIN, width=3)
        logo.create_rectangle(13, 24, 33, 39, fill=GREEN_MAIN, outline="")
        logo.create_oval(19, 27, 27, 35, fill=BG_WHITE, outline="")

        tk.Label(
            header,
            text="maslo",
            font=("Segoe UI", 24, "bold"),
            fg=GREEN_MAIN,
            bg=BG_WHITE,
        ).pack(side="left")
        tk.Label(
            header,
            text="visuals",
            font=("Segoe UI", 24, "bold"),
            fg=GREEN_DARK,
            bg=BG_WHITE,
        ).pack(side="left")

        panel = tk.Frame(self, bg=BG_SOFT, padx=22, pady=18, highlightbackground="#BBF7D0", highlightthickness=1)
        panel.pack(fill="both", expand=True, padx=20, pady=(0, 16))

        tk.Label(panel, text="НИК ИГРОКА", font=("Segoe UI", 9, "bold"), fg=TEXT_MUTED, bg=BG_SOFT).grid(
            row=0, column=0, sticky="w", pady=(0, 4)
        )
        nick_row = tk.Frame(panel, bg=BG_SOFT)
        nick_row.grid(row=1, column=0, columnspan=2, sticky="ew", pady=(0, 12))

        tk.Entry(
            nick_row,
            textvariable=self.nick_var,
            font=("Consolas", 12, "bold"),
            bg=BG_WHITE,
            fg=TEXT_DARK,
            relief="solid",
            bd=1,
            width=26,
        ).pack(side="left", ipady=6, padx=(0, 10))

        tk.Button(
            nick_row,
            text="Случайный ник",
            command=lambda: self.nick_var.set(generate_nick()),
            font=("Segoe UI", 9, "bold"),
            bg=BG_WHITE,
            fg=GREEN_DARK,
            activebackground="#DCFCE7",
            relief="solid",
            bd=1,
            cursor="hand2",
            padx=12,
            pady=6,
        ).pack(side="left")

        tk.Label(panel, text="ВЕРСИЯ MINECRAFT (ЛЮБАЯ РЕЛИЗНАЯ)", font=("Segoe UI", 9, "bold"), fg=TEXT_MUTED, bg=BG_SOFT).grid(
            row=2, column=0, columnspan=2, sticky="w", pady=(0, 4)
        )
        self.version_box = ttk.Combobox(
            panel,
            textvariable=self.version_var,
            values=[MOD_SUPPORTED_VERSION, "1.21.1", "1.20.4", "1.20.1", "1.19.4", "1.16.5", "1.12.2", "1.8.9"],
            width=30,
        )
        self.version_box.grid(row=3, column=0, columnspan=2, sticky="w", ipady=4, pady=(0, 12))

        tk.Label(panel, text="ПАМЯТЬ JAVA (ГБ)", font=("Segoe UI", 9, "bold"), fg=TEXT_MUTED, bg=BG_SOFT).grid(
            row=4, column=0, sticky="w"
        )
        tk.Scale(
            panel,
            from_=2,
            to=12,
            orient="horizontal",
            variable=self.ram_var,
            bg=BG_SOFT,
            fg=TEXT_DARK,
            troughcolor="#DCFCE7",
            activebackground=GREEN_MAIN,
            highlightthickness=0,
            length=230,
        ).grid(row=5, column=0, columnspan=2, sticky="w", pady=(0, 10))

        self.progress = ttk.Progressbar(panel, mode="determinate", length=470)
        self.progress.grid(row=6, column=0, columnspan=2, sticky="ew", pady=(4, 6))

        tk.Label(
            panel,
            textvariable=self.status_var,
            font=("Segoe UI", 9),
            fg=TEXT_MUTED,
            bg=BG_SOFT,
            wraplength=470,
            justify="left",
        ).grid(row=7, column=0, columnspan=2, sticky="w", pady=(0, 12))

        self.launch_btn = tk.Button(
            panel,
            text="ИГРАТЬ — MASLOVISUALS",
            command=self._on_launch,
            font=("Segoe UI", 11, "bold"),
            bg=GREEN_MAIN,
            fg=BG_WHITE,
            activebackground=GREEN_HOVER,
            activeforeground=BG_WHITE,
            relief="flat",
            cursor="hand2",
            pady=11,
        )
        self.launch_btn.grid(row=8, column=0, columnspan=2, sticky="ew")

        panel.columnconfigure(0, weight=1)
        panel.columnconfigure(1, weight=1)

    def _load_all_versions(self) -> None:
        try:
            all_versions = mcl.utils.get_version_list()
            releases = [v["id"] for v in all_versions if v.get("type") == "release"]
            if releases:
                self.after(0, lambda: self.version_box.configure(values=releases))
        except Exception:
            pass

    def _set_status(self, text: str) -> None:
        self.after(0, lambda: self.status_var.set(text))

    def _set_progress(self, value: int) -> None:
        self.after(0, lambda: self.progress.configure(value=value))

    def _set_max(self, maximum: int) -> None:
        self.after(0, lambda: self.progress.configure(maximum=max(1, maximum)))

    def _on_launch(self) -> None:
        if self.is_busy:
            return
        nick = self.nick_var.get().strip()
        version = self.version_var.get().strip()
        if not nick or not version:
            messagebox.showwarning(APP_TITLE, "Укажи ник и версию Minecraft.")
            return
        self.is_busy = True
        self.launch_btn.configure(state="disabled", text="ЗАГРУЗКА ВЕРСИИ...")
        threading.Thread(target=self._run_game, args=(nick, version, self.ram_var.get()), daemon=True).start()

    def _run_game(self, nick: str, base_version: str, ram_gb: int) -> None:
        try:
            os.makedirs(GAME_DIR, exist_ok=True)
            cb = {"setStatus": self._set_status, "setProgress": self._set_progress, "setMax": self._set_max}
            self._set_status(f"Загрузка Minecraft {base_version}...")
            mcl.install.install_minecraft_version(base_version, GAME_DIR, callback=cb)

            launch_version = base_version
            if install_bundled_mod_if_compatible(base_version):
                self._set_status("Установка Fabric и встроенного меню maslovisuals (Right Shift)...")
                mcl.fabric.install_fabric(base_version, GAME_DIR)
                for item in mcl.utils.get_installed_versions(GAME_DIR):
                    vid = item["id"]
                    if "fabric-loader" in vid and base_version in vid:
                        launch_version = vid
                        break

            options = {
                "username": nick,
                "uuid": str(uuid.uuid3(uuid.NAMESPACE_DNS, f"OfflinePlayer:{nick}")),
                "token": "0",
                "jvmArguments": [f"-Xmx{ram_gb}G", f"-Xms{min(2, ram_gb)}G"],
            }
            cmd = mcl.command.get_minecraft_command(launch_version, GAME_DIR, options)
            self._set_status(f"Запуск {launch_version} под ником {nick}...")
            subprocess.run(cmd, cwd=GAME_DIR, check=False)
            self._set_status("Игра закрыта. Готов к новому запуску.")
        except Exception as exc:
            self._set_status(f"Ошибка: {exc}")
            self.after(0, lambda: messagebox.showerror(APP_TITLE, str(exc)))
        finally:
            self.is_busy = False
            self.after(0, lambda: self.launch_btn.configure(state="normal", text="ИГРАТЬ — MASLOVISUALS"))

if __name__ == "__main__":
    try:
        app = MasloVisualsLauncher()
        app.mainloop()
    except Exception:
        err = traceback.format_exc()
        with open(os.path.join(BASE_DIR, "launcher_error.log"), "w", encoding="utf-8") as f:
            f.write(err)
        messagebox.showerror(APP_TITLE, err)
