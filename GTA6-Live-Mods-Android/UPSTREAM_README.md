# GTA VI Live Mods

A small Windows tool that applies live mods to **GTA VI story mode** on a jailbroken **PS5**, over the network through **ps5debug**. Arabic and English interface.

أداة ويندوز صغيرة تطبّق مودات حيّة على **قصة GTA VI** في **PS5** مهكّر، عن طريق الشبكة و**ps5debug**. الواجهة عربي وإنجليزي.

![English](docs/screenshot-en.png)

| | |
|---|---|
| Game | GTA VI, PS5 **PPSA38500 v01.002.001** only (other versions are detected and blocked) |
| Needs | A jailbroken PS5 running the **ps5debug** payload (port 744), and the game open |
| PC | Windows 10 / 11, one exe, no install |

## Download

Get `GTA6-Live-Mods.exe` from [Releases](../../releases), put it anywhere, and run it.

## How to use

1. Start the game on the PS5 and load the ps5debug payload.
2. Open `GTA6-Live-Mods.exe`, type the PS5 IP, and press **Connect**.
3. Each card shows its current state when it can be read from the game, a one-line description, and its buttons.
4. **English / عربي** switches the language, **About** shows the credits. The IP and language are saved next to the exe (`gta6mods.cfg`).

## Features

| Card | What it does |
|---|---|
| Frame rate | 30 (original), 60, or 120 (switches the TV to 120Hz). 60 and 120 also remove the 33 ms frame-time floor for smoother motion. Any button shows the on-screen FPS counter; *Hide counter* hides it |
| Cash / Home stash | Set the amount (max 20,000, the game's own limit) |
| Clock speed · Freeze time · Set time | Control the in-game clock (the current time is shown) |
| Health · Stamina | Full health, refill stamina |
| Invincible + stamina | No damage and stamina that does not run out (turn on again after loading a save) |
| Enemies hold fire | Enemies aim but do not shoot (helicopters still do) |
| Wanted level | 0 to 5 stars |
| Fix vehicle · Vehicle invincible · Engine | For the vehicle you are in |
| Weather | Sunny, clouds, overcast, fog, drizzle, shower, rain, thunder, thunderstorm, hurricane, sandstorm… applied at once |
| No vignette · No depth of field · No lens flare | Visual tweaks (from ZiZc3's VI-Patch) |

## Notes

- **Story mode only.** Use at your own risk and save often.
- Changes live in the game's memory: they reset when the game restarts.
- On Connect the tool only **reads**. Nothing is written until you press a button.
- The first time you set cash or stash, the tool briefly uses a debugger breakpoint to find the money item; later changes do not.

## Build from source

With MinGW-w64 (`gcc`, `windres`, `as`) on PATH, from Git Bash or MSYS2:

```sh
./build.sh          # -> dist/GTA6-Live-Mods.exe
```

| Path | Contents |
|---|---|
| `src/main.c` | The Win32 window (cards, language, about) |
| `src/mods.c` | Mod engine: definitions, state reads, memory writes, native calls through a game-thread mailbox |
| `src/ps5rpc.c` | ps5debug client (ps4debug-compatible protocol) |
| `src/json.c` | Small JSON parser |
| `defs/gta6_ppsa38500_0100.json` | Every card: addresses, natives, options, descriptions (embedded in the exe) |
| `overlay/fps_overlay.c` | Source of the on-screen FPS counter that runs inside the game (`build_overlay.sh`) |

## Credits

Developed by **0x6162**: X [@0x6162](https://x.com/0x6162) · GitHub [0xOthmanGTA](https://github.com/0xOthmanGTA)

Thanks to everyone whose work this tool builds on:

- **XeMo**: [basic-menu-src](https://github.com/OnlyMoisties/basic-menu-src) (the game-thread hook and display-buffer drawing ideas, and verified addresses) and the [GTA VI native DB](https://github.com/OnlyMoisties/gta6-native-db). ([github.com/OnlyMoisties](https://github.com/OnlyMoisties))
- **ZiZc3**: [VI-Patch](https://github.com/ZiZc3/VI-Patch) (no vignette, no depth of field, no lens flare, and the frame-time floor idea).
- The **ps4debug / ps5debug** authors, for the debugger payload and its protocol.
- **Daniel Hepper**: font8x8 (public domain), used by the FPS counter.

## License

Free to use, change and share, under the same terms as XeMo's code it builds on: give credit, keep it open source in a public repository, and do not sell it. See [LICENSE](LICENSE).

---

## بالعربي

**الطريقة:** شغّل اللعبة وحمّل ps5debug في الجهاز، وافتح الأداة، واكتب IP الجهاز، واضغط **اتصال**. كل بطاقة تبيّن حالتها (إذا تنقرا من اللعبة) ووصف قصير وأزرارها. وزر **English / عربي** يغيّر اللغة، و**حول** فيه الشكر.

**ملاحظات:** للقصة بس، والاستخدام على مسؤوليتك، واحفظ كثير. التعديلات في ذاكرة اللعبة، فتروح لما تعيد تشغيلها. وعند الاتصال الأداة **تقرأ بس**، وما تكتب شي إلا لما تضغط زر.

**من تطوير 0x6162:** X [@0x6162](https://x.com/0x6162) · GitHub [0xOthmanGTA](https://github.com/0xOthmanGTA)

**شكر خاص:** لـ **XeMo** ([basic-menu-src](https://github.com/OnlyMoisties/basic-menu-src) و[قاعدة natives حق GTA VI](https://github.com/OnlyMoisties/gta6-native-db))، ولـ **ZiZc3** ([VI-Patch](https://github.com/ZiZc3/VI-Patch))، ولمطوّرين **ps4debug / ps5debug**، ولـ **Daniel Hepper** (خط font8x8).

![عربي](docs/screenshot-ar.png)
