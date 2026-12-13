// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jacksonxml.JacksonXMLDataFormat;
import org.apache.camel.model.dataformat.JsonLibrary;

// Route 1 von 2 für "Matching-Anfrage senden" (03 Stellen-Matching): Hinweg zum Stellenmarkt.
//
// Fall 3 aus Vorlesung 07 mit ASYNCHRONEM Backend: Der Stellenmarkt antwortet nicht im selben Aufruf, sondern
// später über eine eigene Queue. Deshalb zwei Routen: diese leitet nur weiter, die Antwort holt
// RollenvorschlaegeRoute ab.
//
//   03 Sende-Aufgabe ──HTTP──▶ Queue SkillMatcher_MatchingAnfrage_Stellenmarkt ──JMS──▶ diese Route
//        │  JSON lesen → Skills anreichern (Content Enricher)
//        ▼  Content-Based Router nach Wunschbereich:
//        ├─ IT     → JSON nach XML wandeln → Datei in der IT-Ablage des Stellenmarkts (Dateisystem)
//        └─ sonst  → in Tabellenzeile wandeln → INSERT in die Tabelle matching_anfrage des Stellenmarkts (DB)
@ApplicationScoped
public class MatchingAnfrageRoute extends RouteBuilder {

    // Queue-Name nach Vorlesung 07, Folie 40: Sendersystem_Nachricht_Empfängersystem
    static final String QUEUE = "SkillMatcher_MatchingAnfrage_Stellenmarkt";

    // Benannte Parameter (:#…) kommen aus der Map, die TabellenzeileUmwandlung als Body setzt
    private static final String INSERT = "insert into matching_anfrage "
            + "(process_instance_id, kandidat_id, skill_profil_id, wunschbereich, skills, status, eingegangen_am) "
            + "values (:#processInstanceId, :#kandidatId, :#skillProfilId, :#wunschbereich, :#skills, 'NEU', now())";

    @Inject
    SkillProfilAnreicherung skillProfilAnreicherung;

    @Override
    public void configure() {
        // Fehler beim Anreichern (Skill-Profil-Service aus) oder beim Insert (Tabelle fehlt, weil das
        // Stellenmarkt-Backend noch nie lief): mehrmals wiederholen, danach in die Fehler-Queue legen.
        // Die Nachricht geht so nicht verloren und ist in der ActiveMQ-Weboberfläche sichtbar.
        // useOriginalMessage: In die Fehler-Queue kommt das ursprüngliche JSON aus dem Prozess, nicht das schon
        // umgewandelte XML bzw. die Tabellenzeile. Nur so lässt sich die Nachricht später zurück in die Queue legen.
        onException(Exception.class)
                .useOriginalMessage()
                .maximumRedeliveries(5)
                .redeliveryDelay(2000)
                .retryAttemptedLogLevel(LoggingLevel.WARN)
                .handled(true)
                .log(LoggingLevel.ERROR, "Matching-Anfrage ${header.processInstanceId} nicht zustellbar: ${exception.message}")
                .to("jms:queue:DLQ." + QUEUE);

        // JSON → XML mit gut lesbaren Zeilenumbrüchen in der Datei
        JacksonXMLDataFormat alsXml = new JacksonXMLDataFormat(MatchingAnfrage.class);
        alsXml.setPrettyPrint(true);

        from("jms:queue:" + QUEUE)
                .routeId("matching-anfrage")
                .log("Matching-Anfrage empfangen: ${body}")
                // JSON aus der Sende-Aufgabe → Java-Objekt
                .unmarshal().json(JsonLibrary.Jackson, MatchingAnfrage.class)
                // Content Enricher: Skills aus dem Skill-Profil-Service ergänzen
                .process(skillProfilAnreicherung)
                .removeHeaders("JMS*")
                // Content-Based Router: Ziel hängt vom Inhalt der Nachricht ab (=~ heißt: gleich, Groß-/Kleinschreibung egal)
                .choice()
                    .when(simple("${header.wunschbereich} =~ 'IT'"))
                        .log("Wunschbereich IT: Anfrage ${header.processInstanceId} als XML in die IT-Ablage")
                        .marshal(alsXml)
                        // Erst in eine .tmp-Datei schreiben und dann umbenennen, damit der Stellenmarkt keine halbe Datei liest.
                        // jailStartingDirectory=false: Der Ordner liegt relativ mit "../.." außerhalb des Projekts, das
                        // lehnt Camel sonst ab. Der Dateiname kommt nur aus der processInstanceId der Engine.
                        .to("file:{{skillmatcher.stellenmarkt.it-eingang}}"
                                + "?fileName=anfrage-${header.processInstanceId}.xml&tempFileName=${file:name}.tmp"
                                + "&jailStartingDirectory=false")
                    .otherwise()
                        .log("Wunschbereich ${header.wunschbereich}: Anfrage ${header.processInstanceId} in die Tabelle matching_anfrage")
                        .process(new TabellenzeileUmwandlung())
                        .to("sql:" + INSERT)
                .end()
                .log("Matching-Anfrage ${header.processInstanceId} an den Stellenmarkt übergeben");
    }
}
