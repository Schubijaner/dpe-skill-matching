// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
/**
 * Anbindung des Stellenmarkt-Systems (03 Stellen-Matching).
 *
 * <p>Fall 3 aus Vorlesung 07 (Rückantwort nötig) mit asynchronem Backend, daher zwei Routen:
 * <ul>
 *   <li>{@link edu.thi.skillmatcher.integration.camel.stellenmatching.MatchingAnfrageRoute}: Queue
 *       {@code SkillMatcher_MatchingAnfrage_Stellenmarkt} → Skills anreichern (Content Enricher) → Content-Based
 *       Router: Wunschbereich IT als XML-Datei in die IT-Ablage, sonst als Zeile in die Tabelle
 *       {@code matching_anfrage}</li>
 *   <li>{@link edu.thi.skillmatcher.integration.camel.stellenmatching.RollenvorschlaegeRoute}: Queue
 *       {@code Stellenmarkt_Rollenvorschlaege_SkillMatcher} → XML nach JSON → Nachricht "Rollenvorschlaege" an die
 *       Prozessinstanz (Korrelation per processInstanceId)</li>
 * </ul>
 *
 * <p>Das simulierte Stellenmarkt-System selbst liegt im Paket
 * {@code edu.thi.skillmatcher.integration.camel.stellenmarkt}.
 */
package edu.thi.skillmatcher.integration.camel.stellenmatching;
