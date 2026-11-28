package edu.thi.skillmatcher.integration.ki;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.pdf.PdfFile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

// Ablauf im KI-Adapter: CV laden → OpenAI analysiert → Ergebnis als Nachricht an den Prozess.
@ApplicationScoped
public class CvAnalyseService {

    private static final Logger LOG = Logger.getLogger(CvAnalyseService.class);

    @Inject
    CvAnalyseAssistent assistent;

    @RestClient
    ProzessEngineClient engine;

    @Inject
    ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void analysierenUndAntworten(Analyseanfrage anfrage) {
        List<String> skills;
        try {
            byte[] pdf = cvLaden(anfrage.cvDokumentUrl());
            SkillListe ergebnis = assistent.analysieren(PdfFile.builder()
                    .base64Data(Base64.getEncoder().encodeToString(pdf))
                    .mimeType("application/pdf")
                    .build());
            skills = ergebnis.skills() == null ? List.of() : ergebnis.skills();
        } catch (Exception e) {
            // Fachlich: Der CV ist nicht auswertbar. Leere Liste → im Prozess greift die Eskalation
            // "CV nicht auswertbar" und der Kandidat wird nach seinen Skills gefragt.
            LOG.errorf(e, "CV-Analyse für Prozessinstanz %s fehlgeschlagen", anfrage.processInstanceId());
            skills = List.of();
        }
        antworten(anfrage.processInstanceId(), skills);
    }

    private byte[] cvLaden(String cvDokumentUrl) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(cvDokumentUrl)).GET().build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("CV nicht abrufbar, HTTP " + response.statusCode());
        }
        return response.body();
    }

    // Nachricht "ExtrahierteSkills" an genau die wartende Prozessinstanz (Korrelation über die processInstanceId).
    // Mehrere Versuche: Die Antwort kann schneller sein als die Engine, die ihre Transaktion erst noch
    // abschließen muss, bevor die Empfangsaufgabe auf Nachrichten wartet.
    private void antworten(String processInstanceId, List<String> skills) {
        Map<String, Object> nachricht = Map.of(
                "messageName", "ExtrahierteSkills",
                "processInstanceId", processInstanceId,
                "processVariables", Map.of(
                        "skills", Map.of("value", alsJson(skills), "type", "String")));

        for (int versuch = 1; versuch <= 5; versuch++) {
            try {
                engine.nachrichtSenden(nachricht);
                LOG.infof("ExtrahierteSkills an Prozessinstanz %s gesendet: %s", processInstanceId, skills);
                return;
            } catch (Exception e) {
                LOG.warnf("Versuch %d: Nachricht an Prozessinstanz %s nicht zustellbar (%s)",
                        versuch, processInstanceId, e.getMessage());
                pause();
            }
        }
        LOG.errorf("ExtrahierteSkills an Prozessinstanz %s endgültig nicht zustellbar", processInstanceId);
    }

    private String alsJson(List<String> skills) {
        try {
            return objectMapper.writeValueAsString(skills);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private void pause() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
