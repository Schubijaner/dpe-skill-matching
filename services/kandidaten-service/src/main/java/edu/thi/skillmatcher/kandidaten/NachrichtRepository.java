package edu.thi.skillmatcher.kandidaten;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

// Zugriff auf die Tabelle "Nachricht"
@ApplicationScoped
public class NachrichtRepository implements PanacheRepository<Nachricht> {

    public List<Nachricht> findByKandidat(Long kandidatId) {
        return list("kandidatId", kandidatId);
    }

    public long deleteByKandidat(Long kandidatId) {
        return delete("kandidatId", kandidatId);
    }
}
