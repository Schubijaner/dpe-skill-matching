// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

// Zugriff auf die Tabelle "SkillProfil" (Panache im Repository Style, Vorlesung 05a)
@ApplicationScoped
public class SkillProfilRepository implements PanacheRepository<SkillProfil> {

    public List<SkillProfil> findByKandidat(Long kandidatId) {
        return list("kandidatId", kandidatId);
    }
}
