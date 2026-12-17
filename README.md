# Job Skill Matcher – Digital Process Engineering (THI)

Prozessanwendung nach dem prozessgesteuerten Ansatz: CIB seven führt die BPMN-Fachprozesse aus,
Quarkus stellt die Fach-Services bereit, Apache Camel und ActiveMQ bilden die Integrationsschicht.

## Struktur

```
bpmn/                     BPMN-Modelle (01 Karriereplanung, 02 Skill-Profil, 03 Stellen-Matching, 04 Roadmap)
docs/architektur/         Architekturdiagramm (HTML zum Öffnen im Browser, JSON als Quelle)
docs/servicevertrag.md    REST-Pfade, Nachrichten und Variablen zwischen Prozessen und Services
services/                 Microservices (Quarkus: REST + JPA), je ein eigenständiges Projekt
webapp/                   Web-App für Kandidaten (React-Frontend in src/main/webui + Backend, Quarkus, Port 8085)
integration/camel-integration/  Integrationsschicht (SCIL): Camel-Routen, lesen aus ActiveMQ (Camel Quarkus);
                          Paket stellenmarkt: simuliertes externes Stellenmarkt-System für 03 (DB stellenmarkt)
docker-compose.yml        Process Engine CIB seven und Message-Broker ActiveMQ
```

## Microservices

| Service | Port | Datenbank | Ressourcen |
|---|---|---|---|
| `services/kandidaten-service` | 8081 | `skillmatcher_kandidaten` | `/resources/kandidaten` |
| `services/skillprofil-service` | 8082 | `skillmatcher_skillprofil` | `/resources/skillprofile` |
| `services/roadmap-service` | 8083 | `skillmatcher_roadmap` | `/resources/roadmaps` |
| `services/rollenkatalog-service` | 8084 | `skillmatcher_rollenkatalog` | `/resources/rollen` |

Jeder Service läuft in einem eigenen Prozess, hat eine eigene Datenbank und wird unabhängig gestartet.

## Lokal starten

1. CIB seven und ActiveMQ starten: `docker compose up -d` → http://localhost:8080 (Cockpit/Tasklist), REST:
   `/engine-rest`; ActiveMQ-Weboberfläche http://localhost:8161 (Login `admin` / `admin`, Menü „Queues“)
2. BPMN-Modelle per Camunda Modeler auf `http://localhost:8080/engine-rest` deployen
3. MySQL läuft lokal auf Port 3306. Die Datenbanken der Services werden beim ersten Start automatisch angelegt.
4. Jeden Service in einem eigenen Terminal starten, z.B.:
   ```
   cd services/kandidaten-service
   copy .env.example .env     (einmalig, danach DB-Passwort eintragen)
   mvnw quarkus:dev
   ```
   Aus CIB seven heraus sind die Services unter `http://host.docker.internal:<Port>` erreichbar.
