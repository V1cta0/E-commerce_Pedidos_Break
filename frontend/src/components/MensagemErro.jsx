import { Alert, Button } from "react-bootstrap";

// Erro de carregamento de uma tela, com botão para tentar de novo.
export default function MensagemErro({ texto, aoTentarNovamente }) {
  return (
    <Alert variant="danger" className="d-flex justify-content-between align-items-center">
      <span>{texto}</span>
      {aoTentarNovamente && (
        <Button variant="outline-danger" size="sm" onClick={aoTentarNovamente}>
          Tentar novamente
        </Button>
      )}
    </Alert>
  );
}
