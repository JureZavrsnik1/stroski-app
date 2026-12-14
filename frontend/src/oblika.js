export function evri(znesek) {
  return znesek.toLocaleString("sl-SI", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " €";
}

export function datumVNiz(datum) {
  const mesec = String(datum.getMonth() + 1).padStart(2, "0");
  const dan = String(datum.getDate()).padStart(2, "0");
  return `${datum.getFullYear()}-${mesec}-${dan}`;
}

export function prikazDatuma(niz) {
  const [leto, mesec, dan] = niz.split("-").map(Number);
  return new Date(leto, mesec - 1, dan).toLocaleDateString("sl-SI");
}

export function obdobjeZaIzbiro(izbira, danes = new Date()) {
  const leto = danes.getFullYear();
  const mesec = danes.getMonth();
  const konecMeseca = datumVNiz(new Date(leto, mesec + 1, 0));
  switch (izbira) {
    case "trije":
      return { od: datumVNiz(new Date(leto, mesec - 2, 1)), do: konecMeseca };
    case "leto":
      return { od: datumVNiz(new Date(leto, 0, 1)), do: datumVNiz(new Date(leto, 11, 31)) };
    default:
      return { od: datumVNiz(new Date(leto, mesec, 1)), do: konecMeseca };
  }
}
