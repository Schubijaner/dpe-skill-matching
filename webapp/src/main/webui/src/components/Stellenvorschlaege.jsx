// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Ergebnis von 03 Stellen-Matching: Die Nachricht "stellenvorschlaege" (Sende-Aufgabe in 01) enthält die
// Rollenvorschläge des Stellenmarkts. Eine leere Liste heißt: keine passende Stelle im Wunschbereich.
import { Building2, MapPin, SearchX } from 'lucide-react'
import '../stellenMatching.css'

export default function Stellenvorschlaege({ vorschlaege, wunschbereich }) {
  if (vorschlaege.length === 0) {
    return (
      <div className="erfolg">
        <span className="erfolg-icon erfolg-icon-neutral"><SearchX size={28} /></span>
        <h1>Leider keine passenden Stellen</h1>
        <p className="unterzeile">
          Im Stellenmarkt gibt es {wunschbereich ? <>im Bereich <strong>{wunschbereich}</strong> </> : ''}
          aktuell keine Stelle, zu der genug deiner Skills passen.
        </p>
      </div>
    )
  }

  return (
    <>
      <header className="karte-kopf">
        <p className="ueberzeile">Stellen-Matching{wunschbereich ? ` · ${wunschbereich}` : ''}</p>
        <h1>{vorschlaege.length} passende {vorschlaege.length === 1 ? 'Stelle' : 'Stellen'} für dich</h1>
        <p className="unterzeile">
          Der Stellenmarkt hat dein Skill-Profil mit den Anforderungen der Stellen verglichen. Die beste Passung steht oben.
        </p>
      </header>

      <ol className="stellen">
        {vorschlaege.map((stelle) => (
          <li key={stelle.stelleId} className="stelle">
            <div className="stelle-kopf">
              <div>
                <h3 className="stelle-titel">{stelle.titel}</h3>
                <p className="stelle-meta">
                  <span><Building2 size={14} /> {stelle.unternehmen}</span>
                  <span><MapPin size={14} /> {stelle.ort}</span>
                </p>
              </div>
              <span className="passung">{stelle.passungProzent} %</span>
            </div>
            <div className="passung-balken" aria-hidden="true">
              <span style={{ width: `${stelle.passungProzent}%` }} />
            </div>
            <div className="chip-wolke">
              {stelle.vorhandeneSkills.map((skill) => <span key={skill} className="chip chip-erfolg">{skill}</span>)}
              {stelle.fehlendeSkills.map((skill) => (
                <span key={skill} className="chip chip-fehlt" title="Fehlt dir noch">{skill}</span>
              ))}
            </div>
          </li>
        ))}
      </ol>
    </>
  )
}
