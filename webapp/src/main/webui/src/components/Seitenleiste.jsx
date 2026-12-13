// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Linke Spalte: Marke, Fortschritt im Prozess und die aktuelle Anfrage
import { Check, RotateCcw, Sparkles } from 'lucide-react'

const SCHRITTE = [
  { titel: 'Deine Daten', text: 'Kontakt, Erfahrung und optional dein CV' },
  { titel: 'Skills erfassen', text: 'Per KI aus dem CV oder selbst eingegeben' },
  { titel: 'Profil bestätigen', text: 'Prüfe dein aufbereitetes Skill-Profil' },
  { titel: 'Karriereziel', text: 'Bewerben oder weiterentwickeln' },
  // Beginn Vanessa (KI-generiert, Claude): Schritt für 03 Stellen-Matching
  { titel: 'Stellenvorschläge', text: 'Passende Stellen aus dem Stellenmarkt' },
  // Ende Vanessa
]

// Welcher Schritt gerade aktiv ist (Index in SCHRITTE)
function aktiverSchritt(phase) {
  switch (phase) {
    case 'start':
      return 0
    case 'bestaetigung':
      return 2
    case 'fertig':
      return 3
    // Beginn Vanessa (KI-generiert, Claude)
    case 'matching':
    case 'stellenvorschlaege':
      return 4
    // Ende Vanessa
    default:
      return 1
  }
}

export default function Seitenleiste({ phase, sitzung, onNeu }) {
  const aktiv = aktiverSchritt(phase)

  return (
    <aside className="seitenleiste">
      <div className="marke">
        <div className="marke-logo"><Sparkles size={20} /></div>
        <div>
          <div className="marke-name">Job Skill Matcher</div>
          <div className="marke-zusatz">Deine Karriere, datenbasiert geplant</div>
        </div>
      </div>

      <ol className="schritte">
        {SCHRITTE.map((schritt, index) => {
          const zustand = index < aktiv ? 'erledigt' : index === aktiv ? 'aktiv' : 'offen'
          return (
            <li key={schritt.titel} className={`schritt schritt-${zustand}`}>
              <span className="schritt-punkt">
                {zustand === 'erledigt' ? <Check size={14} strokeWidth={3} /> : index + 1}
              </span>
              <span className="schritt-text">
                <span className="schritt-titel">{schritt.titel}</span>
                <span className="schritt-beschreibung">{schritt.text}</span>
              </span>
            </li>
          )
        })}
      </ol>

      {sitzung && (
        <div className="sitzung">
          <div className="sitzung-zeile">
            <span className="sitzung-label">Angemeldet als</span>
            <span className="sitzung-wert">{sitzung.name ?? `Kandidat ${sitzung.kandidatId}`}</span>
          </div>
          <div className="sitzung-zeile">
            <span className="sitzung-label">Kandidat-ID</span>
            <span className="sitzung-wert mono">{sitzung.kandidatId}</span>
          </div>
          <button type="button" className="knopf knopf-geist knopf-klein" onClick={onNeu}>
            <RotateCcw size={14} /> Neue Anfrage
          </button>
        </div>
      )}
    </aside>
  )
}
