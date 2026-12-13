// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Profil bestätigt: Prozess 02 berechnet und speichert das Skill-Profil, danach wartet 01 auf "Karriereziel".
// Beginn Vanessa (KI-generiert, Claude): Die Auswahl des Karriereziels kommt als children (KarrierezielAuswahl).
import { PartyPopper } from 'lucide-react'

export default function Fertig({ skills, children }) {
// Ende Vanessa
  return (
    <>
      <div className="erfolg">
        <span className="erfolg-icon"><PartyPopper size={28} /></span>
        <h1>Dein Skill-Profil steht!</h1>
        <p className="unterzeile">
          Wir berechnen jetzt deine Erfahrungsstufe und ordnen deine {skills.length} Skills Kategorien zu.
        </p>
      </div>

      <div className="chip-wolke chip-wolke-zentriert">
        {skills.map((skill) => <span key={skill} className="chip chip-erfolg">{skill}</span>)}
      </div>

      <div className="trenner"><span>Als Nächstes</span></div>

      {/* Beginn Vanessa (KI-generiert, Claude): Platzhalter durch die Karriereziel-Auswahl ersetzt */}
      {children}
      {/* Ende Vanessa */}
    </>
  )
}
