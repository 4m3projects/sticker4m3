# Sticker4M3 pflegen

- Wende den [4M3-Projektstandard](https://github.com/4m3projects/4m3projects.github.io/blob/main/docs/4m3-projektstandard.md) an, insbesondere Hilfe, Dialoge, kleine Bildschirme und Vorschaubilder beim Teilen.
- Die vollständige Website und alle 68 Originalmotive gehören in dieses Repository. Veröffentlichung erfolgt auf der eigenen GitHub-Pages-Projektseite aus `main` über `.github/workflows/pages.yml`. Die Hauptseite enthält nur einen Einstieg bzw. eine Weiterleitung; keine zweite Galerie pflegen.
- Originale unter `stickers/andy/animated/` unverändert lassen. Prüfsummen, Nummern, Emoji-Zuordnung und Titel in `catalog.json` erhalten. Vorschaubilder sind technische Ableitungen; keine neuen Posen zeichnen oder Platzhalter einsetzen.
- Alle 68 Karten und Downloadlinks bleiben ohne JavaScript im HTML. Animationen erst nach bewusstem Abspielen laden und jederzeit stoppen können. Suche, Kategorien und Nachladen dürfen keine Originale verändern.
- Hilfe in `help-topics.json` und sichtbare Beschriftungen gemeinsam pflegen. Hilfetexte erst beim Öffnen laden. `shared/` enthält die lokalen gemeinsamen 4M3-Bausteine. Modale Dialoge benötigen festen Kopf mit ×, scrollenden Inhalt, Escape und Fokus-Rückgabe.
- Auf einem Branch prüfen und im Pull Request dokumentieren: `node tools/check-gallery.mjs`, JavaScript-Syntax, Suche, Kategorien, Nachladen, Abspielen/Stoppen, PNG-Download und Hilfe. Browser-Simulation bei 320×480, 480×320, 390×844 und Desktop als Simulation benennen.
- Nach Veröffentlichung die eigene öffentliche Projektseite, Bilder und Downloadlinks sowie Projekte → Sticker auf der Hauptseite prüfen. README und Veröffentlichungsweg aktuell halten.

## Pakete für die Android-App pflegen

- Neue oder geänderte animierte Pakete in `android/packs.json` eintragen. Das verknüpfte `.wastickers`-Archiv muss in der Pages-Ausgabe liegen. Version bei Inhaltsänderungen erhöhen; ID beibehalten. Prüfsummen, Dateigrößen und Katalog werden automatisch erzeugt.
- Technische Regeln und ein Beispiel stehen in `android/README.md`. Android-Updates behalten Paket-ID, Provider-Adresse und Signatur. Keine Signierschlüssel, Zugangsdaten oder privaten Testdaten ins Repository aufnehmen.
- Vor der Freigabe den Katalog und alle Paketlinks sowie bei APK-Updates die signierte Datei prüfen. Ein erfolgreicher statischer Check ist kein WhatsApp-Handytest.

## Neue animierte Sticker erstellen

Diese Regeln gelten für **neue** Motive. Die vorhandenen 68 Andy-Originale bleiben unverändert. Andy ist eine Vorlage für Motivwahl, Lesbarkeit und Wiedererkennung, nicht für das Kopieren seiner Posen auf andere Figuren.

1. **Eine erkennbare Aktion pro Motiv.** Bewegungsablauf in Ausgangs-, Haupt- und Endpose planen. Beim Winken hebt Cat die Pfote, winkt und senkt sie wieder. Für flüssige Übergänge die Bewegung leicht anlaufen und ausklingen lassen. Klar gezeichnete Zwischenposen oder einzeln animierte Ebenen verwenden; nicht das ganze Standbild ziehen, dehnen oder verwackeln.
2. **An Gelenken animieren und Überdeckungen mitzeichnen.** Pfote und Ärmel müssen in jeder Pose verbunden bleiben. Gelenkdrehpunkte an Handgelenk und Ellenbogen setzen; wenn die Trennung am Bündchen sichtbar wird, Pfote und Ärmel als durchgehende Ebene bewegen. Hinter der beweglichen Ebene die verdeckte Schulter vollständig zeichnen. Am unteren Ärmel auf abstehende helle Fragmente, Löcher, doppelte Konturen und abgeschnittene Stoffkanten achten. Den inneren Übergang zum Hoodie weich überlappen lassen, die äußere Silhouette aber klar halten.
3. **Mimik und Nebenbewegungen einzeln dosieren.** Augenlider, Mund und Schwanz getrennt animieren. Für ein natürliches Blinzeln die Lider rasch schließen und etwas langsamer wieder öffnen. Ein kurzer Wechsel der Mundform und ein leicht zeitversetztes Schwanzpendeln können eine Geste ergänzen, ohne von ihr abzulenken. Bei gesprochenen Videofassungen Mundformen an den tatsächlichen Ton koppeln; für lautlose Sticker genügt passende Mimik.
4. **Master und Signal-Export trennen.** Zuerst eine hochwertige transparente Masterfassung mit ausreichend Rand und flüssiger Bildfolge anlegen (z. B. 768 × 768 Pixel, ungefähr 24 Bilder/s als Arbeitsformat). Die kurze Schleife ohne sichtbaren Sprung prüfen. Signal erst bei Bedarf separat nach den dann gültigen Upload-Anforderungen exportieren; nie den Master überschreiben.
5. **Vor der Freigabe prüfen und privat zeigen.** Auf hellem und dunklem Grund bei Stickergröße sowie groß ansehen. Die kritischen Gelenk- und Stoffkanten bei halb gehobenem Arm und an den Umkehrpunkten auch bildweise prüfen; außerdem Mimik, Transparenz und Schleifenschluss kontrollieren. Jens zur Abstimmung zunächst einzelne Motive als GIF zeigen, nicht als Sammelvideo. Bis zur ausdrücklichen Freigabe keine neuen Grafiken, Animationen oder Vorschauen ins Repository aufnehmen und kein Signal-Paket veröffentlichen.
