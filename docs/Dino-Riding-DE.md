# Deinen Dino reiten

[English](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Dino-Riding) · [Spieleranleitung](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Playing-DE)

ArkDinos 1.2.3 verwendet BetterModel 3.9.0 für neun Dino-Modelle einschließlich Gallimimus. Das Weltarchiv allein enthält weder dieses Update noch die Ressourcenpakete. Der Crossplay-Prototyp benötigt weiterhin eine Prüfung von Darstellung und Steuerung auf den tatsächlich verwendeten Bedrock-/Konsolengeräten.

Außerhalb der Prototypwelten zähmst du eines der besonderen Habitat-Tiere im Survival mit einem Fackelblumensamen. Für Prototypwelten gelten die Futterregeln unten. Innerhalb der eingerichteten Survival-Welten darf zunächst nur der Besitzer reiten; er kann in einer Prototypwelt die Reitfreigabe für alle aktivieren. Ziele beim Zähmen oder Aufsteigen auf den Rumpf; lange Schwänze und Flügel sind dekorativ.

1. Nimm nichts in die Haupthand und benutze/interagiere mit deinem eigenen oder öffentlich freigegebenen unbesetzten erwachsenen Dino.
2. Lenke mit der normalen Bewegungssteuerung; Sprinten erhöht das Tempo.
3. Steige mit Schleichen beziehungsweise der Absteigen-Taste ab. Zu Fuß öffnet **Schleichen + Interagieren** mit leerer Hand in einer eingerichteten Dino-Welt ein Menü: **Folgen**, **Bleiben**, **Freilauf**, **Reiten: nur Besitzer/öffentlich** und separat **Freilassen** mit Bestätigung. Freilauf behält Besitzer und Verteidigung. Freigelassene erwachsene Tiere bleiben ihrem letzten früheren Besitzer gegenüber friedlich. Außerhalb der Prototypwelten bleibt der bisherige Bleiben/Folgen-Wechsel erhalten.

Ein Sattel oder eine zusätzliche Client-Mod ist nicht nötig. Öffentliche Reiter erhalten keine Rechte zum Benennen, Füttern, Anleinen, Umschalten des Verhaltens oder Freilassen. Der Besitzer kann die Freigabe auch während eines Ritts widerrufen; der Gast steigt dann ab. Die Freigabe bleibt nach Neustarts erhalten, ältere Tiere bleiben zunächst privat. Wilde Dinos und Spieler im Kreativmodus sind ausgeschlossen. Während des Reitens pausiert das Folgen; die gespeicherte Bleiben-/Folgen-Einstellung bleibt nach dem Absteigen erhalten.

## Zu zweit reiten

Erwachsene **T-Rex, Triceratops, Stegosaurus und Brachiosaurus** haben in einer eingerichteten Dino-Welt einen zweiten Platz. Der Besitzer aktiviert dafür **Reiten: öffentlich**. Sobald der erste Spieler aufsitzt, kann der zweite mit leerer Haupthand denselben Dino benutzen. Beide müssen im erlaubten Survival-Modus sein. Kleine Arten, Pteranodon und Jungtiere bekommen keinen zweiten Sitz; Mosasaurus bleibt unreitbar.

Der vordere Reiter lenkt und befiehlt die Dino-Angriffe. Der Mitfahrer sitzt dahinter, kann unabhängig umherschauen und mit Schleichen alleine absteigen. Steigt der Fahrer ab oder verliert seine Berechtigung, endet der ganze Ritt; der Mitfahrer übernimmt nicht automatisch. Wird die öffentliche Freigabe entzogen, bleibt ein Besitzer auf dem Fahrersitz sitzen, ein öffentlicher Fahrer muss dagegen mit seinem Mitfahrer absteigen. Schwimmen berücksichtigt den Kopfraum beider Spieler. Eine Wand im Schwenkbereich des hinteren Sitzes kann auch das Drehen verhindern.

Diese erste Umsetzung benötigt Paper 26.3. Das sichtbare Zusammenspiel beider Sitze mit Java-, Bedrock- und Konsolenclients ist weiterhin vor der Live-Freigabe abzunehmen.

## Pteranodon fliegen

Springen hebt ab und gewinnt Höhe, auch aus dem Wasser. Halte Springen gedrückt, bis das Tier das Wasser verlassen hat; lässt du unter Wasser los, schwimmt es wieder. Bewegung lenkt relativ zur Blickrichtung; beim Vorwärtsflug nach unten schauen leitet den Sinkflug ein. Lasse Bewegung und Springen in der Luft zum Schweben los. Sinke zum Landen auf eine freie Bodenfläche. Der Flug endet spätestens 48 Blöcke über dem Start und unter der Weltdecke. Lande möglichst vor dem Absteigen: Beim Absprung in der Luft sinkt das Tier kontrolliert und der Reiter erhält kurzzeitig langsamen Fall. Die sieben anderen reitbaren Arten bleiben Bodenreittiere.

