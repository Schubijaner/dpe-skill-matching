// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Geschäftslogik des Skill-Profil-Service. Kennt weder REST noch den Prozess.
// Normalisieren und Berechnen sind zustandslos, nur "speichern" schreibt in die Datenbank.
@ApplicationScoped
public class SkillProfilService {

    @Inject
    SkillProfilRepository skillProfilRepository;

    @Inject
    SkillKatalog katalog;

    // Bringt Skills in eine einheitliche Form:
    // Leerzeichen bereinigen, leere Einträge weglassen, Schreibweisen vereinheitlichen und doppelte Skills
    // entfernen (Groß-/Kleinschreibung egal). Die Reihenfolge der ersten Nennung bleibt erhalten.
    public List<String> normalisieren(List<String> skills) {
        Map<String, String> eindeutig = new LinkedHashMap<>();
        for (String skill : skills) {
            if (skill == null) {
                continue;
            }
            String bereinigt = skill.trim().replaceAll("\\s+", " ");
            if (bereinigt.isEmpty()) {
                continue;
            }
            String name = katalog.einheitlicherName(bereinigt);
            eindeutig.putIfAbsent(name.toLowerCase(Locale.ROOT), name);
        }
        return new ArrayList<>(eindeutig.values());
    }

    // Selbsteinschätzung eines Skills: 1 = Grundkenntnisse … 10 = Expertenwissen
    static final int MIN_LEVEL = 1;
    static final int MAX_LEVEL = 10;

    // Berechnet das Skill-Profil aus den bestätigten, selbst eingestuften Skills und der Berufserfahrung.
    // Wird nicht gespeichert: Das macht der Prozess erst im nächsten Schritt ("Skill-Profil speichern").
    public SkillProfil berechnen(Berechnungsanfrage anfrage) {
        SkillProfil profil = new SkillProfil();
        profil.berufserfahrungJahre = anfrage.berufserfahrungJahre();
        profil.erfahrungsstufe = erfahrungsstufe(anfrage.berufserfahrungJahre());
        for (Skill eingabe : anfrage.skills()) {
            if (eingabe.level == null || eingabe.level < MIN_LEVEL || eingabe.level > MAX_LEVEL) {
                throw new IllegalArgumentException("Level von " + eingabe.name + " muss zwischen "
                        + MIN_LEVEL + " und " + MAX_LEVEL + " liegen");
            }
            profil.skills.add(new Skill(eingabe.name, katalog.kategorie(eingabe.name), eingabe.level));
        }
        return profil;
    }

    @Transactional
    public SkillProfil speichern(SkillProfil profil) {
        profil.id = null;   // Die id vergibt die Datenbank
        profil.erstelltAm = LocalDateTime.now();
        skillProfilRepository.persist(profil);
        return profil;
    }

    public SkillProfil laden(Long id) {
        return skillProfilRepository.findById(id);
    }

    public List<SkillProfil> ladenFuerKandidat(Long kandidatId) {
        return skillProfilRepository.findByKandidat(kandidatId);
    }

    // 0–2 Jahre: Junior, 3–5 Jahre: Professional, ab 6 Jahren: Senior
    static String erfahrungsstufe(int berufserfahrungJahre) {
        if (berufserfahrungJahre < 3) {
            return "JUNIOR";
        }
        if (berufserfahrungJahre < 6) {
            return "PROFESSIONAL";
        }
        return "SENIOR";
    }
}
