package edu.thi.skillmatcher.kandidaten;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

// JPA-Entity: wird von Hibernate als Tabelle "Kandidat" angelegt.
// PanacheEntity liefert die id; öffentliche Felder statt Getter/Setter.
@Entity
public class Kandidat extends PanacheEntity {

    public String name;
    public String email;
    public Integer berufserfahrungJahre;
    public String cvDokumentUrl;
}
