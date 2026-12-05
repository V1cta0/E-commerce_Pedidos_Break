import { useState } from "react";
import { Alert, Button, Col, Form, Modal, Row, Table } from "react-bootstrap";
import { calcularTotal } from "../services/pedidoService";
import { formatarMoeda } from "../utils/formatadores";

// Novo pedido: escolhe o cliente e monta a lista de itens antes de gravar.
export default function PedidoForm({ clientes, produtos, erro, salvando, aoSalvar, aoCancelar }) {
  const [clienteId, setClienteId] = useState("");
  const [itens, setItens] = useState([]); // [{ produtoId, nome, quantidade, precoPraticado }]
  const [produtoId, setProdutoId] = useState("");
  const [quantidade, setQuantidade] = useState("1");
  const [erroLocal, setErroLocal] = useState("");

  const produtosDisponiveis = produtos.filter((p) => p.ativo && p.quantidade > 0);

  function adicionarItem() {
    setErroLocal("");
    const produto = produtos.find((p) => p.id === Number(produtoId));
    const qtd = Number(quantidade);
    if (!produto) return setErroLocal("Escolha um produto.");
    if (!Number.isInteger(qtd) || qtd <= 0) return setErroLocal("A quantidade deve ser um inteiro maior que zero.");

    const jaNaLista = itens.find((item) => item.produtoId === produto.id);
    const total = (jaNaLista ? jaNaLista.quantidade : 0) + qtd;
    if (total > produto.quantidade) {
      return setErroLocal(`Estoque insuficiente para "${produto.nome}": restam ${produto.quantidade}.`);
    }

    if (jaNaLista) {
      setItens(itens.map((item) => (item.produtoId === produto.id ? { ...item, quantidade: total } : item)));
    } else {
      setItens([
        ...itens,
        { produtoId: produto.id, nome: produto.nome, quantidade: qtd, precoPraticado: produto.preco },
      ]);
    }
    setProdutoId("");
    setQuantidade("1");
  }

  function removerItem(id) {
    setItens(itens.filter((item) => item.produtoId !== id));
  }

  function enviar(evento) {
    evento.preventDefault();
    setErroLocal("");
    if (!clienteId) return setErroLocal("Escolha o cliente do pedido.");
    if (itens.length === 0) return setErroLocal("Adicione ao menos um item ao pedido.");
    aoSalvar(Number(clienteId), itens);
  }

  return (
    <Form onSubmit={enviar} noValidate>
      <Modal.Body>
        {(erroLocal || erro) && <Alert variant="danger">{erroLocal || erro}</Alert>}

        <Form.Group controlId="pedido-cliente" className="mb-4">
          <Form.Label>Cliente</Form.Label>
          <Form.Select value={clienteId} onChange={(e) => setClienteId(e.target.value)}>
            <option value="">Selecione...</option>
            {clientes.map((cliente) => (
              <option key={cliente.id} value={cliente.id}>
                {cliente.nome}
              </option>
            ))}
          </Form.Select>
        </Form.Group>

        <h2 className="h6">Itens do pedido</h2>
        <Row className="g-2 align-items-end mb-3">
          <Col md={7}>
            <Form.Label htmlFor="pedido-produto" className="small text-muted mb-1">
              Produto
            </Form.Label>
            <Form.Select id="pedido-produto" value={produtoId} onChange={(e) => setProdutoId(e.target.value)}>
              <option value="">Selecione...</option>
              {produtosDisponiveis.map((produto) => (
                <option key={produto.id} value={produto.id}>
                  {produto.nome} - {formatarMoeda(produto.preco)} (restam {produto.quantidade})
                </option>
              ))}
            </Form.Select>
          </Col>
          <Col xs={6} md={2}>
            <Form.Label htmlFor="pedido-quantidade" className="small text-muted mb-1">
              Qtd.
            </Form.Label>
            <Form.Control
              id="pedido-quantidade"
              type="number"
              min="1"
              step="1"
              value={quantidade}
              onChange={(e) => setQuantidade(e.target.value)}
            />
          </Col>
          <Col xs={6} md={3}>
            <Button variant="outline-primary" className="w-100" onClick={adicionarItem}>
              Adicionar
            </Button>
          </Col>
        </Row>

        {itens.length === 0 ? (
          <p className="text-muted small mb-0">Nenhum item adicionado ainda.</p>
        ) : (
          <Table size="sm" responsive className="align-middle mb-0">
            <thead>
              <tr>
                <th>Produto</th>
                <th className="text-end">Qtd.</th>
                <th className="text-end">Preço</th>
                <th className="text-end">Subtotal</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {itens.map((item) => (
                <tr key={item.produtoId}>
                  <td>{item.nome}</td>
                  <td className="text-end">{item.quantidade}</td>
                  <td className="text-end">{formatarMoeda(item.precoPraticado)}</td>
                  <td className="text-end">{formatarMoeda(item.precoPraticado * item.quantidade)}</td>
                  <td className="text-end">
                    <Button variant="link" size="sm" className="text-danger p-0" onClick={() => removerItem(item.produtoId)}>
                      Remover
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <th colSpan={3} className="text-end">
                  Total
                </th>
                <th className="text-end">{formatarMoeda(calcularTotal(itens))}</th>
                <th></th>
              </tr>
            </tfoot>
          </Table>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar} disabled={salvando}>
          Cancelar
        </Button>
        <Button type="submit" variant="primary" disabled={salvando}>
          {salvando ? "Salvando..." : "Criar pedido"}
        </Button>
      </Modal.Footer>
    </Form>
  );
}
