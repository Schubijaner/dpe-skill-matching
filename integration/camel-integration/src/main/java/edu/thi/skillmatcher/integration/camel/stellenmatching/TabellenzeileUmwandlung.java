// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

// Datentransformation für Ziel 2 des Content-Based Routers: MatchingAnfrage → Zeile der Tabelle "matching_anfrage".
// Die SQL-Komponente setzt die Werte der Map in die benannten Parameter des Inserts ein (:#processInstanceId, …).
// Die Skill-Liste passt in keine einzelne Spalte und wird deshalb als JSON-Array-Text gespeichert.
public class TabellenzeileUmwandlung implements Processor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void process(Exchange exchange) throws Exception {
        MatchingAnfrage anfrage = exchange.getIn().getBody(MatchingAnfrage.class);

        // HashMap statt Map.of: einzelne Werte dürfen null sein (z.B. fehlender Wunschbereich)
        Map<String, Object> zeile = new HashMap<>();
        zeile.put("processInstanceId", anfrage.processInstanceId);
        zeile.put("kandidatId", anfrage.kandidatId);
        zeile.put("skillProfilId", anfrage.skillProfilId);
        zeile.put("wunschbereich", anfrage.wunschbereich);
        zeile.put("skills", OBJECT_MAPPER.writeValueAsString(anfrage.skills));

        exchange.getIn().setBody(zeile);
    }
}
