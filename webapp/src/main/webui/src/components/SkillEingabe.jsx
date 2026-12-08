// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Antwort auf die Nachricht "skillabfrage": Der Kandidat gibt seine Skills selbst ein (Engine-Nachricht "Skills")
import { useState } from 'react'
import { FileWarning, Loader2, PencilLine, Send } from 'lucide-react'
import { skillsSenden } from '../api.js'
import SkillEditor from './SkillEditor.jsx'

const GRUENDE = {
  ohneCv: {
    icon: PencilLine,
    titel: 'Welche Skills bringst du mit?',
    text: 'Gib deine fachlichen und methodischen Skills ein. Wir vereinheitlichen die Schreibweisen anschließend für dich.',
  },
  cvNichtAuswertbar: {
    icon: FileWarning,
    titel: 'Dein CV konnte nicht ausgewertet werden',
    text: 'Die KI hat in deinem Lebenslauf keine Skills erkannt. Bitte gib sie hier selbst ein.',
  },
  abgelehnt: {
    icon: PencilLine,
    titel: 'Passe deine Skills an',
    text: 'Wir haben deine bisherigen Skills übernommen. Entferne, was nicht passt, und ergänze, was fehlt.',
  },
}

export default function SkillEingabe({ kandidatId, vorschlag, grund, onGesendet }) {
  const [skills, setSkills] = useState(vorschlag)
  const [sendet, setSendet] = useState(false)
  const [fehler, setFehler] = useState(null)
  const { icon: Icon, titel, text } = GRUENDE[grund]

  async function senden() {
    setSendet(true)
    setFehler(null)
    try {
      await skillsSenden(kandidatId, skills)
      onGesendet()
    } catch (e) {
      setFehler(e.message)
      setSendet(false)
    }
  }

  return (
    <>
      <header className="karte-kopf">
        <p className="ueberzeile"><Icon size={14} /> Schritt 2 · Skills erfassen</p>
        <h1>{titel}</h1>
        <p className="unterzeile">{text}</p>
      </header>

      <SkillEditor skills={skills} onChange={setSkills} />
      <p className="hinweis-klein">Mit Enter oder Komma bestätigen. Du kannst auch eine ganze Liste einfügen.</p>

      {fehler && <div className="banner banner-fehler" role="alert">{fehler}</div>}

      <div className="aktionen">
        <span className="zaehler">{skills.length} {skills.length === 1 ? 'Skill' : 'Skills'}</span>
        <button type="button" className="knopf knopf-primaer" onClick={senden} disabled={sendet || skills.length === 0}>
          {sendet ? <><Loader2 size={18} className="dreht" /> Wird gesendet …</> : <>Skills senden <Send size={16} /></>}
        </button>
      </div>
    </>
  )
}
