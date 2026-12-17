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
| Camel (Route `cv-analyse`) | CV abrufen | `GET /kandidaten/{kandidatId}/cv` | – | PDF (`application/pdf`), 404 ohne CV |
| Web-App | Nachrichten abholen | `GET /kandidaten/{kandidatId}/nachrichten` | – | Liste `{id, kandidatId, typ, inhalt, zeitpunkt}` |
| 01 | Kandidatendaten laden | `GET /kandidaten/{kandidatId}` | – | `{id, berufserfahrungJahre, cvDokumentUrl}` → Variablen `berufserfahrungJahre`, `cvVorhanden`, `cvDokumentUrl` |
| 01 | Kandidatendaten löschen | `DELETE /kandidaten/{kandidatId}` | – | – |
| 01 | Entwicklungsrollen ermitteln | `GET /rollen?skillProfilId={id}` | – | JSON-Array → `entwicklungsrollen` |
| 02 | Skills normalisieren | `POST /skillprofile/normalisierung` | `skills` (Array) | normalisiertes Array → `skills` (Schreibweisen vereinheitlicht, Duplikate entfernt) |
| 02 | Skill-Profil berechnen | `POST /skillprofile/berechnung` | `{berufserfahrungJahre, skills: [{name, level}]}` aus `skillBewertungen` (`level` 1–10, sonst 400) | Profil `{berufserfahrungJahre, erfahrungsstufe, skills: [{name, kategorie, level}]}` → `skillProfil` |
| 02 | Skill-Profil speichern | `POST /skillprofile` | `skillProfil` + `kandidatId` | gespeichertes Profil mit `id` → `skillProfilId` |
| (später 03/04) | Skill-Profil lesen | `GET /skillprofile/{id}` bzw. `GET /skillprofile?kandidatId=` | – | gespeichertes Profil bzw. Liste |
| 04 | Skill-Lücken ermitteln | `POST /roadmaps/luecken` | `{skillProfilId, zielrolle}` | JSON-Array → `skillLuecken`, `anzahlLuecken` |
| 04 | Roadmap speichern | `POST /roadmaps` | `{kandidatId, skillProfilId, zielrolle, lernempfehlungen}` | – |

### Nachrichten an den Kandidaten (Sende-Aufgaben → Web-App)

Die Sende-Aufgaben an den Pool „Kandidat“ legen die Nachricht im Kandidaten-Service ab. Die Web-App holt sie dort ab.

`POST /kandidaten/{kandidatId}/nachrichten/{typ}`. Der Body enthält den Inhalt:

| Prozess | Aufgabe | `typ` | Body |
|---|---|---|---|
| 02 | Skills beim Kandidaten abfragen | `skillabfrage` | – |
| 02 | Skill-Profil zur Bewertung und Bestätigung senden | `skillprofil` | `skills` |
| 01 | Stellenvorschläge übermitteln | `stellenvorschlaege` | `rollenvorschlaege` |
| 01 | Endereignis „Kein Stellenvorschlag möglich“ (Nachrichten-Endereignis) | `stellenvorschlaege` | `rollenvorschlaege` (leere Liste `[]`) |
| 01 | Entwicklungsrollen übermitteln | `entwicklungsrollen` | `entwicklungsrollen` |
| 01 | Roadmaps übermitteln | `roadmaps` | – (Roadmaps liegen im Roadmap-Service) |

## 2. Nachrichten an den Prozess (REST `POST /engine-rest/message`)

Web-App bzw. Camel korrelieren über den **Business Key**. Die Antworten von Camel (KI-Analysedienst) gehen
dagegen per `processInstanceId` genau an die Instanz, die die Anfrage gesendet hat.

