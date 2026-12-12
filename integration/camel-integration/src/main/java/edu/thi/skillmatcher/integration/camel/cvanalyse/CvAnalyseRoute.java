// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.cvanalyse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;
import edu.thi.skillmatcher.integration.camel.gemeinsam.ProzessNachrichtBody;
import org.apache.camel.model.dataformat.JsonLibrary;

// Route für die CV-Analyse (Integrationsschicht/SCIL zu "Analyseanfrage senden" in 02 Skill-Profilerstellung).
//
// Fall 3 aus Vorlesung 07: Der Fachprozess braucht eine Antwort, das Backend (OpenAI) arbeitet synchron.
// Deshalb genügt EINE Route: Nachricht aus der Queue lesen → Backend synchron aufrufen → Antwort an die
// Empfangsaufgabe "Extrahierte Skills empfangen" weiterleiten.
//
//   02 Sende-Aufgabe ──HTTP──▶ ActiveMQ Queue ──JMS──▶ diese Route ──▶ OpenAI
//                                                          │
//   02 Empfangsaufgabe ◀── POST /engine-rest/message ◀─────┘  ("ExtrahierteSkills", Korrelation per processInstanceId)
//
// Aufbau wie in Vorlesung 10, Folie 38: from(jms:queue) → process(...) → to(http://.../engine-rest/message)
@ApplicationScoped
public class CvAnalyseRoute extends RouteBuilder {

    // Queue-Name nach Vorlesung 07, Folie 40: Sendersystem_Nachricht_Empfängersystem
    static final String QUEUE = "SkillMatcher_Analyseanfrage_KIAnalysedienst";

    @Inject
    CvAnalyseProcessor cvAnalyseProcessor;

    @Override
    public void configure() {
        // Die Engine lehnt die Nachricht ab (HTTP 400, MismatchingMessageCorrelationException), solange die
        // Prozessinstanz noch nicht an der Empfangsaufgabe wartet. Das kann passieren, weil die Antwort schneller
        // ist als die Engine, die ihre Transaktion erst noch abschließen muss. Camel wiederholt deshalb nur den
        // Aufruf der Engine (nicht die OpenAI-Analyse). Klappt es endgültig nicht, landet die Nachricht in einer
        // eigenen Fehler-Queue und ist in der ActiveMQ-Weboberfläche sichtbar.
        onException(HttpOperationFailedException.class, IOException.class)
                .maximumRedeliveries(5)
                .redeliveryDelay(1000)
                .retryAttemptedLogLevel(LoggingLevel.WARN)
                .handled(true)
                .log(LoggingLevel.ERROR, "Nachricht an Prozessinstanz ${header.processInstanceId} nicht zustellbar: "
                        + "${exception.message}")
                .to("jms:queue:DLQ." + QUEUE);

        from("jms:queue:" + QUEUE)
                .routeId("cv-analyse")
                .log("Analyseanfrage empfangen: ${body}")
                // JSON aus der Sende-Aufgabe → Java-Objekt
                .unmarshal().json(JsonLibrary.Jackson, Analyseanfrage.class)
                // CV laden und von OpenAI analysieren lassen → Body: Liste der Skills
                .process(cvAnalyseProcessor)
                .log("Skills für Prozessinstanz ${header.processInstanceId}: ${body}")
                // Body für die REST-API von CIB seven bauen (Nachricht "ExtrahierteSkills", Variable "skills")
                .process(new ProzessNachrichtBody("ExtrahierteSkills", "skills"))
                // JMS-Header nicht als HTTP-Header an die Engine weitergeben
                .removeHeaders("JMS*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("{{skillmatcher.engine.message-url}}")
                .log("ExtrahierteSkills an Prozessinstanz ${header.processInstanceId} gesendet");
    }
}
