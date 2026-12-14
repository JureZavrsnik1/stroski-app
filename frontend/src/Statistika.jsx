import { useState } from "react";

function datumVNiz(datum) {
  const mesec = String(datum.getMonth() + 1).padStart(2, "0");
  const dan = String(datum.getDate()).padStart(2, "0");
  return `${datum.getFullYear()}-${mesec}-${dan}`;
}

function tekociMesec() {
  const danes = new Date();
  return {
    od: datumVNiz(new Date(danes.getFullYear(), danes.getMonth(), 1)),
    do: datumVNiz(new Date(danes.getFullYear(), danes.getMonth() + 1, 0)),
  };
}

function Statistika() {
  const [obdobje] = useState(tekociMesec);

  return (
    <div className="app statistika">
      <h2>Statistika porabe</h2>
      <p className="obdobje-statistike">
        Obdobje: {obdobje.od} – {obdobje.do}
      </p>

      <section className="kartica-statistike statistika-povzetek">
        <h3>Povzetek</h3>
      </section>

      <section className="kartica-statistike statistika-kategorije">
        <h3>Poraba po kategorijah</h3>
      </section>

      <section className="kartica-statistike statistika-meseci">
        <h3>Poraba po mesecih</h3>
      </section>
    </div>
  );
}

export default Statistika;
