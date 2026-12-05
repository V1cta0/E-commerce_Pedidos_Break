import { Button, Modal } from "react-bootstrap";

export default function ConfirmarModal({
  mostrar,
  titulo,
  texto,
  textoBotao = "Confirmar",
  variante = "danger",
  processando = false,
  aoConfirmar,
  aoCancelar,
}) {
  return (
    <Modal show={mostrar} onHide={aoCancelar} centered>
      <Modal.Header closeButton>
        <Modal.Title className="h5">{titulo}</Modal.Title>
      </Modal.Header>
      <Modal.Body>{texto}</Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar} disabled={processando}>
          Voltar
        </Button>
        <Button variant={variante} onClick={aoConfirmar} disabled={processando}>
          {processando ? "Aguarde..." : textoBotao}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}
