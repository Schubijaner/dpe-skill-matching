// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Zeitleiste der Nachrichten vom Prozess, darunter die Rohdaten zum Debuggen
import { Bell, Code2 } from 'lucide-react'
import { skillsAus } from '../api.js'

const BESCHRIFTUNG = {
  skillabfrage: 'Bitte um Eingabe deiner Skills',
  skillprofil: 'Skill-Profil zur Bestätigung',
  stellenvorschlaege: 'Stellenvorschläge',
  entwicklungsrollen: 'Entwicklungsrollen',
  roadmaps: 'Roadmaps',
}

function uhrzeit(zeitpunkt) {
  if (!zeitpunkt) return ''
  const datum = new Date(zeitpunkt)
  return Number.isNaN(datum.getTime()) ? zeitpunkt : datum.toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

export default function Verlauf({ nachrichten, sitzung }) {
  return (
    <section className="verlauf">
      <h3><Bell size={15} /> Nachrichten vom Prozess</h3>
      {nachrichten.length === 0 ? (
        <p className="hinweis-klein">Noch keine Nachrichten.</p>
      ) : (
        <ol className="zeitleiste">
          {[...nachrichten].reverse().map((n) => {
            const skills = n.typ === 'skillprofil' ? skillsAus(n) : []
            return (
              <li key={n.id}>
                <span className="zeitleiste-punkt" />
                <div className="zeitleiste-inhalt">
                  <span className="zeitleiste-titel">{BESCHRIFTUNG[n.typ] ?? n.typ}</span>
                  <span className="zeitleiste-zeit">{uhrzeit(n.zeitpunkt)}</span>
                  {skills.length > 0 && <span className="zeitleiste-text">{skills.join(', ')}</span>}
                </div>
              </li>
            )
          })}
        </ol>
      )}

      <details className="technik">
        <summary><Code2 size={14} /> Technische Details</summary>
        <dl>
          <dt>Kandidat-ID</dt><dd className="mono">{sitzung.kandidatId}</dd>
          <dt>Business Key</dt><dd className="mono">{sitzung.businessKey}</dd>
        </dl>
        <pre>{JSON.stringify(nachrichten, null, 2)}</pre>
      </details>
    </section>
  )
}
