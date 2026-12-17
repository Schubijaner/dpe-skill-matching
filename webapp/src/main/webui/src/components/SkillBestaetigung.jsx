// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Antwort auf die Nachricht "skillprofil": Skills selbst einstufen (1–10) und bestätigen oder ablehnen
// (Engine-Nachricht "Profilbestaetigung" mit profilBestaetigt und skillBewertungen).
// Bei Ablehnung fragt der Prozess die Skills anschließend beim Kandidaten ab.
// Nur UI-Logik: Ob die Level gültig sind, prüft der Skill-Profil-Service.
import { useState } from 'react'
import { Check, Loader2, PencilLine } from 'lucide-react'
import { profilBestaetigen } from '../api.js'

export default function SkillBestaetigung({ kandidatId, skills, onBestaetigt, onAbgelehnt }) {
  const [level, setLevel] = useState(() => Object.fromEntries(skills.map((skill) => [skill, 5])))
  const [sendet, setSendet] = useState(null)
  const [fehler, setFehler] = useState(null)

  async function antworten(bestaetigt) {
    setSendet(bestaetigt ? 'ja' : 'nein')
    setFehler(null)
    try {
      const skillBewertungen = skills.map((name) => ({ name, level: level[name] }))
      await profilBestaetigen(kandidatId, bestaetigt, skillBewertungen)
      if (bestaetigt) onBestaetigt()
      else onAbgelehnt()
    } catch (e) {
      setFehler(e.message)
      setSendet(null)
    }
  }

  return (
    <>
      <header className="karte-kopf">
        <p className="ueberzeile">Schritt 3 · Profil bestätigen</p>
        <h1>Stimmen diese Skills?</h1>
        <p className="unterzeile">
          Wir haben deine Skills aufbereitet, also Schreibweisen vereinheitlicht und Duplikate entfernt.
          Schätze jeden Skill von 1 (Grundkenntnisse) bis 10 (Experte) ein.
        </p>
      </header>

      <ul className="skill-bewertung">
        {skills.map((skill) => (
          <li key={skill}>
            <label htmlFor={`level-${skill}`}>{skill}</label>
            <input
              id={`level-${skill}`}
              type="range"
              min={1}
              max={10}
              value={level[skill]}
              disabled={sendet !== null}
              onChange={(e) => setLevel({ ...level, [skill]: Number(e.target.value) })}
            />
            <strong>{level[skill]}</strong>
          </li>
        ))}
      </ul>

      {fehler && <div className="banner banner-fehler" role="alert">{fehler}</div>}

      <div className="aktionen">
        <button type="button" className="knopf knopf-sekundaer" onClick={() => antworten(false)} disabled={sendet !== null}>
          {sendet === 'nein' ? <Loader2 size={16} className="dreht" /> : <PencilLine size={16} />} Anpassen
        </button>
        <button type="button" className="knopf knopf-primaer" onClick={() => antworten(true)} disabled={sendet !== null}>
          {sendet === 'ja' ? <Loader2 size={16} className="dreht" /> : <Check size={16} strokeWidth={3} />} Passt so
        </button>
      </div>
    </>
  )
}