| Nachricht | Gesendet von | Variablen |
|---|---|---|
| `SkillProfilerstellungAngefordert` (Start 01) | Web-App | `kandidatId` (Long), Business Key `kandidat-<kandidatId>` |
| `Skills` | Web-App | `skills` (JSON-Array) |
| `Profilbestaetigung` | Web-App | `profilBestaetigt` (Boolean), bei Bestätigung `skillBewertungen` (JSON-Array `[{name, level}]`, `level` 1–10 = Selbsteinschätzung des Kandidaten) |
| `Karriereziel` | Web-App | `karriereziel` (`BEWERBEN` / `WEITERENTWICKELN`), bei Bewerben `wunschbereich` |
| `Zielstellenauswahl` | Web-App | `zielstelle` (JSON) |
| `Zielrollenauswahl` | Web-App | `zielrolle` (JSON, ein Element aus `entwicklungsrollen`) |
| `RoadmapFreigabe` | Web-App | `roadmapsAkzeptiert` (Boolean) |
| `Kontoloeschung` | Benutzerkontoverwaltung | – |
| `Rollenvorschlaege` | Camel (Stellenmarkt) | `rollenvorschlaege` (JSON-Array) |
| `ExtrahierteSkills` | Camel (KI-Analysedienst) | `skills` (JSON-Array, leer = CV nicht auswertbar), Korrelation per `processInstanceId` |
| `Lernempfehlungen` | Camel (KI-Analysedienst) | `lernempfehlungen` (JSON-Array), Korrelation per `processInstanceId` |

## 3. Integrationsübergänge (grün markiert)

Externe Systeme werden nie direkt aus dem BPMN-Modell aufgerufen (Vorlesung 07). Die grünen Sende-Aufgaben legen
ihre Nachricht per HTTP-Connector über die REST-Schnittstelle von ActiveMQ asynchron in eine JMS-Queue
(Vorlesung 09, Folie 19/20). Camel liest die Queue und spricht das Zielsystem an. Antworten schickt Camel als
Nachricht an `/engine-rest/message` (Vorlesung 10, Folie 38). Queue-Namen nach dem Schema
`Sendersystem_Nachricht_Empfängersystem` (Vorlesung 07, Folie 40).

Aufruf aus der Sende-Aufgabe: `POST http://host.docker.internal:8161/api/message/<Queue>?type=queue`,
Header `Content-Type: application/json` und `Authorization: Basic YWRtaW46YWRtaW4=` (`admin:admin`).

| Prozess | Sende-Aufgabe | Fall (Vorl. 07) | Queue (hin) | Payload | Antwort-Nachricht |
|---|---|---|---|---|---|
| 01 | Bewerbung versenden | 2 – ohne Antwort | `SkillMatcher_Bewerbung_Arbeitgeber` | `{kandidatId, skillProfilId, zielstelle}` | – (Camel: Content-Based Router, JSON/XML) |
| 02 | Analyseanfrage senden | 3 – mit Antwort | `SkillMatcher_Analyseanfrage_KIAnalysedienst` | `{processInstanceId, cvDokumentUrl}` | `ExtrahierteSkills` (Empfangsaufgabe) |
| 03 | Matching-Anfrage senden | 3 – mit Antwort | `SkillMatcher_MatchingAnfrage_Stellenmarkt` | `{processInstanceId, kandidatId, skillProfilId, wunschbereich}` | `Rollenvorschlaege` (Nachrichten-Zwischenereignis), Rückweg über Queue `Stellenmarkt_Rollenvorschlaege_SkillMatcher` |
| 04 | Empfehlungsanfrage senden | 3 – mit Antwort | `SkillMatcher_Empfehlungsanfrage_KIAnalysedienst` | `{processInstanceId, zielrolle, skillLuecken, berufserfahrungJahre}` | `Lernempfehlungen` (Empfangsaufgabe) |

Antworten korrelieren über die `processInstanceId` aus dem Payload. Camel muss bei einer
`MismatchingMessageCorrelationException` erneut zustellen (Redelivery). Die Antwort kann schneller sein als die
Engine, die ihre Transaktion erst abschließen muss, bevor die Instanz auf die Nachricht wartet.

Ist die Analyse des KI-Analysedienstes nicht möglich, sendet Camel `ExtrahierteSkills` mit leerer Liste. Dann greift
im Prozess die Eskalation „CV nicht auswertbar“.

### 03 Stellen-Matching im Detail (Verantwortlich: Vanessa)

Fall 3 mit **asynchronem Backend**, deshalb zwei Camel-Routen (Paket `…integration.camel.stellenmatching`).

**Route `matching-anfrage`** (Queue `SkillMatcher_MatchingAnfrage_Stellenmarkt`):

