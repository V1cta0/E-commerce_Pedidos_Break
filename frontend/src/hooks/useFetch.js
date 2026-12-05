import { useCallback, useEffect, useState } from "react";
import { api } from "../services/api";

// Hook de listagem: busca o recurso quando o componente aparece
// e devolve uma função "recarregar" para atualizar depois de gravar.
export default function useFetch(recurso) {
  const [dados, setDados] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(null);

  const recarregar = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.listar(recurso);
      setDados(resultado);
    } catch (e) {
      setErro(e.message);
    } finally {
      setCarregando(false);
    }
  }, [recurso]);

  useEffect(() => {
    recarregar();
  }, [recarregar]);

  return { dados, carregando, erro, recarregar };
}