Ein erwachsener gezähmter Pteranodon in **Folgen** begleitet seinen Besitzer auf einem anderen eigenen fliegenden Pteranodon, auch wenn er selbst im Wasser beginnt. Zuerst steigt er mit angelegten Flügeln auf, bis genügend Flugraum vorhanden ist. Ist der Besitzer am Ufer, kann ein nasses erwachsenes Tier in Folgen stattdessen zu einem geprüften trockenen Landeplatz in seiner Nähe fliegen. Der Besitzer muss im Survival, in derselben Welt und höchstens 48 Blöcke entfernt sein; der Weg muss frei und geladen sein. Bleiben, Jungtiere und am Boden gehaltene Tiere behalten normale Wasserauftriebshilfe ohne automatischen Start.

Dinos bleiben in ihrer Welt, laden keine entfernten Chunks und teleportieren sich nicht zu dir. Die acht Land-/Flugarten schwimmen zur freien Wasseroberfläche, mit und ohne Reiter und auch in Bleiben. Tiefe, überdeckte oder blockierte Gewässer können weiter gefährlich sein; es gibt keine pauschale Immunität gegen Ertrinken, Stürze oder Lava. Meide enge Durchgänge und gefährliches Gelände. Endet die Steuerung beim Verlassen von Survival oder der Welt, kehre normal zurück und interagiere erneut.

Java und Bedrock verwenden ihre normale Bewegungs-/Absteigen-Steuerung. Bedrock-/Konsoleneingaben und Sitzdarstellung benötigen noch eine Abnahme auf einem echten Gerät; Server- und automatisierte Java-Client-Prüfungen belegen kein Konsolenverhalten.

Beide Editionen benötigen die Server-Ressourcenpakete. Automatische Prüfungen decken die ursprünglichen acht Engine-Exporte, native Flugeingaben/Abbrüche sowie Geysers Fahrerreihenfolge und Interaktions-IDs ab. Echte Chunk-/Weltentladung nach dem Verlassen durch beide Reiter und Abfragen an ungeladenen Grenzen sind geprüft. Umfang und Grenzen der sichtbaren Java-Abnahme sowie die weiterhin erforderliche Bedrock-/Konsolenabnahme stehen im [Prüfbericht vom November 2026](Dinosaur-Final-Verification-2026-11-10.md). Nachgebildete Paketbestätigungen belegen kein Rendern.

## Zähmen, Eier und Kämpfen in Prototypwelten

T-Rex braucht zwölf Fütterungen mit rohem Fleisch, jeweils zwanzig Sekunden auseinander, dann einen Knochen. Zwischen erstem und zwölftem Füttern liegen mindestens drei Minuten vierzig Sekunden. Velociraptor und Dilophosaurus brauchen weiterhin fünf Fleischfütterungen, jeweils zehn Sekunden auseinander, dann einen Knochen. Pteranodon braucht fünf Fütterungen mit rohem Fisch, ebenfalls zehn Sekunden auseinander, dann Seegras. Brachiosaurus, Triceratops und Stegosaurus brauchen acht Fütterungen mit Weizen, Farn oder Löwenzahn in beliebiger Mischung, jeweils fünfzehn Sekunden auseinander, dann einen Fackelblumensamen. Gallimimus braucht fünf Fütterungen mit denselben Pflanzen im Abstand von zehn Sekunden, dann einen Fackelblumensamen. Falsches Futter und zu frühe Klicks verbrauchen nichts. Der sichtbare Fortschritt bleibt nach der letzten Fütterung fünf Minuten für dich reserviert. T-Rex, Velociraptor und Dilophosaurus greifen während aller Fütterungen weiter an; erst der abschließende Knochen zähmt sie. Füttern gewährt keine Angriffspause.

Füttere zwei eigene erwachsene Tiere derselben Art innerhalb von sechs Blöcken. Bei erfolgreicher Paarung erhältst du ein beschriftetes Ei im Inventar; bei vollem Inventar fällt es neben dir herunter. Danach haben die Eltern fünf Minuten Pause. Öffne in der Kreativwelt das normale Inventar unter **Spawn-Eier** oder suche nach **Dino-Ei** und wähle das gewünschte Ei aus. Dafür brauchst du keinen Befehl und keine Client-Mod. Die gewählte Stückzahl wird zu echten Eiern in deinem Besitz. Ein übertragenes Ei behält seinen ursprünglichen Besitzer. Jede Art besitzt ein eigenes Inventarbild. Die acht ausbrütbaren Arten haben zusätzlich verschiedene platzierte Eierschalenmodelle über dem unveränderten Schnüffler-Eiblock.

