# Sticker4M3 für Android

Ab Android 9. Die App hat kein Konto und keine Werbung. Andy Top 30 ist als Startpaket enthalten. Der Katalog wird erst bei „Nach neuen Paketen suchen“ von GitHub Pages abgerufen. Ein Download ist ein separater Schritt; WhatsApp verlangt danach pro Paket eine Bestätigung.

## Ein neues Paket anbieten

1. Freigegebenes `.wastickers`-Archiv unter `stickers/whatsapp/packs/` ablegen (oder im Pages-Build dort erzeugen). Enthalten: `cover.png`, `title.txt`, `author.txt` und 3–30 animierte WebPs. Keine Unterordner im Archiv.
2. In [packs.json](packs.json) ergänzen. Ein Beispiel:

   ```json
   {
     "id": "neue-reaktionen",
     "name": "Neue Reaktionen",
     "version": 1,
     "archive": "packs/neue-reaktionen.wastickers",
     "stickers": [
       {"file": "hallo.webp", "emoji": "👋", "title": "Hallo"},
       {"file": "herz.webp", "emoji": "❤️", "title": "Ein Herz"},
       {"file": "feier.webp", "emoji": "🎉", "title": "Feiern"}
     ]
   }
   ```

3. Über den üblichen Pull Request veröffentlichen. Pages erzeugt `stickers/whatsapp/app/catalog-v1.json` mit SHA-256 und Größe. Die Dateien werden nicht doppelt gespeichert. Neue Pakete erscheinen beim nächsten manuellen Abruf in der App; ein App-Update ist dafür nicht nötig.

Für eine neue Ausgabe desselben Pakets die **ID beibehalten und die ganzzahlige Version erhöhen**. ZIP-Datei und Stickerliste im gleichen Commit ändern. Android akzeptiert nur den eigenen HTTPS-Host und dessen WhatsApp-Verzeichnis, keine Weiterleitungen, und prüft das Archiv, bevor es gespeichert wird. Downloadfehler lassen die bisherige Version unverändert. Ein entfernter Katalogeintrag löscht keine Geräteinhalte. „Aus Sticker4M3 entfernen“ räumt ein heruntergeladenes Paket lokal auf; falls nötig separat in WhatsApp entfernen.

Grenzen: bis zu 10 Pakete einschließlich Startpaket, 3–30 animierte WebPs je Paket, 512 × 512 Pixel und höchstens 500.000 Byte pro Sticker. Standbild für das Tray: PNG, 96 × 96 Pixel, höchstens 50.000 Byte. Animationen bis 10 Sekunden mit mindestens 8 ms pro Bild. Siehe [WhatsApp-Referenz](https://github.com/WhatsApp/stickers/blob/main/Android/README.md).

## APK bauen und prüfen

`build-beta.sh` kompiliert den Java-Quellcode mit ECJ und Android SDK 35, ohne Gradle oder Laufzeitabhängigkeiten. Bereitstellen: `ANDROID_PLATFORM` (mit android.jar), `ANDROID_BUILD_TOOLS` (aapt2, d8, zipalign, apksigner), `ECJ_JAR`, `ANDROID_SIGNING_KEY` und `ANDROID_SIGNING_PASSWORD_FILE`. Die Signatur niemals im Repository speichern.

`STICKER_ASSETS` zeigt auf einen Ordner mit `andy-top-30/`: die 30 WebPs und `cover.png` aus dem Top-30-Archiv sowie dessen separate `catalog.json` (Dateinamen müssen übereinstimmen; `title.txt` und `author.txt` gehören nicht in die APK). Bei einem Update Paket-ID und Signier-Zertifikat beibehalten und `versionCode` erhöhen. Danach signierte APK, Prüfsumme, Website und Versionspfad gemeinsam aktualisieren. Auf Android zuerst das Update von der vorherigen Version, dann Suche, Download eines neuen Pakets und Import in WhatsApp prüfen.
