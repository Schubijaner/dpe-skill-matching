// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Eingabefeld für Skills als Chips: Enter oder Komma fügt hinzu, Rücktaste entfernt den letzten,
// eingefügte Listen (Komma oder Zeilenumbruch) werden aufgeteilt.
import { useRef, useState } from 'react'
import { X } from 'lucide-react'

function aufteilen(text) {
  return text.split(/[\n,;]/).map((s) => s.trim()).filter((s) => s.length > 0)
}

export default function SkillEditor({ skills, onChange }) {
  const [entwurf, setEntwurf] = useState('')
  const feld = useRef(null)

  function hinzufuegen(neue) {
    const vorhanden = new Set(skills.map((s) => s.toLowerCase()))
    const ergebnis = [...skills]
    for (const skill of neue) {
      if (!vorhanden.has(skill.toLowerCase())) {
        vorhanden.add(skill.toLowerCase())
        ergebnis.push(skill)
      }
    }
    onChange(ergebnis)
  }

  function uebernehmen() {
    if (entwurf.trim()) hinzufuegen(aufteilen(entwurf))
    setEntwurf('')
  }

  function taste(event) {
    if (event.key === 'Enter' || event.key === ',') {
      event.preventDefault()
      uebernehmen()
    } else if (event.key === 'Backspace' && entwurf === '' && skills.length > 0) {
      onChange(skills.slice(0, -1))
    }
  }

  function einfuegen(event) {
    const text = event.clipboardData.getData('text')
    if (/[\n,;]/.test(text)) {
      event.preventDefault()
      hinzufuegen(aufteilen(entwurf + text))
      setEntwurf('')
    }
  }

  return (
    <div className="skill-editor" onClick={() => feld.current.focus()}>
      {skills.map((skill) => (
        <span key={skill} className="chip chip-bearbeitbar">
          {skill}
          <button
            type="button"
            aria-label={`${skill} entfernen`}
            onClick={(e) => { e.stopPropagation(); onChange(skills.filter((s) => s !== skill)) }}
          >
            <X size={13} strokeWidth={2.5} />
          </button>
        </span>
      ))}
      <input
        ref={feld}
        value={entwurf}
        onChange={(e) => setEntwurf(e.target.value)}
        onKeyDown={taste}
        onPaste={einfuegen}
        onBlur={uebernehmen}
        placeholder={skills.length === 0 ? 'z. B. Java, SQL, Projektmanagement …' : 'Weiteren Skill hinzufügen …'}
      />
    </div>
  )
}
