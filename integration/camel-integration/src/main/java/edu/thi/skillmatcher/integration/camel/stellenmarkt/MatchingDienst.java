// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

// Fachlogik des Stellenmarkts: vergleicht die Skills eines Kandidaten mit den Soll-Skills der Stellen im
// Wunschbereich. Kennt weder Dateien, Tabellen noch JMS, nur Stellen und Skills.
//
// Passung = Anteil der Soll-Skills einer Stelle, die der Kandidat mitbringt. Stellen ab der Mindestpassung
// werden vorgeschlagen, die besten zuerst.
@ApplicationScoped
public class MatchingDienst {

    @Inject
    StelleRepository stelleRepository;

    @ConfigProperty(name = "stellenmarkt.matching.mindestpassung")
    int mindestpassung;

    @ConfigProperty(name = "stellenmarkt.matching.max-vorschlaege")
    int maxVorschlaege;

    public List<Rollenvorschlag> passendeStellen(String wunschbereich, List<String> skills) {
        // Vergleich ohne Groß-/Kleinschreibung; die Schreibweisen hat der Skill-Profil-Service schon vereinheitlicht
        Set<String> vorhanden = skills.stream()
                .map(skill -> skill.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<Rollenvorschlag> vorschlaege = new ArrayList<>();
        for (Stelle stelle : stelleRepository.findByBereich(wunschbereich)) {
            Rollenvorschlag vorschlag = bewerten(stelle, vorhanden);
            if (vorschlag.passungProzent >= mindestpassung) {
                vorschlaege.add(vorschlag);
            }
        }
        vorschlaege.sort(Comparator.comparingInt((Rollenvorschlag v) -> v.passungProzent).reversed());
        return vorschlaege.size() > maxVorschlaege ? vorschlaege.subList(0, maxVorschlaege) : vorschlaege;
    }

    private Rollenvorschlag bewerten(Stelle stelle, Set<String> vorhanden) {
        Rollenvorschlag vorschlag = new Rollenvorschlag();
        vorschlag.stelleId = stelle.id;
        vorschlag.titel = stelle.titel;
        vorschlag.unternehmen = stelle.unternehmen;
        vorschlag.ort = stelle.ort;
        vorschlag.bereich = stelle.bereich;
        for (String sollSkill : stelle.sollSkills) {
            if (vorhanden.contains(sollSkill.toLowerCase(Locale.ROOT))) {
                vorschlag.vorhandeneSkills.add(sollSkill);
            } else {
                vorschlag.fehlendeSkills.add(sollSkill);
            }
        }
        vorschlag.passungProzent = stelle.sollSkills.isEmpty()
                ? 0
                : Math.round(100f * vorschlag.vorhandeneSkills.size() / stelle.sollSkills.size());
        return vorschlag;
    }
}
