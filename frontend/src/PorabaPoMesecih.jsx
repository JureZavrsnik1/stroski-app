import { useEffect, useState } from "react";
import { API, apiFetch } from "./api";
import { evri } from "./oblika";

const IMENA_MESECEV = ["jan", "feb", "mar", "apr", "maj", "jun", "jul", "avg", "sep", "okt", "nov", "dec"];

// Stolpčni graf porabe po mesecih za izbrano obdobje (US7-T7)
function PorabaPoMesecih({ obdobje }) {
  const [meseci, setMeseci] = useState([]);
  const [napaka, setNapaka] = useState("");

  // Ko se obdobje spremeni, znova naložimo porabo po mesecih
  useEffect(() => {
    let aktivno = true;
    apiFetch(`${API}/statistika/po-mesecih?od=${obdobje.od}&do=${obdobje.do}`)
      .then(async (odgovor) => {
        const telo = await odgovor.json().catch(() => ({}));
        if (!aktivno) return;
        if (odgovor.ok) {
          setMeseci(telo);
          setNapaka("");
        } else {
          setMeseci([]);
          setNapaka(telo.napaka || "Porabe po mesecih ni bilo mogoče naložiti.");
        }
      })
      .catch(() => {
        if (aktivno) {
          setMeseci([]);
          setNapaka("Porabe po mesecih ni bilo mogoče naložiti.");
        }
      });
    return () => {
      aktivno = false;
    };
  }, [obdobje]);

  // Najvišji stolpec ima 100 % višine, ostali so sorazmerni z njim
  const najvecjaPoraba = Math.max(...meseci.map((mesec) => mesec.skupaj), 0);

  return (
    <section className="kartica-statistike statistika-meseci">
      <h3>Poraba po mesecih</h3>
      {napaka && <p className="napaka">{napaka}</p>}

      <div className="graf-meseci">
        {meseci.map((mesec) => {
          // če je vsa poraba 0, je višina 0 (izognemo se deljenju z 0)
          const visina = najvecjaPoraba > 0 ? (mesec.skupaj / najvecjaPoraba) * 100 : 0;
          return (
            <div className="stolpec-meseca" key={`${mesec.leto}-${mesec.mesec}`}>
              <div className="podrocje-stolpca">
                <div className="stolpec" style={{ height: `${visina}%` }} />
              </div>
              <span className="oznaka-stolpca">
                {IMENA_MESECEV[mesec.mesec - 1]} {mesec.leto}
              </span>
              <span className="vrednost-stolpca">{evri(mesec.skupaj)}</span>
            </div>
          );
        })}
      </div>
    </section>
  );
}

export default PorabaPoMesecih;