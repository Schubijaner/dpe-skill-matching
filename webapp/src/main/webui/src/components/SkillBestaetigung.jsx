// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Antwort auf die Nachricht "skillprofil": Skills bestätigen oder ablehnen (Engine-Nachricht "Profilbestaetigung").
// Bei Ablehnung fragt der Prozess die Skills anschließend beim Kandidaten ab.
import { useState } from 'react'
import { Check, Loader2, PencilLine } from 'lucide-react'
import { profilBestaetigen } from '../api.js'

export default function SkillBestaetigung({ kandidatId, skills, onBestaetigt, onAbgelehnt }) {
  const [sendet, setSendet] = useState(null)
  const [fehler, setFehler] = useState(null)

  async function antworten(bestaetigt) {
    setSendet(bestaetigt ? 'ja' : 'nein')
    setFehler(null)
    try {
      await profilBestaetigen(kandidatId, bestaetigt)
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
          Passt alles, berechnen wir daraus dein Skill-Profil.
        </p>
      </header>

      <div className="chip-wolke">
        {skills.map((skill, index) => (
          <span key={skill} className="chip chip-erscheint" style={{ animationDelay: `${index * 35}ms` }}>
            {skill}
          </span>
        ))}
      </div>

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
