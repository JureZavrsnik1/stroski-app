import { useState } from "react";
import { API } from "./api";

const prazenObrazec = { uporabniskoIme: "", email: "", geslo: "", ponovitevGesla: "" };

function preveri(podatki) {
  const napake = {};
  const ime = podatki.uporabniskoIme.trim();
  const email = podatki.email.trim();
  if (!ime) {
    napake.uporabniskoIme = "Uporabniško ime je obvezno";
  } else if (!/^[A-Za-z0-9._-]{3,30}$/.test(ime)) {
    napake.uporabniskoIme = "Uporabniško ime mora imeti 3–30 znakov (črke, številke, . _ -)";
  }
  if (!email) {
    napake.email = "E-poštni naslov je obvezen";
  } else if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) {
    napake.email = "E-poštni naslov ni veljaven";
  }
  if (!podatki.geslo) {
    napake.geslo = "Geslo je obvezno";
  } else if (podatki.geslo.length < 8) {
    napake.geslo = "Geslo mora imeti vsaj 8 znakov";
  }
  if (!podatki.ponovitevGesla) {
    napake.ponovitevGesla = "Ponovitev gesla je obvezna";
  } else if (podatki.ponovitevGesla !== podatki.geslo) {
    napake.ponovitevGesla = "Gesli se ne ujemata";
  }
  return napake;
}

function Registracija({ onRegistriran, onPrijava }) {
  const [obrazec, setObrazec] = useState(prazenObrazec);
  const [napake, setNapake] = useState({});
  const [napaka, setNapaka] = useState("");
  const [posiljanje, setPosiljanje] = useState(false);

  function spremeni(e) {
    setObrazec({ ...obrazec, [e.target.name]: e.target.value });
  }

  async function registriraj(e) {
    e.preventDefault();
    const najdene = preveri(obrazec);
    setNapake(najdene);
    setNapaka("");
    if (Object.keys(najdene).length > 0) {
      return;
    }
    setPosiljanje(true);
    try {
      const odgovor = await fetch(`${API}/auth/registracija`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          ...obrazec,
          uporabniskoIme: obrazec.uporabniskoIme.trim(),
          email: obrazec.email.trim(),
        }),
      });
      const podatki = await odgovor.json().catch(() => ({}));
      if (odgovor.ok) {
        onRegistriran();
        return;
      }
      setNapake(podatki.napake || {});
      setNapaka(podatki.napaka || "");
    } catch {
      setNapaka("Strežnik ni dosegljiv. Registracija trenutno ni mogoča.");
    } finally {
      setPosiljanje(false);
    }
  }

  function polje(ime, oznaka, tip, samodejno) {
    return (
      <label>
        {oznaka}
        <input
          name={ime}
          type={tip}
          value={obrazec[ime]}
          onChange={spremeni}
          autoComplete={samodejno}
          aria-invalid={Boolean(napake[ime])}
        />
        {napake[ime] && <span className="napaka-polja">{napake[ime]}</span>}
      </label>
    );
  }

  return (
    <form className="obrazec-seje" onSubmit={registriraj} noValidate>
      <h2>Registracija</h2>
      {polje("uporabniskoIme", "Uporabniško ime", "text", "username")}
      {polje("email", "E-poštni naslov", "email", "email")}
      {polje("geslo", "Geslo (vsaj 8 znakov)", "password", "new-password")}
      {polje("ponovitevGesla", "Ponovitev gesla", "password", "new-password")}
      {napaka && <p className="napaka">{napaka}</p>}
      <button type="submit" disabled={posiljanje}>
        {posiljanje ? "Registracija ..." : "Registriraj se"}
      </button>
      <p className="preklop">
        Že imate račun?{" "}
        <button type="button" className="povezava" onClick={onPrijava}>
          Prijava
        </button>
      </p>
    </form>
  );
}

export default Registracija;
