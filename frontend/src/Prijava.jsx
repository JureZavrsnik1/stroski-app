import { useState } from "react";
import { API } from "./api";

function Prijava({ sporocilo, onPrijava, onRegistracija }) {
  const [vnos, setVnos] = useState("");
  const [geslo, setGeslo] = useState("");
  const [napaka, setNapaka] = useState("");
  const [posiljanje, setPosiljanje] = useState(false);

  async function prijavi(e) {
    e.preventDefault();
    if (!vnos.trim() || !geslo) {
      setNapaka("Vnesite uporabniško ime in geslo");
      return;
    }
    setPosiljanje(true);
    setNapaka("");
    try {
      const odgovor = await fetch(`${API}/auth/prijava`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ uporabniskoImeAliEmail: vnos.trim(), geslo }),
      });
      const podatki = await odgovor.json().catch(() => ({}));
      if (odgovor.ok) {
        onPrijava(podatki);
        return;
      }
      setNapaka(podatki.napaka || podatki.napake?.prijava || "Prijava ni uspela.");
      setGeslo("");
    } catch {
      setNapaka("Strežnik ni dosegljiv. Prijava trenutno ni mogoča.");
    } finally {
      setPosiljanje(false);
    }
  }

  return (
    <form className="obrazec-seje" onSubmit={prijavi} noValidate>
      <h2>Prijava</h2>
      {sporocilo && <p className="uspeh">{sporocilo}</p>}
      <label>
        Uporabniško ime ali e-pošta
        <input value={vnos} onChange={(e) => setVnos(e.target.value)} autoComplete="username" />
      </label>
      <label>
        Geslo
        <input
          type="password"
          value={geslo}
          onChange={(e) => setGeslo(e.target.value)}
          autoComplete="current-password"
        />
      </label>
      {napaka && <p className="napaka">{napaka}</p>}
      <button type="submit" disabled={posiljanje}>
        {posiljanje ? "Prijavljanje ..." : "Prijava"}
      </button>
      <p className="preklop">
        Še nimate računa?{" "}
        <button type="button" className="povezava" onClick={onRegistracija}>
          Registracija
        </button>
      </p>
    </form>
  );
}

export default Prijava;
