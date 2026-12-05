// Mesmas regras do Validador do back-end (Java): o front confere primeiro
// para avisar rápido, mas quem manda de verdade é sempre o servidor.
import { apenasDigitos } from "./formatadores";

export function documentoValido(documento) {
  const tamanho = apenasDigitos(documento).length;
  return tamanho === 11 || tamanho === 14;
}

export function emailValido(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(email || "").trim());
}

export function telefoneValido(telefone) {
  if (!telefone || !telefone.trim()) return true; // opcional
  const tamanho = apenasDigitos(telefone).length;
  return tamanho === 10 || tamanho === 11;
}

export function ufValida(uf) {
  return !uf || /^[A-Za-z]{2}$/.test(uf.trim());
}
