// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.cvanalyse;

import dev.langchain4j.data.pdf.PdfFile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.jboss.logging.Logger;

// Camel-Processor der Route "cv-analyse": ruft das Backend (OpenAI über langchain4j) synchron auf.
// Eingang (Body): Analyseanfrage {processInstanceId, cvDokumentUrl}
// Ausgang (Body): Liste der Skills; Header "processInstanceId" für die Korrelation im Prozess.
@ApplicationScoped
public class CvAnalyseProcessor implements Processor {

    private static final Logger LOG = Logger.getLogger(CvAnalyseProcessor.class);

    @Inject
    CvAnalyseAssistent assistent;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public void process(Exchange exchange) {
        Analyseanfrage anfrage = exchange.getIn().getBody(Analyseanfrage.class);
        exchange.getIn().setHeader("processInstanceId", anfrage.processInstanceId());
        exchange.getIn().setBody(skillsErmitteln(anfrage));
    }

    private List<String> skillsErmitteln(Analyseanfrage anfrage) {
        try {
            byte[] pdf = cvLaden(anfrage.cvDokumentUrl());
            SkillListe ergebnis = assistent.analysieren(PdfFile.builder()
                    .base64Data(Base64.getEncoder().encodeToString(pdf))
                    .mimeType("application/pdf")
                    .build());
            return ergebnis.skills() == null ? List.of() : ergebnis.skills();
        } catch (Exception e) {
            // Fachlich: Der CV ist nicht auswertbar. Leere Liste → im Prozess greift die Eskalation
            // "CV nicht auswertbar" und der Kandidat wird nach seinen Skills gefragt.
            LOG.errorf(e, "CV-Analyse für Prozessinstanz %s fehlgeschlagen", anfrage.processInstanceId());
            return List.of();
        }
    }

    // Der CV liegt im Kandidaten-Service (cvDokumentUrl = GET .../kandidaten/{id}/cv)
    private byte[] cvLaden(String cvDokumentUrl) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(cvDokumentUrl)).GET().build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("CV nicht abrufbar, HTTP " + response.statusCode());
        }
        return response.body();
    }
}
