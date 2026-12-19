// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Aufrufe an das Web-App-Backend (AnfrageResource, http://localhost:8085/resources/anfrage).
// Der Browser spricht nie direkt mit der Engine oder den Services, sondern immer über dieses Backend.

const BASIS = '/resources/anfrage'

// Fehlertext aus der Antwort holen: 409 kommt als JSON {fehler}, sonst Text bzw. HTTP-Status
async function fehlerAus(antwort) {
  const text = await antwort.text()
  try {
    const json = JSON.parse(text)
    if (json.fehler) return json.fehler
  } catch {
    // kein JSON
  }
  if (antwort.status >= 500) {
    return `Serverfehler (HTTP ${antwort.status}). Läuft der Kandidaten-Service bzw. CIB seven? Details im Log der Web-App.`
  }
  return text || `HTTP ${antwort.status}`
}

async function pruefen(antwort) {
  if (!antwort.ok) {
    throw new Error(await fehlerAus(antwort))
  }
  return antwort.json()
}

// Formular abschicken: Kandidat anlegen, optional CV hochladen, Karriereplanungsprozess starten.
// Ergebnis: {kandidatId, businessKey, cvHochgeladen}
export async function profilAnfordern({ name, email, beruf, berufserfahrungJahre, cv }) {
  const formular = new FormData()
  formular.append('name', name)
  formular.append('email', email)
  formular.append('beruf', beruf)
  formular.append('berufserfahrungJahre', String(berufserfahrungJahre))
  if (cv) formular.append('cv', cv)
  return pruefen(await fetch(BASIS, { method: 'POST', body: formular }))
}

// Nachrichten, die der Prozess für den Kandidaten abgelegt hat, aufsteigend nach id.
// Element: {id, kandidatId, typ, inhalt, zeitpunkt}
export async function nachrichtenLaden(kandidatId) {
  const nachrichten = await pruefen(await fetch(`${BASIS}/${kandidatId}/nachrichten`))
  return [...nachrichten].sort((a, b) => a.id - b.id)
}

// Antwort auf "skillabfrage" → Engine-Nachricht "Skills"
export async function skillsSenden(kandidatId, skills) {
  return pruefen(await fetch(`${BASIS}/${kandidatId}/skills`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ skills }),
  }))
}

// Antwort auf "skillprofil" → Engine-Nachricht "Profilbestaetigung".
// skillBewertungen: [{name, level}] mit level 1–10, nur bei Bestätigung nötig
export async function profilBestaetigen(kandidatId, profilBestaetigt, skillBewertungen = []) {
  return pruefen(await fetch(`${BASIS}/${kandidatId}/profilbestaetigung`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ profilBestaetigt, skillBewertungen }),
  }))
}

// Inhalt einer Nachricht als Skill-Liste lesen (inhalt ist ein JSON-Array als String)
export function skillsAus(nachricht) {
  if (!nachricht?.inhalt) return []
  try {
    const wert = JSON.parse(nachricht.inhalt)
    return Array.isArray(wert) ? wert.map(String) : []
  } catch {
    return []
  }
}
