// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import jakarta.persistence.Embeddable;

// Ein Skill im Skill-Profil. @Embeddable: hat keine eigene Identität, sondern gehört immer zu genau einem
// Skill-Profil. JPA legt dafür die Tabelle "SkillProfil_skills" mit Fremdschlüssel auf das Profil an.
@Embeddable
public class Skill {

    public String name;
    public String kategorie;

    // Selbsteinschätzung des Kandidaten, 1 (Grundkenntnisse) bis 10 (Expertenwissen).
    // Bei Profilen von vor der Einführung der Bewertung leer (null).
    public Integer level;

    public Skill() {
    }

    public Skill(String name, String kategorie, Integer level) {
        this.name = name;
        this.kategorie = kategorie;
        this.level = level;
    }
}
