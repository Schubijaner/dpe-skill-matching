// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.jboss.logging.Logger;

// Gemeinsamer Ablauf für beide Eingänge (IT-Ablage und Anfrage-Tabelle):
// passende Stellen ermitteln → Antwort mit derselben processInstanceId in die Antwort-Queue legen.
// Eine leere Liste ist eine gültige Antwort: Im Prozess führt sie zu "Keine passenden Stellen gefunden".
@ApplicationScoped
public class AnfrageBearbeitung {

    private static final Logger LOG = Logger.getLogger(AnfrageBearbeitung.class);

    @Inject
    MatchingDienst matchingDienst;

    @Inject
    AntwortSender antwortSender;

    public void beantworten(String processInstanceId, String wunschbereich, List<String> skills) throws Exception {
        List<Rollenvorschlag> vorschlaege = matchingDienst.passendeStellen(wunschbereich, skills);
        LOG.infof("Anfrage %s (Bereich %s, %d Skills): %d passende Stellen",
                processInstanceId, wunschbereich, skills.size(), vorschlaege.size());
        antwortSender.senden(new MatchingAntwort(processInstanceId, vorschlaege));
    }
}
