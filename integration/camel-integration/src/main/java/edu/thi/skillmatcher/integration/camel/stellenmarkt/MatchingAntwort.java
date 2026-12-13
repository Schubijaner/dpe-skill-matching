// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Antwort des Stellenmarkts, die als XML-Text in die Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher geht:
//
//   <rollenvorschlaege>
//     <processInstanceId>…</processInstanceId>
//     <vorschlaege>
//       <vorschlag><stelleId>3</stelleId><titel>Backend-Entwickler/in</titel>…</vorschlag>
//     </vorschlaege>
//   </rollenvorschlaege>
//
// Die processInstanceId kommt unverändert aus der Anfrage zurück. Camel braucht sie, um die Antwort genau der
// wartenden Prozessinstanz zuzustellen (Korrelation).
@JacksonXmlRootElement(localName = "rollenvorschlaege")
public class MatchingAntwort {

    public String processInstanceId;

    @JacksonXmlElementWrapper(localName = "vorschlaege")
    @JacksonXmlProperty(localName = "vorschlag")
    public List<Rollenvorschlag> vorschlaege = new ArrayList<>();

    public MatchingAntwort() {
    }

    public MatchingAntwort(String processInstanceId, List<Rollenvorschlag> vorschlaege) {
        this.processInstanceId = processInstanceId;
        this.vorschlaege = vorschlaege;
    }
}
