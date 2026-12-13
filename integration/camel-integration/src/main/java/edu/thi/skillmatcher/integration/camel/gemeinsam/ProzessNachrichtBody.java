// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.gemeinsam;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

// Baut den Body für POST /engine-rest/message (wie "StartTempAlertProcessBody" in Vorlesung 10, Folie 38):
//
//   { "messageName": "<Nachricht>",
//     "processInstanceId": "<aus Header processInstanceId>",
//     "processVariables": { "<Variable>": { "value": "<Body als JSON-String>", "type": "String" } } }
//
// Korrelation per processInstanceId: Die Nachricht geht genau an die Instanz, die die Anfrage gesendet hat.
// Der Wert wird als JSON-String übergeben, weil die Prozesse ihn mit S(...) lesen (siehe servicevertrag.md).
// Wiederverwendbar für die weiteren Antwort-Routen (z.B. "Lernempfehlungen", "Rollenvorschlaege").
public class ProzessNachrichtBody implements Processor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String messageName;
    private final String variablenName;

    public ProzessNachrichtBody(String messageName, String variablenName) {
        this.messageName = messageName;
        this.variablenName = variablenName;
    }

    @Override
    public void process(Exchange exchange) throws Exception {
        String processInstanceId = exchange.getIn().getHeader("processInstanceId", String.class);
        String wertAlsJson = OBJECT_MAPPER.writeValueAsString(exchange.getIn().getBody());

        Map<String, Object> nachricht = Map.of(
                "messageName", messageName,
                "processInstanceId", processInstanceId,
                "processVariables", Map.of(
                        variablenName, Map.of("value", wertAlsJson, "type", "String")));

        exchange.getIn().setBody(OBJECT_MAPPER.writeValueAsString(nachricht));
    }
}