Das Ressourcenpaket ersetzt dafür diese neun Vanilla-Eier. Nimm das aktualisierte Serverpaket an, damit Namen und Bilder angezeigt werden. Außerhalb des Kreativmodus einer eingerichteten Dino-Welt bleibt ihre serverseitige Vanilla-Funktion erhalten. `/dinoeier` bleibt als bisheriges Auswahlmenü verfügbar.

| Ersetztes Vanilla-Ei | Dino-Ei |
| --- | --- |
| Fledermaus | T-Rex |
| Endermilbe | Triceratops |
| Silberfischchen | Stegosaurus |
| Plagegeist | Brachiosaurus |
| Phantom | Velociraptor |
| Schreiter | Pteranodon |
| Kaulquappe | Dilophosaurus |
| Händlerlama | Mosasaurus |
| Gürteltier | Gallimimus |

Platziere das Ei auf einer Fläche, auf der du Blöcke setzen darfst. In jeder Dino-Welt gelten zwanzig Minuten Brutzeit und anschließend fünfzehn Minuten Wachstum. Ein blockierter Schlupf wartet auf Platz. Jungtiere beginnen klein. Triceratops-Hörner, Stego-Platten und Schwanzstacheln, Ptera-Kamm sowie Dilo-Kämme und Kragen haben drei Entwicklungsstufen: Schlüpfling, Jungtier ab der halben Wachstumszeit und erwachsenes Tier. Wachstumsfutter beschleunigt auch diese Entwicklung. Passendes Futter verkürzt das Wachstum um eine Minute pro Fütterung, frühestens alle dreißig Sekunden. Jungtiere können folgen und frei umherlaufen. Erst Erwachsene können geritten oder freigelassen werden, kämpfen und sich paaren. Geschlüpfte Tiere übernehmen bereits den Besitzer des Eis und beginnen im Modus Bleiben; sie müssen nicht erneut gezähmt werden. Ein im Survival abgebautes Ei lässt sich erneut setzen; seine Brutzeit beginnt dann neu. Explosionen zerstören es.

Gallimimus zieht in Herden umher. Die sieben ursprünglichen wilden Land- und Flugarten streifen auf erreichbarem Gelände in geladenen Gebieten umher. Wilde T-Rex, Raptoren und Dilos greifen zusätzlich Survival-Spieler an. Eigene erwachsene Dinos verteidigen dich und sich selbst und greifen dein angegriffenes Ziel an. Beim Reiten spielt die Angriffstaste die artspezifische Bewegung auch bei Fehlschlägen; Schaden erhält nur ein anvisiertes, sichtbares Ziel in Reichweite. Der Dilo beißt und kratzt und spuckt auf entfernte Ziele schwarzen Schleim, der kurz blendet und verlangsamt. Die anderen Arten beißen, stoßen mit Hörnern oder Schnabel, schlagen mit dem Schwanz oder stampfen. **Bleiben** beendet eigenständige Kämpfe sofort. Der berechtigte Fahrer kann beim Reiten weiterhin einen Angriff befehlen; nach dem Absteigen bleibt Bleiben erhalten. Der T-Rex verursacht zehn Lebenspunkte (fünf Herzen auf Normal vor Rüstung und anderen Schutzmechanismen). Besitzer, Reiter, gezähmte Haustiere und Kreativ-/Zuschauerspieler sind geschützt; gegen andere Spieler gelten die PvP- und Schutzregeln des Servers.

## Wilder Mosasaurus

Der Mosasaurus lebt in großen Gewässern. Er bleibt wild: kein Zähmen, Reiten, Anleinen oder Paaren. Im Kreativ-Eiermenü gibt es ein eigenes Ei, das in einer eingerichteten Dino-Welt bei Benutzung in tiefem freiem Wasser einen wilden Mosasaurus erzeugt, sofern dort normales Platzieren erlaubt ist. Er schwimmt, beißt und springt gelegentlich über die Oberfläche, wenn für seinen ganzen Körper freier Raum und eine sichere Landung im Wasser vorhanden sind; nur Survival-Spieler im Wasser sind mögliche Ziele. Seine Größe ist bewusst an die Filmwirkung angelehnt.

## Weltbegegnungen und Größen

