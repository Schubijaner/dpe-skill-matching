package edu.thi.skillmatcher.integration.ki;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.context.ManagedExecutor;

// Eingang des KI-Adapters: http://localhost:8090/resources/analyseanfragen
// Aufrufer: Sende-Aufgabe "Analyseanfrage senden" (CIB seven, HTTP-Connector).
@Path("/analyseanfragen")
public class AnalyseanfrageResource {

    @Inject
    CvAnalyseService cvAnalyseService;

    @Inject
    ManagedExecutor executor;

    // Asynchron wie bei einer Queue: Die Anfrage wird nur angenommen (202 Accepted), die Analyse läuft
    // im Hintergrund. Das Ergebnis geht später als eigene Nachricht an den Prozess zurück.
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response annehmen(Analyseanfrage anfrage) {
        executor.runAsync(() -> cvAnalyseService.analysierenUndAntworten(anfrage));
        return Response.accepted().build();
    }
}
