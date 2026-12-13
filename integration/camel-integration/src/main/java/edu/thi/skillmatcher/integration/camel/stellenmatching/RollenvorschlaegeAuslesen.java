// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

// Trennt die Antwort des Stellenmarkts in die beiden Teile, die ProzessNachrichtBody erwartet:
// - Header "processInstanceId": an welche Prozessinstanz die Nachricht geht (Korrelation)
// - Body: nur die Liste der Vorschläge, sie wird zur Prozessvariable "rollenvorschlaege"
// Keine Vorschläge (<vorschlaege/>) ergibt eine leere Liste. Im Prozess heißt das "Keine passenden Stellen gefunden".
public class RollenvorschlaegeAuslesen implements Processor {

    @Override
    public void process(Exchange exchange) {
        MatchingAntwort antwort = exchange.getIn().getBody(MatchingAntwort.class);
        List<Rollenvorschlag> vorschlaege = antwort.vorschlaege == null ? List.of() : antwort.vorschlaege;

        exchange.getIn().setHeader("processInstanceId", antwort.processInstanceId);
        exchange.getIn().setBody(vorschlaege);
    }
}
