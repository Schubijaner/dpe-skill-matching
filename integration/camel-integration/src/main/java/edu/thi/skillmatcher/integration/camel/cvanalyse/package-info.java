/**
 * CV-Analyse (02 Skill-Profilerstellung, Sende-Aufgabe "Analyseanfrage senden").
 *
 * <p>Fall 3 aus Vorlesung 07 (Rückantwort nötig, synchrones Backend), daher eine Route:
 * Queue {@code SkillMatcher_Analyseanfrage_KIAnalysedienst} → KI-Analysedienst (OpenAI) → Nachricht
 * "ExtrahierteSkills" an die Prozessinstanz.
 */
package edu.thi.skillmatcher.integration.camel.cvanalyse;
