// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import edu.thi.skillmatcher.integration.camel.gemeinsam.ProzessNachrichtBody;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;

// Route 2 von 2 für "Matching-Anfrage senden" (03 Stellen-Matching): Rückweg vom Stellenmarkt zum Prozess.
// Fall 3 aus Vorlesung 07 mit asynchronem Backend: "in einer separaten Route wird die vom Backend bereitgestellte
// Antwort an den Fachprozess weitergeleitet".
//
//   Stellenmarkt ──JMS (XML)──▶ Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher ──▶ diese Route
//        │  XML nach JSON wandeln (Rückrichtung der Datentransformation)
//        ▼
//   03 Zwischenereignis "Rollenvorschläge empfangen" ◀── POST /engine-rest/message
//        ("Rollenvorschlaege", Variable "rollenvorschlaege", Korrelation per processInstanceId)
//
// Aufbau wie in Vorlesung 10, Folie 38: from(jms:queue) → process(...) → to(http://.../engine-rest/message)
@ApplicationScoped
public class RollenvorschlaegeRoute extends RouteBuilder {

    // Sendersystem_Nachricht_Empfängersystem: Der Stellenmarkt schickt Rollenvorschläge an den Skill-Matcher
    static final String QUEUE = "Stellenmarkt_Rollenvorschlaege_SkillMatcher";

    @Override
    public void configure() {
        // Die Engine lehnt die Nachricht ab (HTTP 400, MismatchingMessageCorrelationException), solange die
        // Prozessinstanz noch nicht am Zwischenereignis wartet. Die Antwort kann schneller sein als die Engine,
        // die ihre Transaktion nach "Matching-Anfrage senden" erst abschließen muss. Deshalb erneut zustellen,
        // danach in die Fehler-Queue (siehe docs/servicevertrag.md, Abschnitt 3).
        // useOriginalMessage: In die Fehler-Queue kommt das XML des Stellenmarkts, nicht der Engine-Body
        onException(HttpOperationFailedException.class, IOException.class)
                .useOriginalMessage()
                .maximumRedeliveries(5)
                .redeliveryDelay(1000)
                .retryAttemptedLogLevel(LoggingLevel.WARN)
                .handled(true)
                .log(LoggingLevel.ERROR, "Rollenvorschläge an Prozessinstanz ${header.processInstanceId} nicht zustellbar: "
                        + "${exception.message}")
                .to("jms:queue:DLQ." + QUEUE);

        from("jms:queue:" + QUEUE)
                .routeId("rollenvorschlaege")
                .log("Antwort des Stellenmarkts empfangen: ${body}")
                // XML aus dem Stellenmarkt → Java-Objekt
                .unmarshal().jacksonXml(MatchingAntwort.class)
                // Header processInstanceId setzen, Body = Liste der Vorschläge
                .process(new RollenvorschlaegeAuslesen())
                // Body für die REST-API von CIB seven: Liste → JSON-String in der Variable "rollenvorschlaege"
                .process(new ProzessNachrichtBody("Rollenvorschlaege", "rollenvorschlaege"))
                .log("Rollenvorschläge für Prozessinstanz ${header.processInstanceId}: ${body}")
                // JMS-Header nicht als HTTP-Header an die Engine weitergeben
                .removeHeaders("JMS*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("{{skillmatcher.engine.message-url}}")
                .log("Rollenvorschlaege an Prozessinstanz ${header.processInstanceId} gesendet");
    }
}
