// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Locale;
import java.util.Map;

// Fachliches Wissen des Skill-Profil-Service über Skills:
// - Schreibweisen: Verschiedene Bezeichnungen desselben Skills werden auf einen einheitlichen Namen abgebildet
//   ("js", "Javascript" → "JavaScript"). Nur so lassen sich Profile später mit Soll-Profilen von Stellen und
//   Rollen vergleichen.
// - Kategorien: Jeder bekannte Skill gehört zu einer Kategorie. Unbekannte Skills bleiben erhalten ("Sonstige").
// Der Katalog ist bewusst klein gehalten und kann jederzeit erweitert werden.
@ApplicationScoped
public class SkillKatalog {

    static final String SONSTIGE = "Sonstige";

    // Schreibweise (klein geschrieben) → einheitlicher Name
    private static final Map<String, String> SCHREIBWEISEN = Map.ofEntries(
            Map.entry("js", "JavaScript"),
            Map.entry("javascript", "JavaScript"),
            Map.entry("ts", "TypeScript"),
            Map.entry("typescript", "TypeScript"),
            Map.entry("py", "Python"),
            Map.entry("python", "Python"),
            Map.entry("java", "Java"),
            Map.entry("c#", "C#"),
            Map.entry("csharp", "C#"),
            Map.entry("c++", "C++"),
            Map.entry("cpp", "C++"),
            Map.entry("sql", "SQL"),
            Map.entry("postgres", "PostgreSQL"),
            Map.entry("postgresql", "PostgreSQL"),
            Map.entry("mysql", "MySQL"),
            Map.entry("aws", "AWS"),
            Map.entry("amazon web services", "AWS"),
            Map.entry("azure", "Azure"),
            Map.entry("microsoft azure", "Azure"),
            Map.entry("gcp", "Google Cloud"),
            Map.entry("google cloud", "Google Cloud"),
            Map.entry("google cloud platform", "Google Cloud"),
            Map.entry("docker", "Docker"),
            Map.entry("k8s", "Kubernetes"),
            Map.entry("kubernetes", "Kubernetes"),
            Map.entry("git", "Git"),
            Map.entry("ci/cd", "CI/CD"),
            Map.entry("cicd", "CI/CD"),
            Map.entry("ml", "Machine Learning"),
            Map.entry("machine learning", "Machine Learning"),
            Map.entry("ai", "Künstliche Intelligenz"),
            Map.entry("ki", "Künstliche Intelligenz"),
            Map.entry("artificial intelligence", "Künstliche Intelligenz"),
            Map.entry("künstliche intelligenz", "Künstliche Intelligenz"),
            Map.entry("scrum", "Scrum"),
            Map.entry("projektmanagement", "Projektmanagement"),
            Map.entry("project management", "Projektmanagement"),
            Map.entry("bpmn", "BPMN"),
            Map.entry("bpmn 2.0", "BPMN"),
            Map.entry("excel", "Excel"),
            Map.entry("ms excel", "Excel"),
            Map.entry("microsoft excel", "Excel"),
            Map.entry("power bi", "Power BI"),
            Map.entry("powerbi", "Power BI"),
            Map.entry("englisch", "Englisch"),
            Map.entry("english", "Englisch"),
            Map.entry("deutsch", "Deutsch"),
            Map.entry("german", "Deutsch"));

    // Einheitlicher Name → Kategorie
    private static final Map<String, String> KATEGORIEN = Map.ofEntries(
            Map.entry("JavaScript", "Programmiersprache"),
            Map.entry("TypeScript", "Programmiersprache"),
            Map.entry("Python", "Programmiersprache"),
            Map.entry("Java", "Programmiersprache"),
            Map.entry("C#", "Programmiersprache"),
            Map.entry("C++", "Programmiersprache"),
            Map.entry("SQL", "Datenbanken und Daten"),
            Map.entry("PostgreSQL", "Datenbanken und Daten"),
            Map.entry("MySQL", "Datenbanken und Daten"),
            Map.entry("Power BI", "Datenbanken und Daten"),
            Map.entry("AWS", "Cloud und DevOps"),
            Map.entry("Azure", "Cloud und DevOps"),
            Map.entry("Google Cloud", "Cloud und DevOps"),
            Map.entry("Docker", "Cloud und DevOps"),
            Map.entry("Kubernetes", "Cloud und DevOps"),
            Map.entry("Git", "Cloud und DevOps"),
            Map.entry("CI/CD", "Cloud und DevOps"),
            Map.entry("Machine Learning", "KI und Data Science"),
            Map.entry("Künstliche Intelligenz", "KI und Data Science"),
            Map.entry("Scrum", "Methoden"),
            Map.entry("Projektmanagement", "Methoden"),
            Map.entry("BPMN", "Methoden"),
            Map.entry("Excel", "Werkzeuge"),
            Map.entry("Englisch", "Sprachen"),
            Map.entry("Deutsch", "Sprachen"));

    // Einheitlicher Name zu einer Schreibweise. Unbekannte Skills behalten ihre Schreibweise.
    public String einheitlicherName(String skill) {
        return SCHREIBWEISEN.getOrDefault(skill.toLowerCase(Locale.ROOT), skill);
    }

    public String kategorie(String einheitlicherName) {
        return KATEGORIEN.getOrDefault(einheitlicherName, SONSTIGE);
    }
}
