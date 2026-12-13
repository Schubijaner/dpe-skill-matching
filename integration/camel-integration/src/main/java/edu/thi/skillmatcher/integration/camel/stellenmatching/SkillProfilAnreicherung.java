// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmatching;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

// Content Enricher (Integrationspattern): Der Prozess schickt nur die skillProfilId. Der Stellenmarkt braucht für
// das Matching aber die Skills. Dieser Processor holt das Skill-Profil vom Skill-Profil-Service
// (GET /skillprofile/{id}) und schreibt die Skill-Namen in die Anfrage.
//
// So bleibt die Nachricht aus dem Prozess klein (Servicevertrag unverändert) und der Stellenmarkt muss den
// Skill-Profil-Service der Plattform nicht kennen.
//
// Eingang (Body): MatchingAnfrage ohne Skills
// Ausgang (Body): MatchingAnfrage mit Skills; Header "processInstanceId" und "wunschbereich" für Routing und Log.
@ApplicationScoped
public class SkillProfilAnreicherung implements Processor {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @ConfigProperty(name = "skillmatcher.skillprofil.url")
    String skillProfilUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        MatchingAnfrage anfrage = exchange.getIn().getBody(MatchingAnfrage.class);
        anfrage.skills = skillsLaden(anfrage.skillProfilId);

        exchange.getIn().setHeader("processInstanceId", anfrage.processInstanceId);
        exchange.getIn().setHeader("wunschbereich", anfrage.wunschbereich);
        exchange.getIn().setBody(anfrage);
    }

    // Antwort des Skill-Profil-Service: {id, kandidatId, …, skills: [{name, kategorie}, …]} → nur die Namen
    private List<String> skillsLaden(Long skillProfilId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(skillProfilUrl + "/" + skillProfilId)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Skill-Profil " + skillProfilId + " nicht abrufbar, HTTP " + response.statusCode());
        }
        List<String> skills = new ArrayList<>();
        for (JsonNode skill : objectMapper.readTree(response.body()).path("skills")) {
            skills.add(skill.path("name").asText());
        }
        return skills;
    }
}
