import { useState } from "react";
import { Alert, Button, Col, Form, Modal, Row } from "react-bootstrap";

const VAZIO = { codigo: "", nome: "", descricao: "", preco: "", quantidade: "" };

// Formulário de produto (cadastro e edição). "produto" vazio = novo.
export default function ProdutoForm({ produto, erro, salvando, aoSalvar, aoCancelar }) {
  const [dados, setDados] = useState(
    produto
      ? {
          codigo: produto.codigo,
          nome: produto.nome,
          descricao: produto.descricao,
          preco: String(produto.preco),
          quantidade: String(produto.quantidade),
        }
      : VAZIO
  );
  const [erros, setErros] = useState({});

  function alterar(evento) {
    setDados({ ...dados, [evento.target.name]: evento.target.value });
  }

  function validar() {
    const novosErros = {};
    if (!dados.codigo.trim()) novosErros.codigo = "Informe o código.";
    if (!dados.nome.trim()) novosErros.nome = "Informe o nome.";
    const preco = Number(dados.preco);
    if (dados.preco === "" || Number.isNaN(preco) || preco < 0) {
      novosErros.preco = "Informe um preço válido (zero ou mais).";
    }
    const quantidade = Number(dados.quantidade);
    if (dados.quantidade === "" || !Number.isInteger(quantidade) || quantidade < 0) {
      novosErros.quantidade = "Informe um número inteiro (zero ou mais).";
    }
    setErros(novosErros);
    return Object.keys(novosErros).length === 0;
  }

  function enviar(evento) {
    evento.preventDefault();
    if (validar()) aoSalvar(dados);
  }

  return (
    <Form onSubmit={enviar} noValidate>
      <Modal.Body>
        {erro && <Alert variant="danger">{erro}</Alert>}
        <Row className="g-3">
          <Col md={4}>
            <Form.Group controlId="produto-codigo">
              <Form.Label>Código</Form.Label>
              <Form.Control name="codigo" value={dados.codigo} onChange={alterar} isInvalid={!!erros.codigo} />
              <Form.Control.Feedback type="invalid">{erros.codigo}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={8}>
            <Form.Group controlId="produto-nome">
              <Form.Label>Nome</Form.Label>
              <Form.Control name="nome" value={dados.nome} onChange={alterar} isInvalid={!!erros.nome} />
              <Form.Control.Feedback type="invalid">{erros.nome}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col xs={12}>
            <Form.Group controlId="produto-descricao">
              <Form.Label>Descrição</Form.Label>
              <Form.Control as="textarea" rows={2} name="descricao" value={dados.descricao} onChange={alterar} />
            </Form.Group>
          </Col>
          <Col md={6}>
            <Form.Group controlId="produto-preco">
              <Form.Label>Preço (R$)</Form.Label>
              <Form.Control
                type="number"
                step="0.01"
                min="0"
                name="preco"
                value={dados.preco}
                onChange={alterar}
                isInvalid={!!erros.preco}
              />
              <Form.Control.Feedback type="invalid">{erros.preco}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={6}>
            <Form.Group controlId="produto-quantidade">
              <Form.Label>Quantidade em estoque</Form.Label>
              <Form.Control
                type="number"
                step="1"
                min="0"
                name="quantidade"
                value={dados.quantidade}
                onChange={alterar}
                isInvalid={!!erros.quantidade}
              />
              <Form.Control.Feedback type="invalid">{erros.quantidade}</Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>
      </Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar} disabled={salvando}>
          Cancelar
        </Button>
        <Button type="submit" variant="primary" disabled={salvando}>
          {salvando ? "Salvando..." : "Salvar"}
        </Button>
      </Modal.Footer>
    </Form>
  );
}
