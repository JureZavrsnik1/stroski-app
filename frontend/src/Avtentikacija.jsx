import { useEffect, useState } from "react";
import Prijava from "./Prijava";
import Registracija from "./Registracija";
import { API, pozabiSejo, shraniSejo, shranjenaSeja } from "./api";
import "./App.css";
import "./Avtentikacija.css";

function Avtentikacija({ children }) {
  const [seja, setSeja] = useState(shranjenaSeja);
  const [pogled, setPogled] = useState("prijava");
  const [sporocilo, setSporocilo] = useState("");

  useEffect(() => {
    function sejaPotekla() {
      setSeja(null);
      setPogled("prijava");
      setSporocilo("Seja je potekla. Prijavite se znova.");
    }
    window.addEventListener("seja-potekla", sejaPotekla);
    return () => window.removeEventListener("seja-potekla", sejaPotekla);
  }, []);

  function prijavljen(novaSeja) {
    shraniSejo(novaSeja);
    setSporocilo("");
    setSeja(novaSeja);
  }

  function registriran() {
    setPogled("prijava");
    setSporocilo("Registracija je uspela. Zdaj se lahko prijavite.");
  }

  function pokazi(novPogled) {
    setSporocilo("");
    setPogled(novPogled);
  }

  async function odjava() {
    await fetch(`${API}/auth/odjava`, {
      method: "POST",
      headers: { Authorization: `Bearer ${seja.zeton}` },
    }).catch(() => null);
    pozabiSejo();
    setSeja(null);
    setPogled("prijava");
    setSporocilo("Odjava je uspela.");
  }

  if (!seja) {
    return (
      <div className="avtentikacija">
        <h1>Stroški</h1>
        {pogled === "prijava" ? (
          <Prijava
            sporocilo={sporocilo}
            onPrijava={prijavljen}
            onRegistracija={() => pokazi("registracija")}
          />
        ) : (
          <Registracija onRegistriran={registriran} onPrijava={() => pokazi("prijava")} />
        )}
      </div>
    );
  }

  return (
    <>
      <header className="glava-seje">
        <span>
          Prijavljen: <strong>{seja.uporabniskoIme}</strong>
        </span>
        <button type="button" className="sekundarni" onClick={odjava}>
          Odjava
        </button>
      </header>
      {children}
    </>
  );
}

export default Avtentikacija;
