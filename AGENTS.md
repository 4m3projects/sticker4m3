# Sticker4M3 pflegen

- Halte die [gemeinsamen 4M3-Projektregeln](https://github.com/4m3projects/4m3projects.github.io/blob/main/docs/4m3-projektstandard.md) ein, insbesondere Hilfe, Dialoge und Vorschauen beim Teilen.
- `stickers/` enthält ausdrücklich zur Veröffentlichung freigegebene Originalmotive. Andy nicht neu zeichnen, durch Platzhalter ersetzen oder ohne Auftrag verändern. Transparenz und freie Bildränder erhalten.
- `index.html`, `styles.css` und `script.js` bilden die Galerie. Die Hauptseite veröffentlicht dieselben Dateien unter `infos/projekte/sticker/`. Bei Änderungen beide Repositories gemeinsam pflegen; keine getrennte Galerie oder zusätzliche Anmeldung einführen.
- Die gemeinsamen Bausteine für Navigation, Themen und Dialoge kommen aus dem Hauptseiten-Repository. Das Hilfethema `stickers` liegt dort in `help-topics.json`; die Routen-Zuordnung steht in `site.js`. Den Direkteinstieg `?hilfe=1` erhalten. Hilfetexte erst beim Öffnen laden.
- Tests auf einem Branch und im Pull Request dokumentieren. Projekte → Sticker, PNG-Download, Vorschauhintergründe, Hilfe mit × und Escape sowie Fokus-Rückgabe prüfen. Bei sichtbaren Änderungen 320×480, 480×320, 390×844 und Desktop testen; Browser-Simulation als solche benennen.
- Nach Veröffentlichung die öffentliche Galerie, PNG, Open-Graph-Vorschau und den Einstieg der Hauptseite prüfen. Veröffentlichungsweg und Ergebnisse in der README aktuell halten.
