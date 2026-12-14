import { useEffect, useState } from "react";
import { API, apiFetch } from "./api";
import { evri } from "./oblika";
import "./PorabaPoMesecih.css";

const IMENA_MESECEV = ["jan", "feb", "mar", "apr", "maj", "jun", "jul", "avg", "sep", "okt", "nov", "dec"];

// Sprememba glede na prejšnji mesec, npr. "+50,0 %"; "–" če je ni mogoče izračunati
function prikazSpremembe(sprememba) {
  if (sprememba === null) return "–";
  const predznak = sprememba > 0 ? "+" : "";
  const vrednost = sprememba.toLocaleString("sl-SI", { minimumFractionDigits: 1, maximumFractionDigits: 1 });
  return `${predznak}${vrednost} %`;
}

// Razred za barvo spremembe: več porabe = rdeče, manj = zeleno
function razredSpremembe(sprememba) {
  if (sprememba === null || sprememba === 0) return "";
  return sprememba > 0 ? "sprememba-gor" : "sprememba-dol";
}

// Stolpčni graf porabe po mesecih za izbrano obdobje in kategorijo (US7-T7)
function PorabaPoMesecih({ obdobje }) {
  const [kategorije, setKategorije] = useState([]);
  const [izbranaKategorija, setIzbranaKategorija] = useState(""); // "" = vse kategorije
  const [meseci, setMeseci] = useState([]);
  const [napaka, setNapaka] = useState("");

  // Seznam kategorij za izbirnik naložimo enkrat
  useEffect(() => {
    let aktivno = true;
    apiFetch(`${API}/kategorija`)
      .then((odgovor) => odgovor.json())
      .then((seznam) => {
        if (aktivno) setKategorije(seznam);
      })
      .catch(() => {
        if (aktivno) setKategorije([]);
      });
    return () => {
      aktivno = false;
    };
  }, []);

  // Ko se spremeni obdobje ali kategorija, znova naložimo porabo po mesecih
  useEffect(() => {
    let aktivno = true;
    let naslov = `${API}/statistika/po-mesecih?od=${obdobje.od}&do=${obdobje.do}`;
    if (izbranaKategorija !== "") {
      naslov += `&kategorijaId=${izbranaKategorija}`;
    }
    apiFetch(naslov)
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
  }, [obdobje, izbranaKategorija]);

  // Najvišji stolpec ima 100 % višine, ostali so sorazmerni z njim
  const najvecjaPoraba = Math.max(...meseci.map((mesec) => mesec.skupaj), 0);

  return (
    <section className="kartica-statistike statistika-meseci">
      <h3>Poraba po mesecih</h3>

      <label className="izbira-kategorije">
        Kategorija
        <select value={izbranaKategorija} onChange={(e) => setIzbranaKategorija(e.target.value)}>
          <option value="">Vse kategorije</option>
          {kategorije.map((kategorija) => (
            <option key={kategorija.id} value={kategorija.id}>
              {kategorija.naziv}
            </option>
          ))}
        </select>
      </label>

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
              <span className={`sprememba-stolpca ${razredSpremembe(mesec.sprememba)}`}>
                {prikazSpremembe(mesec.sprememba)}
              </span>
            </div>
          );
        })}
      </div>
    </section>
  );
}

export default PorabaPoMesecih;