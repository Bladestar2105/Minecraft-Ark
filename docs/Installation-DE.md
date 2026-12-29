# Installation aus Quellcode

[English](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Installation) · [Binäres All-in-One-Paket](https://github.com/Bladestar2105/Minecraft-Ark/wiki/All-in-One-DE) · [Module](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Modules-DE)

Für den Quellcodebau werden Docker mit Compose v2, Python 3.10+ und **JDK 25** benötigt. Erlaube Internetzugriff auf die festgelegten Abhängigkeitsquellen. SSD und mindestens 8 GiB Host-RAM sind erste Empfehlungen; zehn Spieler sind eine Voreinstellung und keine geprüfte Kapazitätszusage. Plane Platz für Downloads, Welt, Kartenberechnung und private Backups ein.

## Neuer Quellcode-Checkout

```sh
git clone --branch app-2026-12-29.1 https://github.com/Bladestar2105/Minecraft-Ark.git
cd Minecraft-Ark
# JAVA_HOME auf JDK 25 setzen, falls PATH ein anderes JDK verwendet.
python3 scripts/build_plugins.py
python3 scripts/setup.py
```

Lege `.env`, `data`, `secrets` oder `panel-state` **nicht** vor dem neuen Setup an. Vorhandene Installationen werden abgelehnt. Der Bau erzeugt alle acht Projekt-JARs und deren Hashmanifest. Das Setup installiert sechs Standardmodule, lädt den festen [Weltstand world-2026-11-06](https://github.com/Bladestar2105/Minecraft-Ark/wiki/World-Download-DE), installiert festgelegte Fremdabhängigkeiten und erzeugt lokale `.env`-/Geheimnisdateien. Über die [Modulauswahl](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Modules-DE) können Wardrobe oder Support entfallen; beide benötigen Accounts.

Bei einem geprüften Binär-ZIP entfällt der JDK-/Bauschritt; siehe [All-in-One](https://github.com/Bladestar2105/Minecraft-Ark/wiki/All-in-One-DE). Das Setup akzeptiert keine EULA und startet keine Dienste.

Mit dem Dino-Modul gib beim Setup eine für Spieler erreichbare Adresse an: `python3 scripts/setup.py --portal-url https://mc.example.org/`. Java lädt das erzeugte Modellpaket über `/resources/dinos.zip`; `localhost` eignet sich nur für lokale Tests. Das voreingestellte Profil `admin` muss dafür laufen. Ohne dieses Profil musst du das erzeugte `data/plugins/BetterModel/build.zip` selbst bereitstellen und `resource-pack` in `data/server.properties` anpassen. Java und Bedrock verlangen das jeweilige Ressourcenpaket. Prüfe Darstellung und Steuerung der neun Modelle auf den verwendeten Geräten.

## Prüfen und starten

Lies die [Minecraft-EULA](https://www.minecraft.net/en-us/eula) und setze erst nach Zustimmung `EULA=TRUE` in der erzeugten `.env`. Prüfe `JAVA_PORT`, `BEDROCK_PORT`, erlaubte Hosts, Compose-Profil und Linux-Rechte nach [Verwaltung](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Administration-DE).

```sh
docker compose config --quiet
docker compose build
docker compose up -d
docker compose logs -f minecraft
docker compose exec minecraft rcon-cli plugins
```

Die erzeugte Konfiguration aktiviert Verwaltung und Spieleranwendung mit `COMPOSE_PROFILES=admin`. Die gemeinsame Anmeldung liegt unter `http://localhost:8090/`; persönliche und berechtigte Verwaltungsmenüs verwenden dieselbe Oberfläche. Alte `/play/`-Links leiten auf `/` weiter. Der erste lokale Adminzugang steht in `secrets/panel-login.txt`; lies ihn privat. Mit leerem `COMPOSE_PROFILES` startet nur der Spielserver.

Der neue Stack verwendet Java-`online-mode=true` und Floodgate für Bedrock; AuthMe/ArkAccessBridge werden nicht standardmäßig installiert. Bestehende Offline-/AuthMe-Server benötigen eine getrennte Identitätsmigration. Ändere den Identitätsmodus eines aktiven Servers nicht beiläufig und übernimm keine privaten Kontoverknüpfungen in öffentliche Pakete.

## ArkAccessBridge aktualisieren

Auf bestehenden Servern mit ArkAccessBridge gehören **ArkAccessBridge 1.2.0** und [AuthMe 6.1.0 für Paper](https://github.com/AuthMe/AuthMeReloaded/releases/tag/6.1.0) (Build 2795) zusammen. Das Setup installiert AuthMe nicht automatisch.

1. Teste das Update zuerst auf einer isolierten Kopie. Stoppe vor dem Austausch den Server und sichere die bisherigen JARs, Kontodaten, Identitätszuordnungen und Konfigurationen.
2. Ersetze beide JARs zusammen. Belasse pro Plugin nur eine Version. Behalte PacketEvents 2.15.1 und die privaten Zuordnungen bei. In AuthMe bleibt `settings.enablePremium` deaktiviert, weil ArkAccessBridge die Premium-Anmeldung prüft.
3. Starte den Server und führe in der Konsole `arkaccess status` aus. Öffne den Zugang erst, wenn `ARKACCESS READY` erscheint und du die verwendeten Anmeldewege geprüft hast. Bei Problemen stelle beide alten JARs und die zugehörigen Daten gemeinsam wieder her.

## Öffentlicher HTTPS-Zugang

Für eine öffentliche Adresse wie `https://mc.example.org` übernimmt Caddy HTTPS und leitet den gesamten Hostnamen an den privaten HTTP-Port 8090 des Panels weiter. Erhalte den ursprünglichen `Host` und leite `X-Forwarded-Proto` weiter. Spieler und Verwaltung verwenden Anmeldung und Oberfläche unter `/`; persönliche API-Anfragen nutzen `/api/player/*`, Port 8091 bleibt intern. Läuft Caddy auf einem anderen Host, binde 8090 an eine bestimmte private Schnittstelle und erlaube in der Firewall nur den Proxy; die voreingestellte Loopback-Bindung ist ausschließlich lokal erreichbar.

Setze diese Werte in der **Umgebung des jeweiligen Compose-Dienstes** und erstelle die Dienste neu; zusätzliche `.env`-Werte ohne entsprechende Compose-Weitergabe reichen nicht:

- `panel`: `PANEL_COOKIE_SECURE=1`, `PANEL_TRUSTED_HOSTS=mc.example.org`, `FORWARDED_ALLOW_IPS=192.0.2.10`.
- `players`: `PLAYER_COOKIE_SECURE=1`, `PLAYER_TRUST_PROXY=1`, `PLAYER_TRUSTED_HOSTS=mc.example.org`.

Ersetze den Beispielhostnamen in beiden Zulassungslisten. Die reine Dokumentationsadresse `192.0.2.10` steht für die nach gegebenenfalls vorhandener Container-Netzwerkübersetzung bei Gunicorn geprüfte Proxy-Gegenstelle; verwende genau diese vertrauenswürdige Adresse, niemals `*`. Gunicorn vertraut dadurch dem weitergeleiteten HTTPS-Schema. Die Secure-Cookie-Einstellungen greifen nur beim exakten Wert `1`; `PANEL_COOKIE_SECURE` ist sonst standardmäßig deaktiviert. Melde dich danach über HTTPS an: Einfaches LAN-HTTP behält diese Anmeldecookies nicht. Setze auch `portal-url` von ArkAccounts auf `https://mc.example.org/`.

Der HTTPS-Proxy ersetzt keine vorhandenen Spielport-Weiterleitungen: Behalte Java TCP 25565 und Bedrock TCP/UDP 19132 für die aktuelle Geyser-/NetherNet-Konfiguration bei. Weder PROXY-Protokoll noch Änderungen an Caddy Layer 4 sind nötig. Betreibst du bereits privates Konsolen-DNS, bleiben TCP/UDP 53 auf dessen vorgesehene Clients begrenzt.

## Vor der Einladung von Spielern

Auf Paper 26.3 Build 278 benötigt Geyser 2.13.0-b1359 das Java-Protokoll von 26.4.1. Das Setup installiert dafür [ViaVersion 5.13.2](https://github.com/ViaVersion/ViaVersion/releases/tag/5.13.2). Prüfe mit `version ViaVersion` und `geyser version` in der Konsole, ob beide Plugins aktiv sind.

Prüfe Multiverse-Core/-Inventories/-Portals, Schutz, Missionen, Geyser/Floodgate und die gewählten Projektmodule. Bleibt Inventartrennung oder Schutz aus, halte den Server geschlossen. Teste mit einem neuen Nicht-OP-Spieler beide Welten, getrennte Inventare, Bauen außerhalb geschützter Bereiche sowie Atlas, Dino und eine Mission.

Java nutzt standardmäßig TCP 25565. Bedrock nutzt 19132; Compose veröffentlicht TCP und UDP. Leite nur nötige Spielports weiter. Verwaltungs-/API-Ports bleiben intern oder an Loopback. PS5/Switch benötigen einen geeigneten Verbindungsweg; ein öffentlicher DNS-Dienst wird nicht mitgeliefert.

Setze `portal-url` in der erzeugten `data/plugins/ArkAccounts/config.yml` auf die extern erreichbare Hauptadresse `/`. Richte nur mit installiertem Wardrobe einen [eigenen Signierungsanbieter](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Skin-Signing-DE) ein. Prüfe echte Konten und Geräte selbst; lokale Testdienste belegen weder Microsoft-/Minecraft-Zugang noch Bedrock-Abnahme.

Die Welt ist bereits gebaut. Führe keine Build-/Reset-Funktionen aus und ersetze nicht nur `region/`; bewahre den gesamten Dimensionsbaum. Der erste Start lädt gegebenenfalls Serverdateien und kann mehrere Minuten dauern. Siehe [Fehlerbehebung](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Troubleshooting-DE), [Backups](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Administration-DE#private-backups-und-updates) und [Sicherheit](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Security-DE).

Eine öffentliche/globale Floodgate-Verknüpfung allein öffnet kein bestehendes ungebundenes AuthMe-Konto. Bestätige zuerst das ursprüngliche Java-Passwort oder den Premiumbesitz. Geprüfte lokale gegenseitige Verknüpfungen bleiben über die geprüfte AuthMe-/Floodgate-Integration erhalten; ersetze sie nicht durch eine ungeprüfte globale Abfrage.
