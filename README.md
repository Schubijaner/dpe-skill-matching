# Job Skill Matcher – Digital Process Engineering (THI)

Prozessanwendung nach dem prozessgesteuerten Ansatz: CIB seven führt die BPMN-Fachprozesse aus,
Quarkus stellt die Fach-Services bereit, Apache Camel und ActiveMQ bilden die Integrationsschicht.

## Struktur

```
bpmn/                     BPMN-Modelle (01 Karriereplanung, 02 Skill-Profil, 03 Stellen-Matching, 04 Roadmap)
docs/architektur/         Architekturdiagramm (HTML zum Öffnen im Browser, JSON als Quelle)
docs/servicevertrag.md    REST-Pfade, Nachrichten und Variablen zwischen Prozessen und Services
services/                 Microservices (Quarkus: REST + JPA), je ein eigenständiges Projekt
webapp/                   Web-App für Kandidaten (Formular + Backend, Quarkus, Port 8085)
docker-compose.yml        Process Engine CIB seven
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

1. CIB seven starten: `docker compose up -d` → http://localhost:8080 (Cockpit/Tasklist), REST: `/engine-rest`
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
6. Den Prozessverlauf im Cockpit ansehen: http://localhost:8080 (Login `demo` / `demo`).

Für den aktuellen Stand (Start bis „Skills empfangen“) reichen CIB seven, der `kandidaten-service` und die `webapp`.

## Ablauf Prozessstart

```
Browser (Formular auf http://localhost:8085)
  │ 1. POST /resources/anfrage {name, email, berufserfahrungJahre}
  ▼
Web-App :8085
  │ 2. POST http://localhost:8081/resources/kandidaten          → Kandidat anlegen, id zurück
  │ 3. POST http://localhost:8080/engine-rest/message           → Startnachricht "SkillProfilerstellungAngefordert"
  │                                                               Business Key "kandidat-<id>", Variable kandidatId
  ▼
CIB seven :8080 – 01 Karriereplanung
  │ 4. Service-Aufgabe "Kandidatendaten laden" (HTTP-Connector)
  │      GET http://host.docker.internal:8081/resources/kandidaten/<id>
  │      End-Listener setzt berufserfahrungJahre, cvVorhanden, cvDokumentUrl
  │ 5. Aufrufaktivität → 02 Skill-Profilerstellung (Call by Value, Business Key wird weitergegeben)
  │ 6. "CV vorhanden?" → Nein → Sende-Aufgabe "Skills beim Kandidaten abfragen"
  │      POST http://host.docker.internal:8081/resources/kandidaten/<id>/nachrichten/skillabfrage
  │ 7. Token wartet an der Empfangsaufgabe "Skills empfangen"
  ▼
Web-App: "Nachrichten an mich" → GET /resources/anfrage/<id>/nachrichten → Kandidaten-Service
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
