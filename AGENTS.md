# Sticker4M3 pflegen

- Wende den [4M3-Projektstandard](https://github.com/4m3projects/4m3projects.github.io/blob/main/docs/4m3-projektstandard.md) an, insbesondere Hilfe, Dialoge, kleine Bildschirme und Vorschaubilder beim Teilen.
- Die vollständige Website und alle 68 Originalmotive gehören in dieses Repository. Veröffentlichung erfolgt auf der eigenen GitHub-Pages-Projektseite aus `main` über `.github/workflows/pages.yml`. Die Hauptseite enthält nur einen Einstieg bzw. eine Weiterleitung; keine zweite Galerie pflegen.
- Originale unter `stickers/andy/animated/` unverändert lassen. Prüfsummen, Nummern, Emoji-Zuordnung und Titel in `catalog.json` erhalten. Vorschaubilder sind technische Ableitungen; keine neuen Posen zeichnen oder Platzhalter einsetzen.
- Alle 68 Karten und Downloadlinks bleiben ohne JavaScript im HTML. Animationen erst nach bewusstem Abspielen laden und jederzeit stoppen können. Suche, Kategorien und Nachladen dürfen keine Originale verändern.
- Hilfe in `help-topics.json` und sichtbare Beschriftungen gemeinsam pflegen. Hilfetexte erst beim Öffnen laden. `shared/` enthält die lokalen gemeinsamen 4M3-Bausteine. Modale Dialoge benötigen festen Kopf mit ×, scrollenden Inhalt, Escape und Fokus-Rückgabe.
- Auf einem Branch prüfen und im Pull Request dokumentieren: `node tools/check-gallery.mjs`, JavaScript-Syntax, Suche, Kategorien, Nachladen, Abspielen/Stoppen, PNG-Download und Hilfe. Browser-Simulation bei 320×480, 480×320, 390×844 und Desktop als Simulation benennen.
- Nach Veröffentlichung die eigene öffentliche Projektseite, Bilder und Downloadlinks sowie Projekte → Sticker auf der Hauptseite prüfen. README und Veröffentlichungsweg aktuell halten.
