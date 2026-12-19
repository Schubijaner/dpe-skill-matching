// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Schritt 1: Kandidat anlegen und Karriereplanungsprozess starten (POST /resources/anfrage)
import { useRef, useState } from 'react'
import { ArrowRight, FileText, FolderOpen, Loader2, Upload, X } from 'lucide-react'
import { profilAnfordern } from '../api.js'

export default function ProfilFormular({ onGestartet, onOeffnen }) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [beruf, setBeruf] = useState('')
  const [erfahrung, setErfahrung] = useState('')
  const [cv, setCv] = useState(null)
  const [ziehen, setZiehen] = useState(false)
  const [sendet, setSendet] = useState(false)
  const [fehler, setFehler] = useState(null)
  const [vorhandeneId, setVorhandeneId] = useState('')
  const dateiFeld = useRef(null)

  function dateiWaehlen(datei) {
    if (!datei) return
    if (datei.type !== 'application/pdf') {
      setFehler('Bitte lade deinen Lebenslauf als PDF hoch.')
      return
    }
    setFehler(null)
    setCv(datei)
  }

  async function absenden(event) {
    event.preventDefault()
    setSendet(true)
    setFehler(null)
    try {
      const ergebnis = await profilAnfordern({ name, email, beruf: beruf.trim(), berufserfahrungJahre: Number(erfahrung), cv })
      onGestartet(ergebnis, name)
    } catch (e) {
      setFehler(e.message)
      setSendet(false)
    }
  }

  return (
    <>
      <header className="karte-kopf">
        <p className="ueberzeile">Schritt 1</p>
        <h1>Erstelle dein Skill-Profil</h1>
        <p className="unterzeile">
          Erzähl uns kurz von dir. Mit deinem Lebenslauf erkennt unsere KI deine Skills automatisch.
          Ohne CV gibst du sie im nächsten Schritt selbst ein.
        </p>
      </header>

      <form className="formular" onSubmit={absenden}>
        <div className="feld-raster">
          <label className="feld">
            <span className="feld-label">Name</span>
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Max Mustermann" required autoFocus />
          </label>
          <label className="feld">
            <span className="feld-label">E-Mail</span>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="max@beispiel.de" required />
          </label>
        </div>

        <div className="feld-raster">
          <label className="feld">
            <span className="feld-label">Beruf</span>
            <input value={beruf} onChange={(e) => setBeruf(e.target.value)} placeholder="z.B. Softwareentwickler" maxLength={100} required />
          </label>
          <label className="feld feld-schmal">
            <span className="feld-label">Berufserfahrung</span>
            <span className="eingabe-mit-einheit">
              <input type="number" min="0" max="60" value={erfahrung} onChange={(e) => setErfahrung(e.target.value)} placeholder="0" required />
              <span className="einheit">Jahre</span>
            </span>
          </label>
        </div>

        <div className="feld">
          <span className="feld-label">Lebenslauf <span className="optional">optional</span></span>
          {cv ? (
            <div className="datei">
              <FileText size={22} />
              <div className="datei-info">
                <span className="datei-name">{cv.name}</span>
                <span className="datei-groesse">{(cv.size / 1024).toFixed(0)} KB · PDF</span>
              </div>
              <button type="button" className="icon-knopf" onClick={() => setCv(null)} aria-label="CV entfernen">
                <X size={18} />
              </button>
            </div>
          ) : (
            <button
              type="button"
              className={`ablage ${ziehen ? 'ablage-aktiv' : ''}`}
              onClick={() => dateiFeld.current.click()}
              onDragOver={(e) => { e.preventDefault(); setZiehen(true) }}
              onDragLeave={() => setZiehen(false)}
              onDrop={(e) => { e.preventDefault(); setZiehen(false); dateiWaehlen(e.dataTransfer.files[0]) }}
            >
              <span className="ablage-icon"><Upload size={20} /></span>
              <span className="ablage-titel">PDF hierher ziehen oder <u>auswählen</u></span>
              <span className="ablage-text">Die KI extrahiert daraus deine Skills</span>
            </button>
          )}
          <input
            ref={dateiFeld}
            type="file"
            accept="application/pdf"
            hidden
            onChange={(e) => { dateiWaehlen(e.target.files[0]); e.target.value = '' }}
          />
        </div>

        {fehler && <div className="banner banner-fehler" role="alert">{fehler}</div>}

        <button type="submit" className="knopf knopf-primaer knopf-gross" disabled={sendet}>
          {sendet ? <><Loader2 size={18} className="dreht" /> Wird gestartet …</> : <>Skill-Profil erstellen <ArrowRight size={18} /></>}
        </button>
      </form>

      <details className="vorhanden">
        <summary><FolderOpen size={15} /> Bereits eine Anfrage gestellt?</summary>
        <form
          className="vorhanden-form"
          onSubmit={(e) => { e.preventDefault(); onOeffnen(Number(vorhandeneId)) }}
        >
          <input type="number" min="1" value={vorhandeneId} onChange={(e) => setVorhandeneId(e.target.value)} placeholder="Kandidat-ID" required />
          <button type="submit" className="knopf knopf-sekundaer">Öffnen</button>
        </form>
      </details>
    </>
  )
}
