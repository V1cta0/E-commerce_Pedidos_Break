import { useState } from "react";
import { Badge, Button, Card, Col, Form, Modal, Row, Table } from "react-bootstrap";
import CabecalhoPagina from "../components/CabecalhoPagina";
import Carregando from "../components/Carregando";
import ConfirmarModal from "../components/ConfirmarModal";
import Feedback from "../components/Feedback";
import MensagemErro from "../components/MensagemErro";
import ProdutoForm from "../components/ProdutoForm";
import useFetch from "../hooks/useFetch";
import {
  alterarSituacaoProduto,
  atualizarProduto,
  cadastrarProduto,
  excluirProduto,
} from "../services/produtoService";
import { formatarMoeda } from "../utils/formatadores";

export default function Produtos() {
  const { dados: produtos, carregando, erro, recarregar } = useFetch("produtos");

  const [busca, setBusca] = useState("");
  const [mostrarInativos, setMostrarInativos] = useState(false);
  const [mensagem, setMensagem] = useState(null);

  const [formAberto, setFormAberto] = useState(false);
  const [produtoEmEdicao, setProdutoEmEdicao] = useState(null); // null = novo
  const [erroForm, setErroForm] = useState("");
  const [produtoParaExcluir, setProdutoParaExcluir] = useState(null);
  const [processando, setProcessando] = useState(false);

  const produtosFiltrados = produtos.filter((produto) => {
    const combinaBusca =
      produto.nome.toLowerCase().includes(busca.toLowerCase()) ||
      produto.codigo.toLowerCase().includes(busca.toLowerCase());
    return combinaBusca && (mostrarInativos || produto.ativo);
  });

  function abrirNovo() {
    setProdutoEmEdicao(null);
    setErroForm("");
    setFormAberto(true);
  }

  function abrirEdicao(produto) {
    setProdutoEmEdicao(produto);
    setErroForm("");
    setFormAberto(true);
  }

  async function salvar(dados) {
    setProcessando(true);
    setErroForm("");
    try {
      if (produtoEmEdicao) {
        await atualizarProduto(produtoEmEdicao.id, dados);
      } else {
        await cadastrarProduto(dados);
      }
      setFormAberto(false);
      setMensagem({ tipo: "success", texto: `Produto ${produtoEmEdicao ? "atualizado" : "cadastrado"} com sucesso.` });
      await recarregar();
    } catch (e) {
      setErroForm(e.message);
    } finally {
      setProcessando(false);
    }
  }

  async function alternarSituacao(produto) {
    try {
      await alterarSituacaoProduto(produto.id, !produto.ativo);
      setMensagem({
        tipo: "success",
        texto: `Produto "${produto.nome}" ${produto.ativo ? "inativado" : "reativado"}.`,
      });
      await recarregar();
    } catch (e) {
      setMensagem({ tipo: "danger", texto: e.message });
    }
  }

  async function confirmarExclusao() {
    setProcessando(true);
    try {
      await excluirProduto(produtoParaExcluir.id);
      setMensagem({ tipo: "success", texto: `Produto "${produtoParaExcluir.nome}" excluído.` });
      await recarregar();
    } catch (e) {
      setMensagem({ tipo: "danger", texto: e.message });
    } finally {
      setProcessando(false);
      setProdutoParaExcluir(null);
    }
  }

  return (
    <>
      <CabecalhoPagina titulo="Produtos" subtitulo="Catálogo e controle de estoque">
        <Button variant="primary" onClick={abrirNovo}>
          Novo produto
        </Button>
      </CabecalhoPagina>

      <Feedback mensagem={mensagem} aoFechar={() => setMensagem(null)} />

      <Card className="shadow-sm border-0">
        <Card.Body>
          <Row className="g-2 align-items-center">
            <Col md={6}>
              <Form.Control
                type="search"
                placeholder="Buscar por nome ou código"
                aria-label="Buscar produtos"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
              />
            </Col>
            <Col md={6}>
              <Form.Check
                type="switch"
                id="mostrar-inativos"
                label="Mostrar produtos inativos"
                checked={mostrarInativos}
                onChange={(e) => setMostrarInativos(e.target.checked)}
              />
            </Col>
          </Row>
        </Card.Body>

        {carregando && <Carregando />}
        {erro && <MensagemErro texto={erro} aoTentarNovamente={recarregar} />}

        {!carregando && !erro && (
          <Table responsive hover className="mb-0 align-middle">
            <thead>
              <tr>
                <th>Código</th>
                <th>Nome</th>
                <th className="text-end">Preço</th>
                <th className="text-end">Estoque</th>
                <th>Situação</th>
                <th className="text-end">Ações</th>
              </tr>
            </thead>
            <tbody>
              {produtosFiltrados.length === 0 && (
                <tr>
                  <td colSpan={6} className="text-center text-muted py-4">
                    Nenhum produto encontrado.
                  </td>
                </tr>
              )}
              {produtosFiltrados.map((produto) => (
                <tr key={produto.id} className={produto.ativo ? "" : "text-muted"}>
                  <td>{produto.codigo}</td>
                  <td>
                    {produto.nome}
                    {produto.descricao && <div className="small text-muted">{produto.descricao}</div>}
                  </td>
                  <td className="text-end">{formatarMoeda(produto.preco)}</td>
                  <td className="text-end">
                    {produto.quantidade === 0 ? <Badge bg="danger">Esgotado</Badge> : produto.quantidade}
                  </td>
                  <td>
                    <Badge bg={produto.ativo ? "success" : "secondary"}>{produto.ativo ? "Ativo" : "Inativo"}</Badge>
                  </td>
                  <td className="text-end text-nowrap">
                    <Button variant="outline-primary" size="sm" className="me-1" onClick={() => abrirEdicao(produto)}>
                      Editar
                    </Button>
                    <Button
                      variant="outline-secondary"
                      size="sm"
                      className="me-1"
                      onClick={() => alternarSituacao(produto)}
                    >
                      {produto.ativo ? "Inativar" : "Reativar"}
                    </Button>
                    <Button variant="outline-danger" size="sm" onClick={() => setProdutoParaExcluir(produto)}>
                      Excluir
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      <Modal show={formAberto} onHide={() => setFormAberto(false)} centered>
        <Modal.Header closeButton>
          <Modal.Title className="h5">{produtoEmEdicao ? "Editar produto" : "Novo produto"}</Modal.Title>
        </Modal.Header>
        <ProdutoForm
          key={produtoEmEdicao ? produtoEmEdicao.id : "novo"}
          produto={produtoEmEdicao}
          erro={erroForm}
          salvando={processando}
          aoSalvar={salvar}
          aoCancelar={() => setFormAberto(false)}
        />
      </Modal>

      <ConfirmarModal
        mostrar={produtoParaExcluir !== null}
        titulo="Excluir produto"
        texto={
          produtoParaExcluir &&
          `Tem certeza que deseja excluir "${produtoParaExcluir.nome}"? Produto que já foi vendido não pode ser excluído: nesse caso, use Inativar.`
        }
        textoBotao="Excluir"
        processando={processando}
        aoConfirmar={confirmarExclusao}
        aoCancelar={() => setProdutoParaExcluir(null)}
      />
    </>
  );
}
