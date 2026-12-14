import { useEffect, useState } from "react";
import { PieChart, Pie, Tooltip, Legend, ResponsiveContainer } from "recharts";
import { API, apiFetch } from "./api";

const BARVE = ["#3B82F6", "#10B981", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899"];

function PorabaPoKategorijah({ obdobje }) {
  const [podatki, setPodatki] = useState([]);

  useEffect(() => {
    let aktivno = true;
    apiFetch(`${API}/statistika/kategorije?od=${obdobje.od}&do=${obdobje.do}`)
      .then((odgovor) => (odgovor.ok ? odgovor.json() : []))
      .then((telo) => {
        if (aktivno) setPodatki(telo);
      })
      .catch(() => {
        if (aktivno) setPodatki([]);
      });
    return () => {
      aktivno = false;
    };
  }, [obdobje]);

  if (!podatki || podatki.length === 0) {
    return <p>Ni podatkov po kategorijah.</p>;
  }

  const chartData = podatki.map((p, i) => ({
    name: p.kategorija,
    value: p.delez,
    fill: BARVE[i % BARVE.length],
  }));

  return (
    <>
      <ResponsiveContainer width="100%" height={300}>
        <PieChart>
          <Pie
            data={chartData}
            dataKey="value"
            nameKey="name"
            cx="50%"
            cy="50%"
            outerRadius={100}
            label={true}
          />
          <Tooltip formatter={(value) => `${Number(value)} %`} />
          <Legend />
        </PieChart>
      </ResponsiveContainer>

      <table className="tabela-kategorij">
        <thead>
          <tr>
            <th>Kategorija</th>
            <th>Znesek (€)</th>
            <th>Delež (%)</th>
          </tr>
        </thead>
        <tbody>
          {podatki.map((p) => (
            <tr key={p.kategorijaId}>
              <td>{p.kategorija}</td>
              <td>{p.znesek.toFixed(2)} €</td>
              <td>{p.delez} %</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}

export default PorabaPoKategorijah;