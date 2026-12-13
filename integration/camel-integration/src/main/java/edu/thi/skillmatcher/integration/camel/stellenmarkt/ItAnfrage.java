// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Eingang 1 des Stellenmarkts: eine XML-Datei in der IT-Ablage, die Camel aus der JSON-Anfrage erzeugt hat:
//
//   <matchingAnfrage>
//     <processInstanceId>…</processInstanceId>
//     <kandidatId>1</kandidatId>
//     <skillProfilId>1</skillProfilId>
//     <wunschbereich>IT</wunschbereich>
//     <skills><skill>Java</skill><skill>SQL</skill></skills>
//   </matchingAnfrage>
//
// Klasse mit öffentlichen Feldern statt record: Jackson XML liest so auch leere Listen (<skills/>) zuverlässig.
@JacksonXmlRootElement(localName = "matchingAnfrage")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItAnfrage {

    public String processInstanceId;
    public Long kandidatId;
    public Long skillProfilId;
    public String wunschbereich;

    @JacksonXmlElementWrapper(localName = "skills")
    @JacksonXmlProperty(localName = "skill")
    public List<String> skills = new ArrayList<>();
}
