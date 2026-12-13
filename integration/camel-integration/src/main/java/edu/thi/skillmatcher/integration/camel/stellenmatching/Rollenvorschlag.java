// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.util.ArrayList;
import java.util.List;

// Eine passende Stelle aus der Antwort des Stellenmarkts.
// Gelesen als XML (<vorschlag>…<vorhandeneSkills><vorhandenerSkill>Java</vorhandenerSkill></vorhandeneSkills>…</vorschlag>),
// an den Prozess weitergegeben als JSON ({"titel": …, "vorhandeneSkills": ["Java"], …}).
@JsonIgnoreProperties(ignoreUnknown = true)
public class Rollenvorschlag {

    public Long stelleId;
    public String titel;
    public String unternehmen;
    public String ort;
    public String bereich;
    public int passungProzent;

    // Elementnamen je Liste verschieden: Jackson XML erlaubt in einer Klasse keine zwei Listen mit gleichem Element
    @JacksonXmlElementWrapper(localName = "vorhandeneSkills")
    @JacksonXmlProperty(localName = "vorhandenerSkill")
    public List<String> vorhandeneSkills = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "fehlendeSkills")
    @JacksonXmlProperty(localName = "fehlenderSkill")
    public List<String> fehlendeSkills = new ArrayList<>();
}
