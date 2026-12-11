# Sticker4M3

Hier sammeln wir Sticker mit Figuren und Motiven aus der 4M3-Welt. Den Anfang macht Andy, unser virtueller Hamster. Die Stickerseite zeigt die freigegebenen Motive mit Vorschau und PNG-Download.

## Erster Sticker: Andy

### Andy – ein fröhliches Hallo

[Transparente PNG herunterladen](stickers/andy/andy-01.png)

**Bildbeschreibung:** Andy, ein grau-brauner Hamster mit großen dunklen Augen, rosa Ohren und heller Brust, sitzt frontal und lächelt mit geöffnetem Mund. Die Vorderpfoten liegen vor seinem runden Körper. Der Hintergrund ist transparent.

**Datei:** `stickers/andy/andy-01.png` · PNG mit Alphakanal · 512 × 512 Pixel.

![Andy sitzt frontal, lächelt und hält seine Vorderpfoten vor dem Körper.](stickers/andy/andy-01.png)

## Stickerseite

Die responsive Seite liegt in [index.html](index.html), mit [Stylesheet](styles.css) und [Vorschau-Steuerung](script.js). Sie bindet das freigegebene Andy-Motiv direkt ein und bietet einen PNG-Download sowie Schachbrett-, helle und dunkle Vorschauhintergründe. Alle Funktionen zum Ansehen und Herunterladen funktionieren ohne externe Dienste; JavaScript ergänzt nur den Hintergrundwechsel.

Für die Veröffentlichung in **Settings → Pages** die Quelle **Deploy from a branch**, den Branch **main** und den Ordner **/(root)** wählen und speichern. Die Adresse lautet nach der Aktivierung: [Sticker4M3](https://4m3projects.github.io/sticker4m3/).

Für eine lokale Vorschau im Repository `python -m http.server 8000` starten und `http://localhost:8000` öffnen.

## Weitere Sticker

Pro Figur ein Ordner unter `stickers/`; weitere Motive von Andy heißen beispielsweise `andy-02.png` und `andy-03.png`. Dateinamen bleiben klein geschrieben und ohne Leerzeichen. In dieses öffentliche Repository kommen nur ausdrücklich für die Veröffentlichung freigegebene Dateien. Eine Freigabe zur Veröffentlichung ist keine pauschale Lizenz zur Weiterverwendung.
