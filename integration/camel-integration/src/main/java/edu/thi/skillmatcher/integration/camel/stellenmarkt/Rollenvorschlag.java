// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.util.ArrayList;
import java.util.List;

// Eine passende Stelle in der Antwort des Stellenmarkts (Element <vorschlag> in <rollenvorschlaege>)
public class Rollenvorschlag {

    public Long stelleId;
    public String titel;
    public String unternehmen;
    public String ort;
    public String bereich;

    // Anteil der Soll-Skills, die der Kandidat mitbringt (0–100)
    public int passungProzent;

    // Elementnamen je Liste verschieden: Jackson XML erlaubt in einer Klasse keine zwei Listen mit gleichem Element
    @JacksonXmlElementWrapper(localName = "vorhandeneSkills")
    @JacksonXmlProperty(localName = "vorhandenerSkill")
    public List<String> vorhandeneSkills = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "fehlendeSkills")
    @JacksonXmlProperty(localName = "fehlenderSkill")
    public List<String> fehlendeSkills = new ArrayList<>();
}
