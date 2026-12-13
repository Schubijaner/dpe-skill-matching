// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Matching-Anfrage auf ihrem Weg durch die Route "matching-anfrage":
//
// 1. Aus der Queue (JSON, Sende-Aufgabe "Matching-Anfrage senden" in 03):
//      {"processInstanceId": "…", "kandidatId": 1, "skillProfilId": 1, "wunschbereich": "IT"}
// 2. Content Enricher ergänzt "skills" aus dem Skill-Profil-Service.
// 3. Für IT als XML in die IT-Ablage (Annotationen unten bestimmen die Element-Namen):
//      <matchingAnfrage><processInstanceId>…</processInstanceId>…<skills><skill>Java</skill></skills></matchingAnfrage>
//
// Die XML-Annotationen wirken nur beim XML-Format. Beim JSON-Lesen gelten die Feldnamen.
@JacksonXmlRootElement(localName = "matchingAnfrage")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchingAnfrage {

    public String processInstanceId;
    public Long kandidatId;
    public Long skillProfilId;
    public String wunschbereich;

    @JacksonXmlElementWrapper(localName = "skills")
    @JacksonXmlProperty(localName = "skill")
    public List<String> skills = new ArrayList<>();
}
