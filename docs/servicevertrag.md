# Servicevertrag

Abgeleitet aus den BPMN-Modellen in `bpmn/` (prozessgesteuerter Ansatz: der Vertrag richtet sich nach dem
Bedarf der Fachprozesse). Alle Daten sind JSON. Prozessvariablen mit JSON-Inhalt werden als String übergeben.

## 1. REST-Services (Quarkus-Microservices in `services/`): Aufruf per HTTP-Connector

CIB seven ruft die Services über `http://host.docker.internal:<Port>/resources/...` auf. Die Tabelle nennt die Pfade
relativ zu `/resources`. Ports: Kandidaten 8081 (`/kandidaten`), Skill-Profil 8082 (`/skillprofile`),
Roadmap 8083 (`/roadmaps`), Rollenkatalog 8084 (`/rollen`).

| Prozess | Aufgabe | Methode und Pfad | Request-Body | Ergebnis im Prozess |
|---|---|---|---|---|
| Web-App | Kandidat anlegen (Formular) | `POST /kandidaten` | `{name, email, berufserfahrungJahre}` | angelegter Kandidat mit `id` |
| Web-App | CV hochladen (optional, vor dem Prozessstart) | `POST /kandidaten/{kandidatId}/cv` | PDF (`application/pdf`) | setzt `cvDokumentUrl` = Adresse von `GET …/cv` |
| KI-Adapter | CV abrufen | `GET /kandidaten/{kandidatId}/cv` | – | PDF (`application/pdf`), 404 ohne CV |
| Web-App | Nachrichten abholen | `GET /kandidaten/{kandidatId}/nachrichten` | – | Liste `{id, kandidatId, typ, inhalt, zeitpunkt}` |
| 01 | Kandidatendaten laden | `GET /kandidaten/{kandidatId}` | – | `{id, berufserfahrungJahre, cvDokumentUrl}` → Variablen `berufserfahrungJahre`, `cvVorhanden`, `cvDokumentUrl` |
| 01 | Kandidatendaten löschen | `DELETE /kandidaten/{kandidatId}` | – | – |
| 01 | Entwicklungsrollen ermitteln | `GET /rollen?skillProfilId={id}` | – | JSON-Array → `entwicklungsrollen` |
| 02 | Skills normalisieren | `POST /skillprofile/normalisierung` | `skills` (Array) | normalisiertes Array → `skills` |
| 02 | Skill-Profil berechnen | `POST /skillprofile/berechnung` | `{berufserfahrungJahre, skills}` | Profil → `skillProfil` |
| 02 | Skill-Profil speichern | `POST /skillprofile` | `skillProfil` + `kandidatId` | gespeichertes Profil mit `id` → `skillProfilId` |
| 04 | Skill-Lücken ermitteln | `POST /roadmaps/luecken` | `{skillProfilId, zielrolle}` | JSON-Array → `skillLuecken`, `anzahlLuecken` |
| 04 | Roadmap speichern | `POST /roadmaps` | `{kandidatId, skillProfilId, zielrolle, lernempfehlungen}` | – |

### Nachrichten an den Kandidaten (Sende-Aufgaben → Web-App)

Die Sende-Aufgaben an den Pool „Kandidat“ legen die Nachricht im Kandidaten-Service ab. Die Web-App holt sie dort ab.

`POST /kandidaten/{kandidatId}/nachrichten/{typ}`. Der Body enthält den Inhalt:

| Prozess | Aufgabe | `typ` | Body |
|---|---|---|---|
| 02 | Skills beim Kandidaten abfragen | `skillabfrage` | – |
| 02 | Skill-Profil zur Bestätigung senden | `skillprofil` | `skills` |
| 01 | Stellenvorschläge übermitteln | `stellenvorschlaege` | `rollenvorschlaege` |
| 01 | Entwicklungsrollen übermitteln | `entwicklungsrollen` | `entwicklungsrollen` |
| 01 | Roadmaps übermitteln | `roadmaps` | – (Roadmaps liegen im Roadmap-Service) |

## 2. Nachrichten an den Prozess (REST `POST /engine-rest/message`)

Web-App bzw. Camel korrelieren über den **Business Key**. Im Roadmap-Prozess (04) laufen je Zielrolle mehrere
Instanzen mit demselben Business Key. Dort wird deshalb über die `processInstanceId` korreliert.

| Nachricht | Gesendet von | Variablen |
|---|---|---|
| `SkillProfilerstellungAngefordert` (Start 01) | Web-App | `kandidatId` (Long), Business Key `kandidat-<kandidatId>` |
| `Skills` | Web-App | `skills` (JSON-Array) |
| `Profilbestaetigung` | Web-App | `profilBestaetigt` (Boolean) |
| `Karriereziel` | Web-App | `karriereziel` (`BEWERBEN` / `WEITERENTWICKELN`), bei Bewerben `wunschbereich` |
| `Zielstellenauswahl` | Web-App | `zielstelle` (JSON) |
| `Zielrollenauswahl` | Web-App | `zielrollen` (JSON-Array, Elemente aus `entwicklungsrollen`) |
| `RoadmapFreigabe` | Web-App | `roadmapsAkzeptiert` (Boolean) |
| `Kontoloeschung` | Benutzerkontoverwaltung | – |
| `Rollenvorschlaege` | Camel (Stellenmarkt) | `rollenvorschlaege` (JSON-Array) |
| `ExtrahierteSkills` | KI-Adapter (KI-Analysedienst) | `skills` (JSON-Array, leer = CV nicht auswertbar), Korrelation per `processInstanceId` |
| `Lernempfehlungen` | Camel (KI-Analysedienst) | `lernempfehlungen` (JSON-Array), Korrelation per `processInstanceId` |

## 3. Integrationsübergänge (grün markiert)

Diese Sende-Aufgaben übergeben an die Integrationsschicht (später Queue → Camel). Wo noch nichts angebunden ist,
tragen sie den Platzhalter `${true}`; die Antwort lässt sich dann per Postman an `/engine-rest/message` simulieren.

| Prozess | Sende-Aufgabe | Empfänger | Stand | Antwort-Nachricht |
|---|---|---|---|---|
| 01 | Bewerbung versenden | Arbeitgeber | Platzhalter | – |
| 02 | Analyseanfrage senden | KI-Analysedienst (OpenAI) | vorerst HTTP an den KI-Adapter | `ExtrahierteSkills` |
| 03 | Matching-Anfrage senden | Stellenmarkt-System | Platzhalter | `Rollenvorschlaege` |
| 04 | Empfehlungsanfrage senden | KI-Analysedienst | Platzhalter | `Lernempfehlungen` |

### KI-Adapter (`integration/ki-adapter`, Port 8090)

`POST http://host.docker.internal:8090/resources/analyseanfragen` mit `{processInstanceId, cvDokumentUrl}`.
Antwort sofort `202 Accepted`. Danach lädt der Adapter den CV, lässt ihn von OpenAI (langchain4j) analysieren und
sendet `ExtrahierteSkills` an genau diese Prozessinstanz. Bei Fehlern sendet er eine leere Liste, damit im Prozess
die Eskalation „CV nicht auswertbar“ greift.

## 4. Transaktionsgrenzen

Alle Aufgaben mit HTTP-Connector haben `asyncBefore` („Asynchronous continuations → Before“). Wer eine Nachricht
an die Engine schickt (Web-App, KI-Adapter), bekommt sofort eine Antwort und wartet nicht auf die folgenden
Serviceaufrufe. Schlägt ein Serviceaufruf fehl, wiederholt die Engine ihn und zeigt danach einen Incident im
Cockpit, statt die Nachricht abzulehnen.
