# Modellprüfung vom 12. Dezember 2026

## Optimierte Modelle

Der [anschließende Vergleich](optimized-models-20261212.json) dokumentiert
die ausgelieferte Optimierung. Die neun Tiere haben zusammen 499 verdeckte
Flächen weniger. Darin enthalten sind elf vollständig verdeckte Würfel.
Die Spalten in der Tabelle unten beschreiben den Ausgangsstand. In den
aktuellen BBModels sind 433 weitere Innenflächen über eine leere
Texturreferenz deaktiviert. `model_budget.py` zählt sie als `disabled_faces`.
Die Geometrie der acht Nester, alle Texturen und die Animationsschlüssel
bleiben unverändert. Das Java-Paket nutzt weiterhin beide Spielermodule.

## Paketstand vor der Geometrieoptimierung

Im [Wiederholungstest](packages-20261212.json) mit Paper 26.3 Build 273 und
BetterModel 3.8.0 sank die ZIP-Größe von 1.953.422 auf 1.028.787 Bytes.
Das sind **47,33 % weniger**. Von 4.046 Dateien blieben 1.560. Alle 1.560
entsprechen nach der unten erklärten Umbenennung exakt ihren Gegenstücken.
Beide Varianten zeigten die Herde im Java-Client. Beide meldeten beim
Entfernen neun Passagieraktualisierungen für unbekannte Fahrzeuge. Die
Verringerung betrifft die Paketgröße. Ein Leistungsgewinn ist nicht belegt.
Das neue Standardpaket enthält weiterhin beide optionalen Module.

Die folgenden Werte dokumentieren den früheren Vergleich mit BetterModel
3.6.0. Die Geometrie und die Animationsquellen sind in beiden Läufen gleich.

## Vergleich vor dem Paketupdate

Auf reinen Dino-Servern lohnt sich das
kleinere Java-Paket. Die Variante spart 924.636 Bytes pro Download und lässt
die neun Tiere und acht Nestmodelle vollständig erhalten. Die Verwendung von
Spieleranimationen und Rüstungsmodellen muss für den Zielserver vor einer
Umstellung geklärt sein. Die Standardvariante bleibt auf der bisherigen
Konfiguration. Es gibt keine Messung eines FPS-Gewinns.

## Vergleich zweier realer Java-Paketbauten

Zwei isolierte Paper-26.3-258-Instanzen nutzten Temurin 25.0.5+8, BetterModel
3.6.0 und dieselben 17 BBModels und Plugin-Versionen wie die
[Java-Aufnahmen](java-client-20261212.json). Beide starteten ohne altes
build.zip oder Hash-Cache. In BetterModel blieb `module.model` aktiv. Die
beiden Optionen `module.player-animation` und `module.player-armor` wurden
gemeinsam umgeschaltet. Der Versuch isoliert ihren gemeinsamen Effekt.

| Messwert | A · beide aktiv | B · beide deaktiviert |
| --- | ---: | ---: |
| ZIP in Bytes | 1.956.875 | 1.032.239 |
| Dateien | 4.055 | 1.569 |
| Entpackte Bytes | 4.071.506 | 1.789.968 |
| Würfel der Tiere und Nester | 2.290 | 2.290 |

Beide Builds bestanden `dino-models/verify_java_pack.py`. A stimmt in allen
Dateinamen und entpackten Inhalten mit dem Java-Paket der 36 Aufnahmen überein.
Für diesen Vergleich wurden in B die generierten Pfade `bettermodel/models/b/`
und `bettermodel/items/b/` sowie die JSON-Verweise `bettermodel:b/` auf die
jeweiligen c-Pfade von A abgebildet. Danach stimmten alle 1.569 Dateien
bytegenau mit ihren Gegenstücken überein. Diese Zuordnung gilt nur für die
verglichenen Builds. Beim Wechsel müssen Server, Ressourcen-IDs und Clientpaket
zusammenpassen. Das Löschen von ZIP-Ordnern wäre unsicher.

Kanonische SHA-256 nach `dino-models/pack_fingerprint.py`, unabhängig von
ZIP-Zeitstempeln und vor der Pfadzuordnung im Vergleich

- A `4576f25285356152b47ee9a3e2acba32fe3abf2a5ca7fef0660acdb98a0c07e1`
- B `ee81a38c050c1b715c50ae4f6a89a6b5e50ddc211d6174dad6d3b765a93d8621`

Ein weiterer lokaler Java-26.3-Clientlauf lud B mit der passenden
Serverkonfiguration auf einer Kopie der Nublar-Referenz. Die feststehende
Kamera zeigte die Gallimimus-Herde. Das separate Originalbild im Download
heißt `jurassic-java-variante-b.png` und hat SHA-256
`df3f10d81a42befb1a3711a88ee38cef9cb1fe26a1628e8d7129bfd30b9ab295`.
Bei der Abklingzeit blieben null temporäre Akteure. Beide stationären Läufe
meldeten jeweils neun Passagieraktualisierungen für unbekannte Fahrzeuge.
Die Reduktion löst diese Warnung im Versuch also nicht. Es gab keinen
gesonderten Sichttest aller Arten, Nester oder Spielerausrüstungen mit B.

## Geometrie und Animation aller Arten

