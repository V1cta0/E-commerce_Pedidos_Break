import { Badge } from "react-bootstrap";

const CORES = {
  ABERTO: { bg: "warning", text: "dark" },
  PAGO: { bg: "success" },
  ENVIADO: { bg: "primary" },
  ENTREGUE: { bg: "info", text: "dark" },
  CANCELADO: { bg: "secondary" },
};

export default function SeloSituacao({ situacao }) {
  const cor = CORES[situacao] || { bg: "light", text: "dark" };
  return (
    <Badge bg={cor.bg} text={cor.text}>
      {situacao}
    </Badge>
  );
}
