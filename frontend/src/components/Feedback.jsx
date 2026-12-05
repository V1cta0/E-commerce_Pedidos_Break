import { Alert } from "react-bootstrap";

// Aviso de sucesso ou erro depois de uma ação. "mensagem" = { tipo: "success" | "danger", texto }
export default function Feedback({ mensagem, aoFechar }) {
  if (!mensagem) return null;
  return (
    <Alert variant={mensagem.tipo} dismissible onClose={aoFechar}>
      {mensagem.texto}
    </Alert>
  );
}
