package edu.thi.skillmatcher.kandidaten;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

// Geschäftslogik des Kandidaten-Service. Kennt weder REST noch den Prozess.
@ApplicationScoped
public class KandidatService {

    @Inject
    KandidatRepository kandidatRepository;

    @Inject
    NachrichtRepository nachrichtRepository;

    @Transactional
    public Kandidat anlegen(Kandidat kandidat) {
        kandidatRepository.persist(kandidat);
        return kandidat;
    }

    public Kandidat laden(Long id) {
        return kandidatRepository.findById(id);
    }

    // Löscht den Kandidaten samt seiner Nachrichten. Liefert false, wenn es ihn nicht gibt.
    @Transactional
    public boolean loeschen(Long id) {
        nachrichtRepository.deleteByKandidat(id);
        return kandidatRepository.deleteById(id);
    }

    @Transactional
    public Nachricht nachrichtAblegen(Long kandidatId, String typ, String inhalt) {
        Nachricht nachricht = new Nachricht();
        nachricht.kandidatId = kandidatId;
        nachricht.typ = typ;
        nachricht.inhalt = inhalt;
        nachricht.zeitpunkt = LocalDateTime.now();
        nachrichtRepository.persist(nachricht);
        return nachricht;
    }

    public List<Nachricht> nachrichtenLaden(Long kandidatId) {
        return nachrichtRepository.findByKandidat(kandidatId);
    }
}