Die Prototypwelten erhalten natürliche Begegnungen in bereits geladenem Oberweltgelände, ohne Bindung an alte Habitate. Die Artenauswahl berücksichtigt das Biom; Mosasaurus benötigt tiefes freies Ozeanwasser. Standardgrenzen sind acht wilde Tiere pro aktivem Survival-Spieler, höchstens 64 pro Welt und sechs in einer Umgebung von 96 Blöcken. Alle zehn Sekunden werden höchstens zwei Tiere je Welt erzeugt, mit maximal sechzehn Platzierungsversuchen. Schutzregionen und Claims werden bei der Platzierung berücksichtigt; keine Chunks werden dafür geladen.

Natürlich entstandene wilde Tiere werden nicht dauerhaft gespeichert. Entfernte, unbenannte Tiere verschwinden nach einer Minute ohne nahen Survival-Spieler; entladene natürliche Begegnungen sind ebenfalls vorübergehend. Zähmen, Benennen oder Anleinen macht das Tier dauerhaft. Eier, bestehende gezähmte Tiere und alte benannte Habitat-Tiere werden dadurch nicht ersetzt. `wild-spawning.enabled: false` deaktiviert die neue Population. Der Generator baut neue Lichtungen ohne Umzäunung; vorhandene Weltbauten bleiben erhalten.

Die adulten Modellfaktoren steigen für Rex auf 2,1, Triceratops auf 1,45, Stegosaurus auf 1,55, Brachiosaurus auf 2,15 und Dilo auf 1,15. Raptor, Ptera und Mosa behalten ihre bisherige Größe. Der Rex ist dadurch ungefähr zwölf Blöcke lang, Brachiosaurus ungefähr 12,5 Blöcke hoch. Sichtbares Modell, Rücken-/Sitzhöhe und Wachstum verwenden dieselben Faktoren; für Schlupf und neue Platzierungen wird zusätzlicher Platz geprüft. Lange Schwänze und Flügel bleiben teilweise dekorativ, der native Kollisionskörper bildet nicht jeden Modellteil ab. Die Größen sind Spielproportionen.

## Einrichtung für Betreiber

Ein neues Setup mit Modul `dino` installiert den festgelegten BetterModel-/Geyser-Bridge-Stack und alle neun Modelle. Setze mit `scripts/setup.py --portal-url https://mc.example.org/` deine erreichbare Hauptadresse: Java lädt dort `/resources/dinos.zip`. Der Standardwert `localhost` ist nur für lokale Tests gedacht. Behalte das standardmäßige Compose-Profil `admin` bei oder hoste `data/plugins/BetterModel/build.zip` selbst und setze Papers `resource-pack`-Adresse. Bedrock erhält sein erzeugtes Paket über Geyser. Ändert sich die Portaladresse später, passe auch Papers Paketadresse an.

`prototype-worlds` begrenzt Modelle, Flug, anspruchsvolleres Zähmen, Eier, Wachstum und Kampf auf die ausgewählten Welten. Die vorhandenen Habitat-Tags verteilen weiterhin vier Tiere je ursprünglicher Art, ohne native Tiere, UUIDs, Besitzer oder Bleiben-Zustände zu ersetzen. Dilophosaurus hat eine eigene gespeicherte Artkennung und eigene Eier. Ohne `prototype-worlds` gilt die konfigurierte Liste `survival-worlds` als Standard. Fallen optionale Modellkomponenten aus, bleibt natives Gameplay verfügbar. Bestehende Installationen werden getrennt vom neuen Setup in einem geplanten Wartungsfenster aktualisiert. Lösche nach Modelländerungen den erzeugten Paketcache der Bridge vor dem Neuerzeugen, damit bei unveränderter Modellanzahl kein altes Paket erhalten bleibt.


Erwachsene wilde Pteranodons und eigene Tiere im Freilauf fliegen kurze Strecken und landen auf sicheren nahen Plätzen. Nach einem erfolgreichen Spielertreffer landet ein wildes Tier für mindestens sechzig Sekunden; angenommene Fischfütterungen halten es während des Zähmens am Boden. Jungtiere bleiben bodengebunden.

Namensschilder zeigen den gespeicherten eigenen Namen über dem Dino, auch nach erneutem Benennen oder Einloggen. Gehen/Sprinten ist je Art abgestimmt: Brachiosaurus 1,4/3,5, Stegosaurus 1,5/4,5, Triceratops und Gallimimus 2/7, T-Rex 2,5/9, Raptor 3/12, Dilophosaurus 2,8/10 und Pteranodon 2/4,5 Blöcke pro Sekunde. Pteranodon fliegt mit 12/18 Blöcken pro Sekunde. Das sind Spielwerte für freie ebene Strecken, keine wissenschaftlichen Angaben; Hindernisse und Effekte beeinflussen das tatsächliche Tempo.
