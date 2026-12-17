// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

// REST-Wrapper um den SkillProfilService: http://localhost:8082/resources/skillprofile
// Aufrufer: CIB seven per HTTP-Connector aus 02 Skill-Profilerstellung (Fall 1 aus Vorlesung 07: eigener
// Microservice, der logisch zum Fachprozess gehört, deshalb direkter synchroner Aufruf aus der Service-Aufgabe).
@Path("/skillprofile")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SkillProfilResource {

    @Inject
    SkillProfilService skillProfilService;

    // Service-Aufgabe "Skills normalisieren": JSON-Array rein, normalisiertes JSON-Array raus
    @POST
    @Path("/normalisierung")
    public List<String> normalisieren(List<String> skills) {
        if (skills == null) {
            throw new BadRequestException("Es wurde keine Skill-Liste übergeben");
        }
        return skillProfilService.normalisieren(skills);
    }

    // Service-Aufgabe "Skill-Profil berechnen": {berufserfahrungJahre, skills: [{name, level}]} rein, Skill-Profil raus.
    // Wrapper um den SkillProfilService (Vorlesung 06): delegiert nur.
    @POST
    @Path("/berechnung")
    public SkillProfil berechnen(Berechnungsanfrage anfrage) {
        if (anfrage == null || anfrage.berufserfahrungJahre() == null || anfrage.skills() == null) {
            throw new BadRequestException("berufserfahrungJahre und skills sind Pflichtangaben");
        }
        // Die Prüfung der Level ist Geschäftslogik und liegt im Service. Hier wird nur der Fehler als 400 nach außen gegeben.
        try {
            return skillProfilService.berechnen(anfrage);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    // Service-Aufgabe "Skill-Profil speichern": berechnetes Profil + kandidatId rein, gespeichertes Profil mit id raus
    @POST
    public SkillProfil speichern(SkillProfil profil) {
        if (profil == null || profil.kandidatId == null) {
            throw new BadRequestException("Das Skill-Profil braucht eine kandidatId");
        }
        return skillProfilService.speichern(profil);
    }

    @GET
    @Path("/{id}")
    public SkillProfil laden(@PathParam("id") Long id) {
        SkillProfil profil = skillProfilService.laden(id);
        if (profil == null) {
            throw new NotFoundException("Skill-Profil " + id + " nicht gefunden");
        }
        return profil;
    }

    // Alle Skill-Profile eines Kandidaten: GET /skillprofile?kandidatId=...
    @GET
    public List<SkillProfil> ladenFuerKandidat(@QueryParam("kandidatId") Long kandidatId) {
        if (kandidatId == null) {
            throw new BadRequestException("Query-Parameter kandidatId fehlt");
        }
        return skillProfilService.ladenFuerKandidat(kandidatId);
    }
}
