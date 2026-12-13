// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
//
// Oberfläche für Kandidaten. Was angezeigt wird, ergibt sich aus den Nachrichten, die der Prozess im
// Kandidaten-Service ablegt (Sende-Aufgaben an den Pool "Kandidat", siehe docs/servicevertrag.md).
// Die Seite fragt sie regelmäßig ab. Die jüngste Nachricht bestimmt, was der Kandidat gerade tun soll.
import { useCallback, useEffect, useState } from 'react'
import * as api from './api.js'
import Seitenleiste from './components/Seitenleiste.jsx'
import ProfilFormular from './components/ProfilFormular.jsx'
import Warten from './components/Warten.jsx'
import SkillEingabe from './components/SkillEingabe.jsx'
import SkillBestaetigung from './components/SkillBestaetigung.jsx'
import Fertig from './components/Fertig.jsx'
import Verlauf from './components/Verlauf.jsx'
// Beginn Vanessa (KI-generiert, Claude): Karriereziel und 03 Stellen-Matching
import KarrierezielAuswahl from './components/KarrierezielAuswahl.jsx'
import Stellenvorschlaege from './components/Stellenvorschlaege.jsx'
import { stellenvorschlaegeAus } from './stellenMatching.js'
// Ende Vanessa
import { WifiOff } from 'lucide-react'

const SPEICHER_SCHLUESSEL = 'skillmatcher.sitzung'
const ABFRAGE_INTERVALL_MS = 2500

// Nachrichten, auf die der Kandidat in Prozess 02 antworten muss
const AUFGABEN_TYPEN = ['skillabfrage', 'skillprofil']

// Sitzung im Browser merken, damit ein Neuladen der Seite den Stand nicht verliert.
// {kandidatId, businessKey, name, cvHochgeladen, beantwortet: {nachrichtId, aktion} | null,
//  karriereziel: {karriereziel, wunschbereich} | undefined}   (karriereziel: Vanessa)
function sitzungLesen() {
  try {
    return JSON.parse(localStorage.getItem(SPEICHER_SCHLUESSEL)) ?? null
  } catch {
    return null
  }
}

function sitzungSchreiben(sitzung) {
  if (sitzung) localStorage.setItem(SPEICHER_SCHLUESSEL, JSON.stringify(sitzung))
  else localStorage.removeItem(SPEICHER_SCHLUESSEL)
}

// Aus Sitzung und Nachrichten ableiten, in welcher Phase der Kandidat ist
export function phaseBestimmen(sitzung, nachrichten) {
  if (!sitzung) return 'start'
  if (nachrichten === null) return 'laden'

  // Beginn Vanessa (KI-generiert, Claude): Phasen nach dem Karriereziel (01 → 03 Stellen-Matching).
  // Die Nachricht "stellenvorschlaege" kommt immer, bei keinem Treffer mit leerer Liste.
  if (nachrichten.some((n) => n.typ === 'stellenvorschlaege')) return 'stellenvorschlaege'
  if (sitzung.karriereziel) return 'matching'
  // Ende Vanessa

  const aufgaben = nachrichten.filter((n) => AUFGABEN_TYPEN.includes(n.typ))
  const juengste = aufgaben[aufgaben.length - 1]
  if (!juengste) return 'analyse'

  // Auf die jüngste Nachricht wurde schon geantwortet: warten, bis der Prozess die nächste ablegt
  const beantwortet = sitzung.beantwortet
  if (beantwortet && beantwortet.nachrichtId >= juengste.id) {
    if (beantwortet.aktion === 'bestaetigt') return 'fertig'
    if (beantwortet.aktion === 'skills') return 'normalisierung'
    return 'abgelehnt'
  }
  return juengste.typ === 'skillabfrage' ? 'eingabe' : 'bestaetigung'
}

