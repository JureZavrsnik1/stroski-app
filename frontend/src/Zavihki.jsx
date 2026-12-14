import { useState } from "react";
import App from "./App";
import Statistika from "./Statistika";
import "./Statistika.css";

const ZAVIHKI = [
  { id: "stroski", naziv: "Stroški" },
  { id: "statistika", naziv: "Statistika" },
];

function Zavihki() {
  const [zavihek, setZavihek] = useState("stroski");

  return (
    <>
      <nav className="zavihki">
        {ZAVIHKI.map((z) => (
          <button
            key={z.id}
            type="button"
            className={z.id === zavihek ? "aktiven" : "sekundarni"}
            onClick={() => setZavihek(z.id)}
          >
            {z.naziv}
          </button>
        ))}
      </nav>
      <div hidden={zavihek !== "stroski"}>
        <App />
      </div>
      {zavihek === "statistika" && <Statistika />}
    </>
  );
}

export default Zavihki;
