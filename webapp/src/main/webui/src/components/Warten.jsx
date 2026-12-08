// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Anzeige, solange der Prozess arbeitet und noch keine neue Nachricht für den Kandidaten abgelegt hat
import { Check, Loader2 } from 'lucide-react'

export default function Warten({ titel, text, schritte }) {
  return (
    <div className="warten">
      <div className="puls">
        <span className="puls-ring" />
        <span className="puls-ring puls-ring-2" />
        <span className="puls-kern"><Loader2 size={26} className="dreht" /></span>
      </div>
      <h2>{titel}</h2>
      <p className="unterzeile">{text}</p>
      {schritte && (
        <ul className="warte-schritte">
          {schritte.map((schritt, index) => {
            const letzter = index === schritte.length - 1
            return (
              <li key={schritt} className={letzter ? 'laeuft' : 'erledigt'}>
                {letzter ? <Loader2 size={15} className="dreht" /> : <Check size={15} strokeWidth={3} />}
                {schritt}
              </li>
            )
          })}
        </ul>
      )}
      <p className="hinweis-klein">Diese Seite aktualisiert sich automatisch.</p>
    </div>
  )
}
