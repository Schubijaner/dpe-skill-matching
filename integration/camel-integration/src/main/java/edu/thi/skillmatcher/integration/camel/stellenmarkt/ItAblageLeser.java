// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

// Eingang 1: liest die XML-Dateien, die Camel für den Wunschbereich IT in der IT-Ablage abgelegt hat.
// Verarbeitete Dateien wandern in den Ordner "verarbeitet", damit sie nicht doppelt beantwortet werden.
// Dateien, die nicht gelesen werden können, landen dort mit dem Präfix "fehler-".
@ApplicationScoped
public class ItAblageLeser {

    private static final Logger LOG = Logger.getLogger(ItAblageLeser.class);

    private final XmlMapper xmlMapper = new XmlMapper();

    @Inject
    AnfrageBearbeitung anfrageBearbeitung;

    @ConfigProperty(name = "stellenmarkt.it.eingang")
    Path eingang;

    @ConfigProperty(name = "stellenmarkt.it.verarbeitet")
    Path verarbeitet;

    @Scheduled(every = "{stellenmarkt.abfrage-intervall}", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void neueDateienVerarbeiten() throws IOException {
        Files.createDirectories(eingang);
        Files.createDirectories(verarbeitet);
        for (Path datei : xmlDateien()) {
            verarbeiten(datei);
        }
    }

    // Nur fertige *.xml-Dateien: Camel schreibt zuerst in eine .tmp-Datei und benennt sie erst am Ende um
    private List<Path> xmlDateien() throws IOException {
        try (Stream<Path> dateien = Files.list(eingang)) {
            return dateien.filter(d -> d.getFileName().toString().endsWith(".xml")).sorted().toList();
        }
    }

    private void verarbeiten(Path datei) throws IOException {
        String dateiname = datei.getFileName().toString();
        try {
            ItAnfrage anfrage = xmlMapper.readValue(datei.toFile(), ItAnfrage.class);
            List<String> skills = anfrage.skills == null ? List.of() : anfrage.skills;
            anfrageBearbeitung.beantworten(anfrage.processInstanceId, anfrage.wunschbereich, skills);
            Files.move(datei, verarbeitet.resolve(dateiname), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.errorf(e, "Datei %s ist keine gültige Matching-Anfrage", dateiname);
            Files.move(datei, verarbeitet.resolve("fehler-" + dateiname), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            // z.B. ActiveMQ nicht erreichbar: Datei bleibt liegen und wird beim nächsten Durchlauf erneut versucht
            LOG.errorf(e, "Anfrage aus %s konnte nicht beantwortet werden, neuer Versuch folgt", dateiname);
        }
    }
}
