package edu.thi.skillmatcher.kandidaten;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;

// REST-Wrapper um den KandidatService: http://localhost:8081/resources/kandidaten
// Aufrufer: Web-App (anlegen, Nachrichten lesen) und CIB seven per HTTP-Connector (laden, löschen, Nachricht ablegen).
@Path("/kandidaten")
@Produces(MediaType.APPLICATION_JSON)
public class KandidatResource {

    @Inject
    KandidatService kandidatService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Kandidat anlegen(Kandidat kandidat) {
        return kandidatService.anlegen(kandidat);
    }

    @GET
    @Path("/{id}")
    public Kandidat laden(@PathParam("id") Long id) {
        Kandidat kandidat = kandidatService.laden(id);
        if (kandidat == null) {
            throw new NotFoundException("Kandidat " + id + " nicht gefunden");
        }
        return kandidat;
    }

    @DELETE
    @Path("/{id}")
    public void loeschen(@PathParam("id") Long id) {
        if (!kandidatService.loeschen(id)) {
            throw new NotFoundException("Kandidat " + id + " nicht gefunden");
        }
    }

    // CV als PDF hochladen (Web-App). Die Adresse dieses Aufrufs wird als cvDokumentUrl gespeichert,
    // darüber holt die Camel-Route "cv-analyse" den CV später ab.
    @POST
    @Path("/{id}/cv")
    @Consumes("application/pdf")
    public void cvHochladen(@PathParam("id") Long id, byte[] pdf, @Context UriInfo uriInfo) {
        String cvDokumentUrl = uriInfo.getAbsolutePath().toString();
        if (!kandidatService.cvSpeichern(id, pdf, cvDokumentUrl)) {
            throw new NotFoundException("Kandidat " + id + " nicht gefunden");
        }
    }

    @GET
    @Path("/{id}/cv")
    @Produces("application/pdf")
    public byte[] cvLaden(@PathParam("id") Long id) {
        byte[] pdf = kandidatService.cvLaden(id);
        if (pdf == null) {
            throw new NotFoundException("Kein CV für Kandidat " + id);
        }
        return pdf;
    }

    // Kein @Consumes: Der HTTP-Connector sendet z.B. bei "skillabfrage" gar keinen Body.
    @POST
    @Path("/{id}/nachrichten/{typ}")
    public Nachricht nachrichtAblegen(@PathParam("id") Long id, @PathParam("typ") String typ, String inhalt) {
        return kandidatService.nachrichtAblegen(id, typ, inhalt);
    }

    @GET
    @Path("/{id}/nachrichten")
    public List<Nachricht> nachrichtenLaden(@PathParam("id") Long id) {
        return kandidatService.nachrichtenLaden(id);
    }
}
