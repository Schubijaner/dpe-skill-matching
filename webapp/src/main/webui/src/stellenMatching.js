// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Aufrufe und Hilfsfunktionen für Karriereziel und Stellen-Matching (Prozess 01 → 03).
// Wie in api.js spricht der Browser nur mit dem Web-App-Backend (KarrierezielResource), nie direkt mit der Engine.

// Wunschbereiche, für die der Stellenmarkt Stellen führt. "IT" routet Camel in die IT-Ablage (XML-Datei),
// alle anderen in die Anfrage-Tabelle des Stellenmarkts (Content-Based Router).
export const WUNSCHBEREICHE = ['IT', 'Marketing', 'Finanzen', 'Vertrieb', 'Personal']

const BASIS = '/resources/karriereziel'
const MAX_VERSUCHE = 6
const WARTEZEIT_MS = 1500

const warten = (ms) => new Promise((fertig) => setTimeout(fertig, ms))

// Engine-Nachricht "Karriereziel" senden.
// Direkt nach der Profilbestätigung berechnet und speichert 02 noch das Skill-Profil. Erst danach wartet 01 an
// "Karriereziel empfangen". Bis dahin antwortet das Backend mit 409, dann versuchen wir es kurz darauf erneut.
export async function karrierezielSenden(kandidatId, karriereziel, wunschbereich) {
  for (let versuch = 1; ; versuch++) {
    const antwort = await fetch(`${BASIS}/${kandidatId}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ karriereziel, wunschbereich }),
    })
    if (antwort.ok) return antwort.json()
    if (antwort.status !== 409 || versuch >= MAX_VERSUCHE) {
      throw new Error(await fehlertext(antwort))
    }
    await warten(WARTEZEIT_MS)
  }
}

async function fehlertext(antwort) {
  const text = await antwort.text()
  try {
    return JSON.parse(text).fehler ?? text
  } catch {
    return text || `HTTP ${antwort.status}`
  }
}

// Inhalt der Nachricht "stellenvorschlaege" lesen: JSON-Array der Rollenvorschläge des Stellenmarkts.
// Element: {stelleId, titel, unternehmen, ort, bereich, passungProzent, vorhandeneSkills, fehlendeSkills}
export function stellenvorschlaegeAus(nachricht) {
  if (!nachricht?.inhalt) return []
  try {
    const wert = JSON.parse(nachricht.inhalt)
    return Array.isArray(wert) ? wert : []
  } catch {
    return []
  }
}
