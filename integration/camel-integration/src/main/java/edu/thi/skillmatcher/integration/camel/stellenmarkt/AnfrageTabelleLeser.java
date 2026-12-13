// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import org.jboss.logging.Logger;

// Eingang 2: liest die Zeilen mit Status NEU aus der Tabelle "matching_anfrage", die Camel für alle Wunschbereiche
// außer IT eingefügt hat. Nach dem Senden der Antwort wird die Zeile auf BEANTWORTET gesetzt.
@ApplicationScoped
public class AnfrageTabelleLeser {

    private static final Logger LOG = Logger.getLogger(AnfrageTabelleLeser.class);
    private static final TypeReference<List<String>> SKILL_LISTE = new TypeReference<>() {
    };

    @Inject
    MatchingAnfrageRepository matchingAnfrageRepository;

    @Inject
    AnfrageBearbeitung anfrageBearbeitung;

    @Inject
    ObjectMapper objectMapper;

    // Eine Transaktion je Durchlauf. Schlägt eine Zeile fehl, bleibt sie auf NEU und wird beim nächsten Mal
    // erneut versucht; die übrigen Zeilen werden trotzdem beantwortet.
    @Scheduled(every = "{stellenmarkt.abfrage-intervall}", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    @Transactional
    void neueZeilenVerarbeiten() {
        for (MatchingAnfrage anfrage : matchingAnfrageRepository.findNeue()) {
            try {
                List<String> skills = anfrage.skills == null ? List.of() : objectMapper.readValue(anfrage.skills, SKILL_LISTE);
                anfrageBearbeitung.beantworten(anfrage.processInstanceId, anfrage.wunschbereich, skills);
                anfrage.status = MatchingAnfrage.STATUS_BEANTWORTET;
            } catch (Exception e) {
                LOG.errorf(e, "Anfrage %d aus der Tabelle konnte nicht beantwortet werden, neuer Versuch folgt", anfrage.id);
            }
        }
    }
}
