<img src="docs/img/banner-purple.png" alt="Elf Launcher">

Home screen and browser ELF payload launcher for a jailbroken PS5.

## Quick start

1. Jailbreak and start elfldr on port `9021`.
2. Send `elf-launcher.elf` from the [latest release](https://github.com/X-F1REBALL-X/elf-launcher/releases/latest). It installs the home screen tile.
3. Open the tile, or `http://<PS5 IP>:1000` from your phone or PC.
4. Optional: install the app for your PC or phone. Enter the console IP the first time.
   - Windows: [`ElfLauncher.exe`](https://github.com/X-F1REBALL-X/elf-launcher/releases/latest/download/ElfLauncher.exe)
   - Android: [`ElfLauncher.apk`](https://github.com/X-F1REBALL-X/elf-launcher/releases/latest/download/ElfLauncher.apk)

The full [guide](https://x-f1reball-x.github.io/elf-launcher/docs/guide/) has more detail.

## Features

- Home screen tile and a page on port `1000`, from the tile, the PS5 browser, or a phone or PC on the same network.
- Catalog of payloads. Download once, load any time. Popular is sorted by GitHub stars.
- AutoPayload after every jailbreak, with profiles and a start delay. Pin payloads for Quick launch.
- Updates for saved payloads, and the launcher can update itself.
- PS5 Files, a text editor, Running, an event log, plus Restart, Rest mode and Power off.
- Load an ELF from your phone or PC, from USB, or from a path on the console.
- Backup and Restore. Made for the DualSense. Ten languages. Works on phones and tablets.

## Controller

- D-pad: move between tiles, buttons and the sidebar
- Cross: press the selected item
- Triangle: refresh the page
- Circle: go back
- Square: open the Quick menu

## Gallery

Home, with Quick launch, Running, power and AutoPayload:

![Home](docs/guide/img/shot-home.png)

All payloads:

![All payloads](docs/guide/img/shot-all-payloads.png)

Downloaded, with Update for payloads that have a newer version:

![Downloaded](docs/guide/img/shot-downloaded.png)

AutoPayload with profiles:

![AutoPayload](docs/guide/img/shot-autopayload.png)

PS5 Files, including Root:

![PS5 Files](docs/guide/img/shot-ps5-files.png)

Load file, with the address and QR code to send an ELF from your phone or PC:

![Load file](docs/guide/img/shot-load-file.png)

## What's new in 2.1.8

- Built with PS5 Payload SDK 14.42 support.
- Fixed Media tab tile installation on PS5 14.42 (`sceAppInstUtilAppInstallAll` fallback).
- Added WK Autoloader and WK Store Restore to the payload catalog.

## What's new in 2.1.7

- New look: dark theme by default, a theme picker, one tile design on every page, and better layouts for TV, phone and tablet.
- Faster pages. Tiles and icons show up right away, and icons are shrunk on the console.
- DualSense: clearer focus, Cross runs the framed tile, smoother D-pad scrolling.
- Safer: the page only answers on the console's own address, and updates check the certificate.
- The event log is written in plain words, without debug lines.

Every version has notes on the [releases page](https://github.com/X-F1REBALL-X/elf-launcher/releases).

## More

- The catalog is `payloads.json`. A daily workflow updates release URLs and a [payload mirror](https://github.com/X-F1REBALL-X/elf-launcher/releases/tag/payload-mirror) for files that cannot be followed directly.
- Windows and Android companion apps are attached to the [latest release](https://github.com/X-F1REBALL-X/elf-launcher/releases/latest). They open the console page in a native window. The first time, enter the console IP. In the Android app, long-press an empty spot on the page to change it later.
- Build files for the console payload and the companion apps are in the repository. The released files are the supported way to install.

## Security

The launcher on port 1000 has no password. Anyone on your local network who can reach the console can run payloads, browse and change files anywhere on the console, and turn it off. Use it on a home network you trust, and close the launcher (Quit) when you do not need it.

Pages from other sites cannot use it: the launcher only answers requests addressed to the console's own IP or 127.0.0.1, and changes need the launcher's own page.

## License

The `LICENSE` file contains the GNU General Public License, version 3.

Payloads in the catalog are not part of this project. They keep their own authors and licenses.

## Credits

- [elfldr](https://github.com/ps5-payload-dev/elfldr) by ps5-payload-dev. The repository includes the official `elfldr-ps5.elf` loader, and the console payload is built with elfldr sources.
- [PS5 Payload SDK](https://github.com/ps5-payload-dev/sdk) by ps5-payload-dev, used to build the console payload.
- [go-webview2](https://github.com/jchv/go-webview2) by jchv, used by the Windows app.

Developed by X-F1REBALL-X.

[Support the project on Ko-fi](https://ko-fi.com/xf1reballx). The project stays free and open source.
