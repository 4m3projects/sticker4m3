# Sticker4M3 – die Andy-Sammlung

Alle **68 Andy-Sticker** aus dem überarbeiteten Paket, mit transparentem Hintergrund und Animation. Die Galerie bietet Suche nach Motiv, Nummer oder Emoji, Kategorien, drei Vorschauhintergründe und einzelne PNG-Downloads.

**Eigene Projektseite:** https://4m3projects.github.io/sticker4m3/

Die komplette Website einschließlich Bildern, Vorschauen, Skripten und Hilfe liegt in diesem Repository. Die 4M3-Hauptseite erhält nur einen Eintrag unter **Projekte → Sticker**.

[Andy-Sticker in Signal öffnen](https://signal.art/addstickers/#pack_id=7a1b1c2a5c5002ae0da5e5e0dbacef64&pack_key=ff54950d0b56dbef98e6821114ac5a4973dcaf919fb0270b756f320380530a45).

## WhatsApp-Versionen

[Andy und Cat für WhatsApp](https://4m3projects.github.io/sticker4m3/stickers/whatsapp/): 68 Andy-Originalmotive als abgeleitete WebP-Dateien in derselben Auflösung von 512 × 512 Pixeln. Die zwei freigegebenen Cat-Motive liegen zusätzlich als 768-Pixel-Master unter `stickers/cat/master/`. WhatsApp-Versionen sind davon getrennt. GitHub Pages erzeugt die Andy-Dateien und die Importpakete beim Build. Die Pakete werden lokal in einer App importiert, die animierte `.wastickers` unterstützt; es werden keine WhatsApp-Konten oder Stickerläden automatisch geändert.

### Sticker4M3-App für Android

Die [signierte Android-App mit Installationsanleitung](https://4m3projects.github.io/sticker4m3/stickers/whatsapp/#android) hat Andy Top 30 an Bord. Weitere Pakete kommen aus dem von Pages erzeugten Katalog. Änderungen an [`android/packs.json`](android/packs.json) und den zugehörigen Stickerdateien genügen für neue oder überarbeitete Pakete; kein APK-Update erforderlich. Der Ablauf steht in [`android/README.md`](android/README.md).

### Andy Top 30

Das empfohlene erste WhatsApp-Paket enthält 30 häufige Chat-Reaktionen aus den bestehenden Motiven, mit Herz, Küsschen und Umarmung. Auswahl orientiert sich an [Emoji-Häufigkeiten von Unicode](https://blog.unicode.org/2021/12/our-most-frequently-used-emoji.html), nicht an einer WhatsApp-internen Statistik. `tools/build-andy-top30.py` interpoliert Bewegungen in passender Qualität und hält 512 × 512 Pixel, Transparenz, ursprüngliche Laufzeit und das Limit von 500.000 Byte ein. Die Original-APNGs und die vollständigen WhatsApp-Pakete in Signal-Reihenfolge bleiben unverändert.

## Motive und Dateien

- Die 68 unveränderten Originale liegen unter `stickers/andy/animated/andy-01.png` bis `andy-68.png`. Es sind animierte PNG-Dateien (APNG), jeweils 512 × 512 Pixel.
- [Katalog mit allen Motiven](stickers/andy/catalog.json) und [Emoji-Zuordnung als CSV](stickers/andy/emoji-zuordnung.csv).
- `assets/andy-previews.png` bündelt ruhige, verkleinerte Vorschauen aus dem ersten Bild jedes Originals. Animationen werden erst auf „Abspielen“ geladen; „Stoppen“ stellt die Vorschau wieder her. Immer nur ein Sticker spielt gleichzeitig.
- Das bisher veröffentlichte Begrüßungsmotiv bleibt unter [stickers/andy/andy-01.png](stickers/andy/andy-01.png) erhalten und dient als Cover.

### Andy – ein fröhliches Hallo

Andy, ein grau-brauner Hamster mit großen dunklen Augen, rosa Ohren und heller Brust, sitzt frontal und lächelt mit geöffnetem Mund. Die Vorderpfoten liegen vor seinem runden Körper; der Hintergrund ist transparent.

## Lokal starten und prüfen

Im Repository `python -m http.server 8000` starten und `http://localhost:8000` öffnen. Alle Dateien der Galerie sind lokal enthalten. Navigation zu Hauptseite, Projekten und Impressum führt ins öffentliche 4M3-Angebot.

Automatische Prüfungen:

```sh
node tools/check-gallery.mjs
node --check script.js
node --check shared/site.js
```

Die Prüfung vergleicht Anzahl, Maße und Prüfsummen aller 68 Originale und kontrolliert Karten, Downloadlinks und Hilfedaten. Suche, Kategorien, Nachladen, Einzelanimationen, PNG-Download und Hilfe zusätzlich im Browser bei 320×480, 480×320, 390×844 und Desktop prüfen. Die Galerie enthält auch ohne JavaScript alle 68 Karten und Downloadlinks; nur Komfortfunktionen benötigen JavaScript.

## Veröffentlichung

`.github/workflows/pages.yml` prüft Änderungen und veröffentlicht bei Änderungen auf **main** eine Website aus diesem Repository. Unter **Settings → Pages → Source** muss **GitHub Actions** gewählt sein. Der Workflow übernimmt ausschließlich die öffentlichen Seitendateien und Assets in das Pages-Artefakt. Eine Weiterleitung bzw. Projektkarte auf der Hauptseite verweist auf die eigene Projektseite; dort wird keine zweite Galerie gepflegt.

## Hilfe und Pflege

Die Hilfe liegt in `help-topics.json` und lädt erst beim Öffnen. `shared/site.css` und `shared/site.js` beruhen auf den gemeinsamen 4M3-Bausteinen; die Galerie verwendet dieselben Dialogregeln und Darstellungs-Einstellungen. Arbeitsregeln stehen in [AGENTS.md](AGENTS.md).

Nur ausdrücklich freigegebene Motive veröffentlichen. Die Originale nicht neu zeichnen oder verändern. Eine Freigabe zur Veröffentlichung ist keine pauschale Lizenz zur Weiterverwendung.
