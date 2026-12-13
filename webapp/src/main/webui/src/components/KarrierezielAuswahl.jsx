// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Auswahl des Karriereziels nach dem bestätigten Skill-Profil (Engine-Nachricht "Karriereziel" an 01).
// "Bewerben" braucht einen Wunschbereich, mit dem 03 Stellen-Matching beim Stellenmarkt sucht.
// "Weiterentwickeln" (Roadmap-Erstellung) ist noch nicht umgesetzt und deshalb nicht wählbar.
import { useState } from 'react'
import { ArrowRight, Compass, Loader2, TrendingUp } from 'lucide-react'
import { karrierezielSenden, WUNSCHBEREICHE } from '../stellenMatching.js'
import '../stellenMatching.css'

export default function KarrierezielAuswahl({ kandidatId, onGesendet }) {
  const [bewerben, setBewerben] = useState(false)
  const [wunschbereich, setWunschbereich] = useState(null)
  const [sendet, setSendet] = useState(false)
  const [fehler, setFehler] = useState(null)

  async function senden() {
    setSendet(true)
    setFehler(null)
    try {
      await karrierezielSenden(kandidatId, 'BEWERBEN', wunschbereich)
      onGesendet({ karriereziel: 'BEWERBEN', wunschbereich })
    } catch (e) {
      setFehler(e.message)
      setSendet(false)
    }
  }

  return (
    <>
      <div className="ziel-raster">
        <button
          type="button"
          className={`ziel ziel-waehlbar ${bewerben ? 'ziel-gewaehlt' : ''}`}
          onClick={() => setBewerben(true)}
          aria-pressed={bewerben}
        >
          <Compass size={22} />
          <span className="ziel-titel">Bewerben</span>
          <span className="ziel-text">Passende Stellen zu deinem Profil finden</span>
        </button>
        <div className="ziel ziel-bald">
          <TrendingUp size={22} />
          <span className="ziel-titel">Weiterentwickeln</span>
          <span className="ziel-text">Eine Lern-Roadmap zu deiner Zielrolle (bald verfügbar)</span>
        </div>
      </div>

      {bewerben && (
        <div className="wunschbereich">
          <span className="feld-label">In welchem Bereich suchst du?</span>
          <div className="chip-wolke">
            {WUNSCHBEREICHE.map((bereich) => (
              <button
                key={bereich}
                type="button"
                className={`chip chip-waehlbar ${wunschbereich === bereich ? 'chip-gewaehlt' : ''}`}
                onClick={() => setWunschbereich(bereich)}
                aria-pressed={wunschbereich === bereich}
              >
                {bereich}
              </button>
            ))}
          </div>
        </div>
      )}

      {fehler && <div className="banner banner-fehler" role="alert">{fehler}</div>}

      {bewerben && (
        <div className="aktionen">
          <button type="button" className="knopf knopf-primaer" onClick={senden} disabled={sendet || !wunschbereich}>
            {sendet ? <><Loader2 size={16} className="dreht" /> Wird gesendet …</> : <>Passende Stellen finden <ArrowRight size={16} /></>}
          </button>
        </div>
      )}
    </>
  )
}
