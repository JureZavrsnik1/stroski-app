import { useEffect, useState } from "react";
import { API, apiFetch } from "./api";
import { evri, obdobjeZaIzbiro, prikazDatuma } from "./oblika";
import PorabaPoMesecih from "./PorabaPoMesecih";
import PorabaPoKategorijah from "./PorabaPoKategorijah";

const IZBIRE = [
  { id: "mesec", naziv: "Ta mesec" },
  { id: "trije", naziv: "Zadnji 3 meseci" },
  { id: "leto", naziv: "To leto" },
  { id: "poljubno", naziv: "Poljubno" },
];

function Statistika() {
  const [izbira, setIzbira] = useState("mesec");
  const [obdobje, setObdobje] = useState(() => obdobjeZaIzbiro("mesec"));
  const [poljubnoOd, setPoljubnoOd] = useState(obdobje.od);
  const [poljubnoDo, setPoljubnoDo] = useState(obdobje.do);
  const [povzetek, setPovzetek] = useState(null);
  const [napaka, setNapaka] = useState("");

  useEffect(() => {
    let aktivno = true;
    apiFetch(`${API}/statistika/povzetek?od=${obdobje.od}&do=${obdobje.do}`)
      .then(async (odgovor) => {
        const telo = await odgovor.json().catch(() => ({}));
        if (!aktivno) return;
        if (odgovor.ok) {
          setPovzetek(telo);
          setNapaka("");
        } else {
          setPovzetek(null);
          setNapaka(telo.napaka || "Statistike ni bilo mogoče naložiti.");
        }
      })
      .catch(() => {
        if (aktivno) {
          setPovzetek(null);
          setNapaka("Statistike ni bilo mogoče naložiti.");
        }
      });
    return () => {
      aktivno = false;
    };
  }, [obdobje]);

  function izberi(novaIzbira) {
    setIzbira(novaIzbira);
    if (novaIzbira !== "poljubno") {
      setObdobje(obdobjeZaIzbiro(novaIzbira));
    }
  }

  function prikaziPoljubno(e) {
    e.preventDefault();
    setObdobje({ od: poljubnoOd, do: poljubnoDo });
  }

  const imaStroske = povzetek !== null && povzetek.steviloStroskov > 0;

  return (
    <div className="app statistika">
      <h2>Statistika porabe</h2>

      <div className="izbira-obdobja">
        {IZBIRE.map((i) => (
          <button
            key={i.id}
            type="button"
            className={i.id === izbira ? "aktiven" : "sekundarni"}
            onClick={() => izberi(i.id)}
          >
            {i.naziv}
          </button>
        ))}
      </div>

      {izbira === "poljubno" && (
        <form className="poljubno-obdobje" onSubmit={prikaziPoljubno}>
          <label>
            Od
            <input type="date" value={poljubnoOd} onChange={(e) => setPoljubnoOd(e.target.value)} />
          </label>
          <label>
            Do
            <input type="date" value={poljubnoDo} onChange={(e) => setPoljubnoDo(e.target.value)} />
          </label>
          <button type="submit">Prikaži</button>
        </form>
      )}

      {napaka && <p className="napaka">{napaka}</p>}

      {povzetek && (
        <>
          <p className="obdobje-statistike">
            Obdobje: {prikazDatuma(povzetek.od)} – {prikazDatuma(povzetek.do)}
          </p>

          <section className="kartice-povzetka statistika-povzetek">
            <div className="kartica-statistike">
              <span className="oznaka-kartice">Skupna poraba</span>
              <strong className="vrednost-kartice">{evri(povzetek.skupaj)}</strong>
            </div>
            <div className="kartica-statistike">
              <span className="oznaka-kartice">Število stroškov</span>
              <strong className="vrednost-kartice">{povzetek.steviloStroskov}</strong>
            </div>
            <div className="kartica-statistike">
              <span className="oznaka-kartice">Povprečje na dan</span>
              <strong className="vrednost-kartice">{evri(povzetek.povprecjeNaDan)}</strong>
            </div>
          </section>

          {imaStroske ? (
            <>
              <section className="kartica-statistike statistika-kategorije">
                <h3>Poraba po kategorijah</h3>
                <PorabaPoKategorijah obdobje={obdobje}/>
              </section>

              <PorabaPoMesecih obdobje={obdobje} />
            </>
          ) : (
            <p className="prazno-obdobje">V izbranem obdobju ni stroškov</p>
          )}
        </>
      )}
    </div>
  );
}

export default Statistika;