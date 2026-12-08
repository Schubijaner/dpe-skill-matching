// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Profil bestätigt: Prozess 02 berechnet und speichert das Skill-Profil, danach wartet 01 auf "Karriereziel".
// Die Auswahl des Karriereziels bietet das Web-App-Backend noch nicht an.
import { Compass, PartyPopper, TrendingUp } from 'lucide-react'

export default function Fertig({ skills }) {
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

      <div className="ziel-raster">
        <div className="ziel ziel-bald">
          <Compass size={22} />
          <span className="ziel-titel">Bewerben</span>
          <span className="ziel-text">Passende Stellen zu deinem Profil finden</span>
        </div>
        <div className="ziel ziel-bald">
          <TrendingUp size={22} />
          <span className="ziel-titel">Weiterentwickeln</span>
          <span className="ziel-text">Eine Lern-Roadmap zu deiner Zielrolle</span>
        </div>
      </div>
      <p className="hinweis-klein zentriert">Die Auswahl des Karriereziels ist bald verfügbar.</p>
    </>
  )
}
