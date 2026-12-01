export const API = "http://localhost:8080/api";

const KLJUC_SEJE = "stroskiSeja";

export function shranjenaSeja() {
  try {
    return JSON.parse(localStorage.getItem(KLJUC_SEJE));
  } catch {
    return null;
  }
}

export function shraniSejo(seja) {
  localStorage.setItem(KLJUC_SEJE, JSON.stringify(seja));
}

export function pozabiSejo() {
  localStorage.removeItem(KLJUC_SEJE);
}

export async function apiFetch(naslov, moznosti = {}) {
  const seja = shranjenaSeja();
  const glave = { ...(moznosti.headers || {}) };
  if (seja?.zeton) {
    glave.Authorization = `Bearer ${seja.zeton}`;
  }
  const odgovor = await fetch(naslov, { ...moznosti, headers: glave });
  if (odgovor.status === 401) {
    pozabiSejo();
    window.dispatchEvent(new Event("seja-potekla"));
    return new Promise(() => {});
  }
  return odgovor;
}
