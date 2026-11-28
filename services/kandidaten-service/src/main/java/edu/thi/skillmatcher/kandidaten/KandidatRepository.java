package edu.thi.skillmatcher.kandidaten;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

// Zugriff auf die Tabelle "Kandidat" (findById, persist, delete, ...)
@ApplicationScoped
public class KandidatRepository implements PanacheRepository<Kandidat> {
}
