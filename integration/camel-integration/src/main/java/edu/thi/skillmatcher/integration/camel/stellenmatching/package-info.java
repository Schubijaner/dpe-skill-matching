/**
 * Anbindung des Stellenmarkt-Systems (03 Stellen-Matching). Noch leer.
 *
 * <p>Fall 3 aus Vorlesung 07 (Rückantwort nötig) mit asynchronem Backend, daher zwei Routen:
 * <ul>
 *   <li>Queue {@code SkillMatcher_MatchingAnfrage_Stellenmarkt} → Stellenmarkt-System</li>
 *   <li>Queue {@code Stellenmarkt_Rollenvorschlaege_SkillMatcher} → Nachricht "Rollenvorschlaege" an die
 *       Prozessinstanz (Korrelation per processInstanceId)</li>
 * </ul>
 */
package edu.thi.skillmatcher.integration.camel.stellenmatching;
