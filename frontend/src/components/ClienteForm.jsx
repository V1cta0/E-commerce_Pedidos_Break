import { useState } from "react";
import { Alert, Button, Col, Form, Modal, Row } from "react-bootstrap";
import { formatarDocumento } from "../utils/formatadores";
import { documentoValido, emailValido, telefoneValido, ufValida } from "../utils/validacoes";

const VAZIO = { nome: "", documento: "", email: "", telefone: "", cidade: "", uf: "" };

// Formulário de cliente (cadastro e edição). "cliente" vazio = novo.
export default function ClienteForm({ cliente, erro, salvando, aoSalvar, aoCancelar }) {
  const [dados, setDados] = useState(
    cliente ? { ...cliente, documento: formatarDocumento(cliente.documento) } : VAZIO
  );
  const [erros, setErros] = useState({});

  function alterar(evento) {
    setDados({ ...dados, [evento.target.name]: evento.target.value });
  }

  function validar() {
    const novosErros = {};
    if (!dados.nome.trim()) novosErros.nome = "Informe o nome.";
    if (!documentoValido(dados.documento)) novosErros.documento = "CPF (11 dígitos) ou CNPJ (14 dígitos).";
    if (!emailValido(dados.email)) novosErros.email = "Informe um e-mail válido.";
    if (!telefoneValido(dados.telefone)) novosErros.telefone = "Telefone com DDD (10 ou 11 dígitos).";
    if (!ufValida(dados.uf)) novosErros.uf = "Use 2 letras.";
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
          <Col md={8}>
            <Form.Group controlId="cliente-nome">
              <Form.Label>Nome</Form.Label>
              <Form.Control name="nome" value={dados.nome} onChange={alterar} isInvalid={!!erros.nome} />
              <Form.Control.Feedback type="invalid">{erros.nome}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="cliente-documento">
              <Form.Label>CPF / CNPJ</Form.Label>
              <Form.Control
                name="documento"
                value={dados.documento}
                onChange={alterar}
                isInvalid={!!erros.documento}
              />
              <Form.Control.Feedback type="invalid">{erros.documento}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={7}>
            <Form.Group controlId="cliente-email">
              <Form.Label>E-mail</Form.Label>
              <Form.Control
                type="email"
                name="email"
                value={dados.email}
                onChange={alterar}
                isInvalid={!!erros.email}
              />
              <Form.Control.Feedback type="invalid">{erros.email}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={5}>
            <Form.Group controlId="cliente-telefone">
              <Form.Label>Telefone (opcional)</Form.Label>
              <Form.Control
                name="telefone"
                value={dados.telefone}
                onChange={alterar}
                isInvalid={!!erros.telefone}
              />
              <Form.Control.Feedback type="invalid">{erros.telefone}</Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={9}>
            <Form.Group controlId="cliente-cidade">
              <Form.Label>Cidade (opcional)</Form.Label>
              <Form.Control name="cidade" value={dados.cidade} onChange={alterar} />
            </Form.Group>
          </Col>
          <Col md={3}>
            <Form.Group controlId="cliente-uf">
              <Form.Label>UF</Form.Label>
              <Form.Control
                name="uf"
                maxLength={2}
                value={dados.uf}
                onChange={alterar}
                isInvalid={!!erros.uf}
              />
              <Form.Control.Feedback type="invalid">{erros.uf}</Form.Control.Feedback>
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
