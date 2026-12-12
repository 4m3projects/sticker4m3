# Andy: flüssigere Vorschauen für Webseiten

Diese vier transparenten WebP-Schleifen sind kleine Browser-Ableitungen für Hamsterheim. Bewusst andere URLs als die Originale in `stickers/andy/animated/`: Die Galerie, die 68 Originale und die Pakete für Signal und WhatsApp bleiben unverändert.

| Datei | Motiv | Quellbilder → Webbilder | Schleife |
| --- | --- | ---: | ---: |
| `andy-06.webp` | Begrüßung | 9 → 45 | 2,30 s |
| `andy-49.webp` | Einkauf | 6 → 42 | 1,92 s |
| `andy-12.webp` | Ablehnung | 9 → 54 | 2,40 s |
| `andy-04.webp` | Nachdenken | 9 → 54 | 2,50 s |

256 × 256 Pixel, 19–24 Bilder pro Sekunde, zusammen etwa 1,08 MB. Die Web-App lädt nur das gerade benötigte Motiv. Bewegungsreduktion und das Standbild bei Ladefehlern bleiben Aufgabe der einbindenden Seite.

Der Build behält die Originalposen und die Schleifenlänge bei. Wie bei einem Zwischenbild wird lokale Bewegung in beide zeitlichen Richtungen geschätzt, statt nur das ganze Standbild zu verschieben. Farbübergänge laufen mit korrekter Transparenz.

Neu erzeugen (Pillow, NumPy, SciPy, opencv-python-headless nötig):

```sh
python tools/build-andy-web.py stickers/andy/animated stickers/andy/web
```

Danach Transparenz, Bilddauer, Ladegröße und die Übergänge im Browser in heller und dunkler Umgebung prüfen.
