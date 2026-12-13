// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Antwort des Stellenmarkts aus der Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher (XML):
//
//   <rollenvorschlaege>
//     <processInstanceId>…</processInstanceId>
//     <vorschlaege><vorschlag>…</vorschlag></vorschlaege>
//   </rollenvorschlaege>
@JacksonXmlRootElement(localName = "rollenvorschlaege")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchingAntwort {

    public String processInstanceId;

    @JacksonXmlElementWrapper(localName = "vorschlaege")
    @JacksonXmlProperty(localName = "vorschlag")
    public List<Rollenvorschlag> vorschlaege = new ArrayList<>();
}
