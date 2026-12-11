# Sticker4M3

Hier sammeln wir freigegebene Sticker mit Figuren und Motiven aus der 4M3-Welt. Den Anfang macht Andy, unser virtueller Hamster.

## Öffentliche Stickerseite

[Sticker ansehen und herunterladen](https://4m3projects.github.io/infos/projekte/sticker/)

Auf der [4M3-Hauptseite](https://4m3projects.github.io/) findest du die Sammlung unter **Projekte → Sticker**. Die Galerie bietet eine große Vorschau, Schachbrett-, helle und dunkle Vorschauhintergründe sowie einen direkten PNG-Download. Oben rechts öffnet **?** die Hilfe.

## Erster Sticker: Andy

### Andy – ein fröhliches Hallo

[Transparente PNG herunterladen](stickers/andy/andy-01.png)

**Bildbeschreibung:** Andy, ein grau-brauner Hamster mit großen dunklen Augen, rosa Ohren und heller Brust, sitzt frontal und lächelt mit geöffnetem Mund. Die Vorderpfoten liegen vor seinem runden Körper. Der Hintergrund ist transparent.

**Datei:** `stickers/andy/andy-01.png` · statische PNG mit Alphakanal · 512 × 512 Pixel.

![Andy sitzt frontal, lächelt und hält seine Vorderpfoten vor dem Körper.](stickers/andy/andy-01.png)

## Aufbau und Veröffentlichung

Die Galerie liegt in `index.html`, `styles.css` und `script.js`. Die Bilder bleiben unter `stickers/`. Navigation, Darstellung, Teilen und Hilfe verwenden die gemeinsamen Dateien `/site.css`, `/site.js` und `/help-topics.json` der Hauptseite.

Veröffentlicht wird über das bestehende GitHub Pages der [Hauptseite](https://github.com/4m3projects/4m3projects.github.io): Die Dateien dieses Repositories werden unter `infos/projekte/sticker/` übernommen. Der Einstieg liegt in `infos/projekte/index.html`; Hilfethema und Hilfe-Direktlink stehen in `help-topics.json` und `infos/projekte/hilfe/index.html`. Änderungen in beiden Repositories zusammen pflegen und die öffentliche URL nach dem Pages-Build prüfen. Für diese Fassung ist kein eigenes Pages-Setup dieses Repositories erforderlich.

## Lokale Vorschau und Prüfungen

Für die vollständige Vorschau die Dateien der Galerie in einem Checkout der Hauptseite unter `infos/projekte/sticker/` ablegen. Im Hauptseiten-Checkout `python -m http.server 8000` starten und `http://localhost:8000/infos/projekte/sticker/` öffnen. So stehen die gemeinsamen Dateien und Navigation ebenfalls bereit.

Geprüft: Projekte → Sticker, PNG-Download, alle Vorschauhintergründe, Hell- und Dunkelmodus, Hilfe mit Escape und Fokus-Rückgabe, Scrollen im Hilfedialog sowie simuliert nicht ladbarer Hilfetext. Die Ansichten 320 × 480, 480 × 320, 390 × 844 und 1280 × 800 CSS-Pixel wurden im Desktop-Browser simuliert. Die unveränderte Original-PNG ist transparent und hat auf allen Seiten freien Rand. JavaScript-Syntax, statische Links und Open-Graph-Metadaten wurden geprüft. Vorschau und Download bleiben als normale HTML-Inhalte auch ohne JavaScript erreichbar.

## Weitere Sticker

Pro Figur ein Ordner unter `stickers/`; weitere Motive von Andy heißen beispielsweise `andy-02.png` und `andy-03.png`. Dateinamen bleiben klein geschrieben und ohne Leerzeichen. In dieses öffentliche Repository kommen nur ausdrücklich für die Veröffentlichung freigegebene Dateien. Eine Freigabe zur Veröffentlichung ist keine pauschale Lizenz zur Weiterverwendung.
