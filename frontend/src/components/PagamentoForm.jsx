import { useState } from "react";
import { Alert, Button, Form, Modal } from "react-bootstrap";
import { calcularTotal } from "../services/pedidoService";
import { formatarMoeda } from "../utils/formatadores";

const FORMAS = ["Pix", "Boleto", "Cartão de crédito"];

// Pagamento do pedido. Os campos mudam conforme a forma escolhida (renderização condicional).
export default function PagamentoForm({ pedido, erro, salvando, aoPagar, aoCancelar }) {
  const [forma, setForma] = useState("Pix");
  const [dados, setDados] = useState({ chave: "", vencimento: "", numero: "", bandeira: "", parcelas: "1" });

  function alterar(evento) {
    setDados({ ...dados, [evento.target.name]: evento.target.value });
  }

  function enviar(evento) {
    evento.preventDefault();
    aoPagar(forma, dados);
  }

  return (
    <Form onSubmit={enviar} noValidate>
      <Modal.Body>
        {erro && <Alert variant="danger">{erro}</Alert>}
        <p className="mb-3">
          Pedido <strong>{pedido.numero}</strong> - total{" "}
          <strong>{formatarMoeda(calcularTotal(pedido.itens))}</strong>
        </p>

        <Form.Group controlId="pagamento-forma" className="mb-3">
          <Form.Label>Forma de pagamento</Form.Label>
          <Form.Select value={forma} onChange={(e) => setForma(e.target.value)}>
            {FORMAS.map((opcao) => (
              <option key={opcao} value={opcao}>
                {opcao}
              </option>
            ))}
          </Form.Select>
        </Form.Group>

        {forma === "Pix" && (
          <Form.Group controlId="pagamento-chave">
            <Form.Label>Chave Pix</Form.Label>
            <Form.Control name="chave" placeholder="e-mail, CPF ou telefone" value={dados.chave} onChange={alterar} />
          </Form.Group>
        )}

        {forma === "Boleto" && (
          <Form.Group controlId="pagamento-vencimento">
            <Form.Label>Vencimento</Form.Label>
            <Form.Control type="date" name="vencimento" value={dados.vencimento} onChange={alterar} />
          </Form.Group>
        )}

        {forma === "Cartão de crédito" && (
          <>
            <Form.Group controlId="pagamento-numero" className="mb-3">
              <Form.Label>Número do cartão</Form.Label>
              <Form.Control name="numero" placeholder="**** 1234" value={dados.numero} onChange={alterar} />
            </Form.Group>
            <div className="row g-3">
              <div className="col-md-7">
                <Form.Group controlId="pagamento-bandeira">
                  <Form.Label>Bandeira</Form.Label>
                  <Form.Control name="bandeira" placeholder="Visa, Master..." value={dados.bandeira} onChange={alterar} />
                </Form.Group>
              </div>
              <div className="col-md-5">
                <Form.Group controlId="pagamento-parcelas">
                  <Form.Label>Parcelas</Form.Label>
                  <Form.Control type="number" min="1" max="12" name="parcelas" value={dados.parcelas} onChange={alterar} />
                </Form.Group>
              </div>
            </div>
            <Form.Text className="text-muted">
              Simulação: cartão terminado em 0000 é recusado e em 9999 a operadora fica fora do ar.
            </Form.Text>
          </>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar} disabled={salvando}>
          Voltar
        </Button>
        <Button type="submit" variant="success" disabled={salvando}>
          {salvando ? "Processando..." : "Confirmar pagamento"}
        </Button>
      </Modal.Footer>
    </Form>
  );
}