1. JSON lesen: `{processInstanceId, kandidatId, skillProfilId, wunschbereich}`
2. Content Enricher: Skills per `GET http://localhost:8082/resources/skillprofile/{skillProfilId}` ergänzen
3. Content-Based Router nach `wunschbereich`:
   - `IT` → JSON nach **XML** → Datei `stellenmarkt-ablage/it/eingang/anfrage-<processInstanceId>.xml`
   - sonst → Zeile in die Tabelle `matching_anfrage` der Datenbank `stellenmarkt` (Status `NEU`)

```xml
<matchingAnfrage>
  <processInstanceId>…</processInstanceId>
  <kandidatId>1</kandidatId>
  <skillProfilId>1</skillProfilId>
  <wunschbereich>IT</wunschbereich>
  <skills><skill>Java</skill><skill>SQL</skill></skills>
</matchingAnfrage>
```

| Spalte von `matching_anfrage` | Inhalt |
|---|---|
| `id` | `AUTO_INCREMENT` |
| `process_instance_id`, `kandidat_id`, `skill_profil_id`, `wunschbereich` | aus der Anfrage |
| `skills` | JSON-Array als Text, z.B. `["Excel","Englisch"]` |
| `status` | `NEU` (Camel) → `BEANTWORTET` (Stellenmarkt) |
| `eingegangen_am` | Zeitpunkt des Inserts |

**Stellenmarkt** (Paket `edu.thi.skillmatcher.integration.camel.stellenmarkt` in `integration/camel-integration`,
simuliert das externe System; Stellen ansehen: `GET http://localhost:8090/resources/stellen`): liest beide
Eingänge alle 3 s, vergleicht die Skills mit den Soll-Skills der Stellen im Wunschbereich (Passung = Anteil erfüllter
Soll-Skills, ab 40 %, höchstens 5 Vorschläge) und legt die Antwort als **XML** per JMS in die Queue
`Stellenmarkt_Rollenvorschlaege_SkillMatcher`:

```xml
<rollenvorschlaege>
  <processInstanceId>…</processInstanceId>
  <vorschlaege>
    <vorschlag>
      <stelleId>1</stelleId><titel>…</titel><unternehmen>…</unternehmen><ort>…</ort><bereich>IT</bereich>
      <passungProzent>80</passungProzent>
      <vorhandeneSkills><vorhandenerSkill>Java</vorhandenerSkill></vorhandeneSkills>
      <fehlendeSkills><fehlenderSkill>Docker</fehlenderSkill></fehlendeSkills>
    </vorschlag>
  </vorschlaege>
</rollenvorschlaege>
```

**Route `rollenvorschlaege`** (Queue `Stellenmarkt_Rollenvorschlaege_SkillMatcher`): XML nach **JSON** wandeln und als
Nachricht `Rollenvorschlaege` an die `processInstanceId` senden. Variable `rollenvorschlaege` = JSON-Array
`[{stelleId, titel, unternehmen, ort, bereich, passungProzent, vorhandeneSkills, fehlendeSkills}]`, leer bei keinem
Treffer. Das Zwischenereignis „Rollenvorschläge empfangen“ setzt daraus `passendeRollenGefunden`.

### Web-App: Karriereziel (Verantwortlich: Vanessa)

`POST http://localhost:8085/resources/karriereziel/{kandidatId}` mit `{karriereziel, wunschbereich}` → Engine-Nachricht
`Karriereziel` (Business Key). Wunschbereiche der Oberfläche: `IT`, `Marketing`, `Finanzen`, `Vertrieb`, `Personal`.
Antwortet mit 409, solange 01 noch nicht an „Karriereziel empfangen“ wartet. Die Oberfläche versucht es dann erneut.

## 4. Transaktionsgrenzen

Alle Aufgaben mit HTTP-Connector haben `asyncBefore` („Asynchronous continuations → Before“). Wer eine Nachricht
an die Engine schickt (Web-App, Camel), bekommt sofort eine Antwort und wartet nicht auf die folgenden
Serviceaufrufe. Schlägt ein Serviceaufruf fehl, wiederholt die Engine ihn und zeigt danach einen Incident im
Cockpit, statt die Nachricht abzulehnen.
