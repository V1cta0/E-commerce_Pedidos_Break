import { Spinner } from "react-bootstrap";

export default function Carregando({ texto = "Carregando..." }) {
  return (
    <div className="text-center text-muted py-5">
      <Spinner animation="border" role="status" size="sm" className="me-2" />
      {texto}
    </div>
  );
}
