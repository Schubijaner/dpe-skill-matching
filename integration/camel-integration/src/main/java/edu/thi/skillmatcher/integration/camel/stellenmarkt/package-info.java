// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
/**
 * Stellenmarkt-Backend: simuliertes externes System für 03 Stellen-Matching. Liest Matching-Anfragen aus der
 * IT-Ablage (XML-Dateien) und der Tabelle "matching_anfrage", gleicht sie mit den Soll-Skills der Stellen ab und
 * schickt die Rollenvorschläge als XML in die JMS-Queue Stellenmarkt_Rollenvorschlaege_SkillMatcher.
 * <p>
 * Läuft im selben Programm wie die Camel-Routen, ist aber fachlich getrennt: Die Klassen hier kennen keine Routen
 * und werden von den Routen in {@code stellenmatching} nicht direkt aufgerufen. Der Austausch läuft nur über
 * IT-Ablage, Anfrage-Tabelle und Antwort-Queue.
 */
package edu.thi.skillmatcher.integration.camel.stellenmarkt;