5. Web-App starten: `cd webapp` und dann `mvnw quarkus:dev`. Danach http://localhost:8085 öffnen.
   Das React-Frontend (Vite) liegt in `webapp/src/main/webui`. Die Erweiterung Quinoa startet es automatisch mit und
   lädt beim ersten Start selbst Node.js herunter. Eine eigene Node-Installation braucht es nicht. Änderungen am
   Frontend erscheinen sofort im Browser. Wer nur am Frontend arbeitet, kann dort auch `npm install` und
   `npm run dev` nutzen (http://localhost:5173). Die Web-App muss dann trotzdem auf 8085 laufen.
6. Für die CV-Analyse die Camel-Integration starten: `cd integration/camel-integration`, `.env.example` nach `.env`
   kopieren und den OpenAI-API-Key eintragen, dann `mvnw quarkus:dev`.
7. Den Prozessverlauf im Cockpit ansehen: http://localhost:8080/camunda/app/cockpit/ (Login `demo` / `demo`).

Für den aktuellen Stand (01 bis einschließlich 02 Skill-Profilerstellung, also bis „Karriereziel empfangen“) braucht
es CIB seven, den `kandidaten-service`, den `skillprofil-service`, die `webapp` und für CVs ActiveMQ und die
`camel-integration`. Für den `skillprofil-service` ebenfalls `.env.example` nach `.env` kopieren und das DB-Passwort
eintragen.

Für **03 Stellen-Matching** (Karriereziel „Bewerben“) zusätzlich:

- In der `.env` der `camel-integration` auch `DB_USERNAME`/`DB_PASSWORD` eintragen (siehe `.env.example`). Der
  simulierte Stellenmarkt läuft in der `camel-integration` mit: Beim Start legt er die Tabellen und die
  Beispielstellen an. Stellen ansehen: http://localhost:8090/resources/stellen

## Ablauf 03 Stellen-Matching

```
Web-App: Karriereziel "Bewerben" + Wunschbereich → POST /resources/karriereziel/<id> → Engine-Nachricht "Karriereziel"
01 Aufrufaktivität → 03 "Matching-Anfrage senden" (grün)
   POST http://host.docker.internal:8161/api/message/SkillMatcher_MatchingAnfrage_Stellenmarkt?type=queue
   → Token wartet an "Rollenvorschläge empfangen"
Camel-Route "matching-anfrage": JSON lesen → Skills vom Skill-Profil-Service anreichern (Content Enricher)
   Content-Based Router:  IT    → JSON→XML → stellenmarkt-ablage/it/eingang/anfrage-<pid>.xml
                          sonst → INSERT in stellenmarkt.matching_anfrage
Stellenmarkt (Paket stellenmarkt in camel-integration): liest Datei bzw. Zeile, gleicht mit den Soll-Skills der Stellen ab
   → XML-Antwort per JMS in die Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher
Camel-Route "rollenvorschlaege": XML→JSON → POST /engine-rest/message "Rollenvorschlaege" (processInstanceId)
03 "Passende Stellen gefunden?" → zurück in 01
   Ja   → "Stellenvorschläge übermitteln"   → Nachricht "stellenvorschlaege" (Liste)
   Nein → Endereignis "Kein Stellenvorschlag möglich" → Nachricht "stellenvorschlaege" (leere Liste)
Web-App zeigt die Stellen mit Passung in Prozent bzw. "Leider keine passenden Stellen"
```

Zum Testen des IT-Wegs ohne Web-App lässt sich die Datei in `stellenmarkt-ablage/it/verarbeitet` ansehen, für die
anderen Bereiche die Tabelle `stellenmarkt.matching_anfrage` (z.B. in MySQL Workbench).

## Ablauf Prozessstart

```
Browser (Formular auf http://localhost:8085, CV als PDF optional)
  │ 1. POST /resources/anfrage (multipart/form-data)
  ▼
Web-App :8085
  │ 2. POST http://localhost:8081/resources/kandidaten          → Kandidat anlegen, id zurück
  │ 3. POST http://localhost:8081/resources/kandidaten/<id>/cv  → nur mit CV: PDF speichern, setzt cvDokumentUrl
  │ 4. POST http://localhost:8080/engine-rest/message           → Startnachricht "SkillProfilerstellungAngefordert"
  │                                                               Business Key "kandidat-<id>", Variable kandidatId
  ▼
CIB seven :8080 – 01 Karriereplanung
  │ 5. Service-Aufgabe "Kandidatendaten laden" (HTTP-Connector)
  │      GET http://host.docker.internal:8081/resources/kandidaten/<id>
  │      End-Listener setzt berufserfahrungJahre, cvVorhanden, cvDokumentUrl
  │ 6. Aufrufaktivität → 02 Skill-Profilerstellung (Call by Value, Business Key wird weitergegeben)
  ▼
02 "CV vorhanden?"
  ├─ Nein → "Skills beim Kandidaten abfragen"
  │           POST http://host.docker.internal:8081/resources/kandidaten/<id>/nachrichten/skillabfrage
  │         → Token wartet an "Skills empfangen"
  │
  └─ Ja  → "Analyseanfrage senden" (grün, Integrationsübergang)
             POST http://host.docker.internal:8161/api/message/SkillMatcher_Analyseanfrage_KIAnalysedienst?type=queue
                  {processInstanceId, cvDokumentUrl}   → Nachricht liegt in der ActiveMQ-Queue
           → Token wartet an "Extrahierte Skills empfangen"
           Camel-Route "cv-analyse" (jms:queue:SkillMatcher_Analyseanfrage_KIAnalysedienst):
             CV laden → OpenAI (langchain4j, PDF direkt) → Skill-Liste
             → POST /engine-rest/message "ExtrahierteSkills" an diese processInstanceId
           "Skills erkannt?" Ja → weiter bei "Skills normalisieren"
                             Nein (leere Liste) → Eskalation "CV nicht auswertbar" → Skill-Abfrage wie oben

Skill-Abfrage (Web-App, Nachricht "skillabfrage"): Kandidat gibt Skills ein
  → POST http://localhost:8085/resources/anfrage/<id>/skills → Engine-Nachricht "Skills" (Business Key)

02 "Skills normalisieren"   POST http://host.docker.internal:8082/resources/skillprofile/normalisierung
   "Skill-Profil zur Bewertung und Bestätigung senden" → Nachricht "skillprofil" im Kandidaten-Service
   Web-App zeigt die Skills mit Regler 1–10 (Selbsteinschätzung): Bestätigen / Ablehnen
     → POST http://localhost:8085/resources/anfrage/<id>/profilbestaetigung
          {profilBestaetigt, skillBewertungen: [{name, level}]} → Engine-Nachricht "Profilbestaetigung"
   "Bewertung und Bestätigung empfangen" setzt profilBestaetigt und skillBewertungen
   "Profil bestätigt?" Nein → Skill-Abfrage wie oben (bisherige Skills sind im Eingabefeld vorausgefüllt)
                       Ja   → "Skill-Profil berechnen"  POST .../skillprofile/berechnung
                            → "Skill-Profil speichern"  POST .../skillprofile → skillProfilId
                            → zurück in 01: "Karriereziel empfangen"
```

Die Web-App ruft die Engine über ihr eigenes Backend auf, nicht direkt aus dem Browser. Die Engine-REST-API lässt
keine Browser-Aufrufe von anderen Ports zu (CORS). Außerdem bleibt so die UI-Logik von Prozess- und Geschäftslogik
getrennt.

## Regeln

- Fachprozesse und Integrationsprozesse nie in einem Modell mischen.
- Externe Systeme nie direkt aus dem BPMN-Modell aufrufen, sondern über Queue und Camel (SCIL).
- Jede Datei nennt im Kommentar die verantwortliche Person. KI-generierter Code wird mit Beginn
  und Ende markiert (siehe Projektvorgaben).
- Keine Passwörter oder API-Keys committen. Sie gehören in die `.env`.
