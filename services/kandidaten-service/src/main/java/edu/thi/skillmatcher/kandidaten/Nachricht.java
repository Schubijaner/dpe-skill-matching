package edu.thi.skillmatcher.kandidaten;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

// Nachricht des Prozesses an einen Kandidaten (z.B. "skillabfrage").
// Die Web-App holt die Nachrichten hier ab.
@Entity
public class Nachricht extends PanacheEntity {

    public Long kandidatId;
    public String typ;

    @Column(columnDefinition = "TEXT")
    public String inhalt;

    public LocalDateTime zeitpunkt;
}