export default function App() {
  const [sitzung, setSitzung] = useState(sitzungLesen)
  const [nachrichten, setNachrichten] = useState(null)
  const [verbindungsfehler, setVerbindungsfehler] = useState(null)

  const sitzungAendern = useCallback((neu) => {
    sitzungSchreiben(neu)
    setSitzung(neu)
  }, [])

  const kandidatId = sitzung?.kandidatId

  const aktualisieren = useCallback(async () => {
    if (!kandidatId) return
    try {
      setNachrichten(await api.nachrichtenLaden(kandidatId))
      setVerbindungsfehler(null)
    } catch (fehler) {
      setVerbindungsfehler(fehler.message)
    }
  }, [kandidatId])

  // Nachrichten regelmäßig abfragen, solange eine Anfrage läuft. Die nächste Abfrage startet erst, wenn die
  // vorige fertig ist, damit sich bei einem langsamen Backend keine Anfragen stapeln.
  useEffect(() => {
    setNachrichten(null)
    if (!kandidatId) return undefined
    let aktiv = true
    let timer
    const runde = async () => {
      await aktualisieren()
      if (aktiv) timer = setTimeout(runde, ABFRAGE_INTERVALL_MS)
    }
    runde()
    return () => {
      aktiv = false
      clearTimeout(timer)
    }
  }, [kandidatId, aktualisieren])

  const phase = phaseBestimmen(sitzung, nachrichten)
  const liste = nachrichten ?? []
  const skillprofile = liste.filter((n) => n.typ === 'skillprofil')
  const letzteSkills = api.skillsAus(skillprofile[skillprofile.length - 1])
  const juengsteAufgabe = [...liste].reverse().find((n) => AUFGABEN_TYPEN.includes(n.typ))

  function gestartet(ergebnis, name) {
    sitzungAendern({
      kandidatId: ergebnis.kandidatId,
      businessKey: ergebnis.businessKey,
      name,
      cvHochgeladen: ergebnis.cvHochgeladen,
      beantwortet: null,
    })
  }

  function oeffnen(id) {
    sitzungAendern({ kandidatId: id, businessKey: `kandidat-${id}`, name: null, cvHochgeladen: null, beantwortet: null })
  }

  // Nach dem Senden einer Antwort merken, auf welche Nachricht sie sich bezieht
  function beantwortet(aktion) {
    sitzungAendern({ ...sitzung, beantwortet: { nachrichtId: juengsteAufgabe.id, aktion } })
    aktualisieren()
  }

  // Beginn Vanessa (KI-generiert, Claude): gewähltes Karriereziel merken → Phase "matching"
  function karrierezielGesendet(karriereziel) {
    sitzungAendern({ ...sitzung, karriereziel })
  }

  const stellenNachricht = [...liste].reverse().find((n) => n.typ === 'stellenvorschlaege')
  const stellenvorschlaege = stellenvorschlaegeAus(stellenNachricht)
  // Ende Vanessa

  function inhalt() {
    switch (phase) {
      case 'start':
        return <ProfilFormular onGestartet={gestartet} onOeffnen={oeffnen} />
      case 'laden':
        return <Warten titel="Anfrage wird geladen" text="Einen Moment, wir holen deinen aktuellen Stand." />
      case 'analyse':
        return sitzung.cvHochgeladen
          ? <Warten
              titel="Dein Lebenslauf wird analysiert"
              text="Die KI liest gerade deinen CV und extrahiert deine Skills. Das dauert meist nur ein paar Sekunden."
              schritte={['Prozess gestartet', 'CV an den KI-Analysedienst übergeben', 'Skills werden extrahiert']}
            />
          : <Warten
              titel="Dein Profil wird vorbereitet"
              text="Der Prozess ist gestartet und lädt deine Daten. Gleich kannst du deine Skills eingeben."
            />
      case 'eingabe':
        return (
          <SkillEingabe
            kandidatId={kandidatId}
            vorschlag={letzteSkills}
            grund={skillprofile.length > 0 ? 'abgelehnt' : sitzung.cvHochgeladen ? 'cvNichtAuswertbar' : 'ohneCv'}
            onGesendet={() => beantwortet('skills')}
          />
        )
      case 'normalisierung':
        return <Warten titel="Deine Skills werden aufbereitet" text="Schreibweisen werden vereinheitlicht und Duplikate entfernt. Danach kannst du das Ergebnis prüfen." />
      case 'abgelehnt':
        return <Warten titel="Einen Moment" text="Du kannst deine Skills gleich selbst anpassen." />
      case 'bestaetigung':
        return (
          <SkillBestaetigung
            kandidatId={kandidatId}
            skills={letzteSkills}
            onBestaetigt={() => beantwortet('bestaetigt')}
            onAbgelehnt={() => beantwortet('abgelehnt')}
          />
        )
      // Beginn Vanessa (KI-generiert, Claude): Karriereziel wählen, auf das Matching warten, Ergebnis zeigen
      case 'fertig':
        return (
          <Fertig skills={letzteSkills}>
            <KarrierezielAuswahl kandidatId={kandidatId} onGesendet={karrierezielGesendet} />
          </Fertig>
        )
      case 'matching':
        return (
          <Warten
            titel="Wir suchen passende Stellen"
            text={`Der Stellenmarkt vergleicht dein Skill-Profil mit offenen Stellen im Bereich ${sitzung.karriereziel.wunschbereich}.`}
            schritte={['Karriereziel übermittelt', 'Matching-Anfrage an den Stellenmarkt gesendet', 'Stellen werden abgeglichen']}
          />
        )
      case 'stellenvorschlaege':
        return (
          <Stellenvorschlaege
            vorschlaege={stellenvorschlaege}
            wunschbereich={sitzung.karriereziel?.wunschbereich ?? stellenvorschlaege[0]?.bereich}
          />
        )
      // Ende Vanessa
      default:
        return null
    }
  }

  return (
    <div className="layout">
      <Seitenleiste phase={phase} sitzung={sitzung} onNeu={() => sitzungAendern(null)} />
      <main className="hauptbereich">
        {verbindungsfehler && (
          <div className="banner banner-fehler" role="alert">
            <WifiOff size={18} />
            <span>Keine Verbindung zum Backend: {verbindungsfehler}</span>
          </div>
        )}
        <div className="karte" key={phase}>{inhalt()}</div>
        {sitzung && nachrichten && <Verlauf nachrichten={nachrichten} sitzung={sitzung} />}
      </main>
    </div>
  )
}