Mit `python3 dino-models/model_budget.py` aus dem Repository lassen sich die
Werte aus den BBModels erneut zählen. Jede geprüfte Fläche muss mit allen vier
Ecken mehr als 0,01 Modelleinheiten innerhalb desselben anderen gedrehten
Würfels liegen. Nur direkte Geschwister am selben Knochen zählen. Kontakt an
der Oberfläche und Überdeckung durch andere Knochen genügen nie. Die Spalte
für ganze Würfel zählt Fälle mit sechs eingeschlossenen Flächen, die bereits
in der Flächenzahl enthalten sind.

| Tier | Würfel | Knochen | Verdeckte Flächen | Ganze Würfel | Lineare Kandidaten / Schlüssel | Benutzte Texel von 4.096 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Brachiosaurus | 127 | 10 | 47 | 1 | 14 / 208 | 1.850 |
| Dilophosaurus | 262 | 38 | 75 | 1 | 11 / 251 | 1.888 |
| Gallimimus | 179 | 12 | 26 | 0 | 7 / 229 | 1.426 |
| Mosasaurus | 311 | 16 | 120 | 4 | 0 / 292 | 2.175 |
| Pteranodon | 151 | 12 | 45 | 0 | 6 / 165 | 1.642 |
| Stegosaurus | 193 | 29 | 44 | 2 | 11 / 342 | 2.020 |
| T. rex | 200 | 10 | 61 | 3 | 5 / 121 | 1.722 |
| Triceratops | 168 | 12 | 42 | 0 | 8 / 226 | 2.241 |
| Velociraptor | 171 | 10 | 39 | 0 | 8 / 121 | 1.692 |

Das ergibt 499 von 10.572 Flächen und 11 von 1.762 Würfeln. Mosasaurus ist
der größte Geometriekandidat. Die fünf zusätzlichen Markierungen bleiben
außen vor. Der Gallimimus hat keinen ganz verdeckten Würfel. Seine Silhouette,
der Schnabel und die Beinproportionen bleiben erhalten.

70 von 1.955 Animationsschlüsseln liegen in allen drei Achsen exakt auf einer
Geraden zwischen zwei Nachbarn desselben linearen Kanals. Die Rechnung nutzt
rationale Zeit- und Koordinatenwerte und schließt Endpunkte aus. Nachprüfung
an den Animationsexporten ergab dieselben Kandidaten. Interpolation nach dem
Import, Gangart, Kontaktpunkte, Wachstum, Sitzpositionen und Bewegungsgrenzen
müssen bei jeder Änderung erneut geprüft werden. Die Zahlen beschreiben
Quelldaten. Wie viele Flächen der Client wirklich zeichnet, bleibt offen.

## Acht platzierte Eier

Jede Schale hat 66 Würfel an einem Knochen und zwei Schlüssel für den
Ruhezustand. Kein Würfel erfüllt die Bedingung für vollständige Überdeckung.
Das zentrale Element verdeckt den nativen Block und muss erhalten bleiben.
Mosasaurus hat ein Ei als Gegenstand und kein platzierbares Landnest.

Ein Packversuch berechnet für jede Fläche ein eigenes Rechteck mit einem
Pixel Rand pro Seite. Die Rechtecke werden absteigend nach Höhe und Breite in
die erste passende Reihe einer 256 Pixel breiten Textur gelegt. Im zweiten
Versuch sinkt nur auf der nach innen gerichteten Nordfläche der 64 geneigten
Schalenstücke die Zahl der Abtastintervalle ungefähr um die Hälfte pro Achse.
Außenflächen, Krone und Kern behalten ihre Auflösung.

| Ei | Benutzte Texel | Zeilen ohne Skalierung | Zeilen im Versuch |
| --- | ---: | ---: | ---: |
| Brachiosaurus | 19.386 | 143 | 123 |
| Dilophosaurus | 19.668 | 145 | 125 |
| Gallimimus | 20.040 | 145 | 126 |
| Pteranodon | 20.000 | 145 | 126 |
| Stegosaurus | 19.482 | 142 | 124 |
| T. rex | 19.638 | 144 | 125 |
| Triceratops | 19.386 | 143 | 123 |
| Velociraptor | 19.988 | 145 | 125 |

Somit passen alle acht Belegungen rechnerisch in 256 × 128 statt 256 × 256
Pixel. Für acht RGBA8-Basistexturen wären es 1 statt 2 MiB. Rechteckige
Texturen, Nähte, Mipmaps, die Tönung und viele gleichzeitig sichtbare Nester
sind in beiden Clients zu prüfen. Der Versuch ändert keine ausgelieferten UVs.

## Bedrock und Geräte

Im [geprüften Modellpaket](models-native-20261122.json) mit SHA-256-Präfix
`41687ab7` liegen 17 Entitätsdefinitionen, 34 Geometrien für Basis und Färbung
sowie 36 PNGs. 16 Nesttexturen mit 256 × 256 Pixeln belegen rechnerisch
4.194.304 von 4.521.984 RGBA8-Bytes. Bei gleicher Umstellung beider Varianten
ergäbe sich ein Potenzial von 2 MiB vor Mipmaps. Tatsächlicher Grafikspeicher
und gleichzeitige Sichtbarkeit wurden nicht gemessen. Die 27 kleinen
Sprites im separaten Eierpaket `06b106d2` bedienen neun Gegenstände mit
Kompatibilitätspfaden.

Priorität für den Gerätetest haben getrennte Kalt- und Warmstarts, ein
einzelnes Tier, mehrere Nester und anschließend die Herde bei gleicher Kamera.
Dabei Paketübertragung, Speicher, Bildzeiten und Serverzeit getrennt erfassen.
Der Java-Vergleich erlaubt keine Aussage zur Ursache eines Switch-Absturzes.
