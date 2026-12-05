import { useState } from "react";
import { Button, Card, Form, Modal, Table } from "react-bootstrap";
import CabecalhoPagina from "../components/CabecalhoPagina";
import Carregando from "../components/Carregando";
import ClienteForm from "../components/ClienteForm";
import ConfirmarModal from "../components/ConfirmarModal";
import Feedback from "../components/Feedback";
import MensagemErro from "../components/MensagemErro";
import useFetch from "../hooks/useFetch";
import { atualizarCliente, cadastrarCliente, excluirCliente } from "../services/clienteService";
import { formatarDocumento } from "../utils/formatadores";

export default function Clientes() {
  const { dados: clientes, carregando, erro, recarregar } = useFetch("clientes");

  const [busca, setBusca] = useState("");
  const [mensagem, setMensagem] = useState(null);

  const [formAberto, setFormAberto] = useState(false);
  const [clienteEmEdicao, setClienteEmEdicao] = useState(null); // null = novo
  const [erroForm, setErroForm] = useState("");
  const [clienteParaExcluir, setClienteParaExcluir] = useState(null);
  const [processando, setProcessando] = useState(false);

  const digitosDaBusca = busca.replace(/\D/g, "");
  const clientesFiltrados = clientes.filter((cliente) => {
    const porNome = cliente.nome.toLowerCase().includes(busca.toLowerCase());
    const porEmail = cliente.email.toLowerCase().includes(busca.toLowerCase());
    const porDocumento = digitosDaBusca !== "" && cliente.documento.includes(digitosDaBusca);
    return porNome || porEmail || porDocumento;
  });

  function abrirNovo() {
    setClienteEmEdicao(null);
    setErroForm("");
    setFormAberto(true);
  }

  function abrirEdicao(cliente) {
    setClienteEmEdicao(cliente);
    setErroForm("");
    setFormAberto(true);
  }

  async function salvar(dados) {
    setProcessando(true);
    setErroForm("");
    try {
      if (clienteEmEdicao) {
        await atualizarCliente(clienteEmEdicao.id, dados);
      } else {
        await cadastrarCliente(dados);
      }
      setFormAberto(false);
      setMensagem({ tipo: "success", texto: `Cliente ${clienteEmEdicao ? "atualizado" : "cadastrado"} com sucesso.` });
      await recarregar();
    } catch (e) {
      setErroForm(e.message);
    } finally {
      setProcessando(false);
    }
  }

  async function confirmarExclusao() {
    setProcessando(true);
    try {
      await excluirCliente(clienteParaExcluir.id);
      setMensagem({ tipo: "success", texto: `Cliente "${clienteParaExcluir.nome}" excluído.` });
      await recarregar();
    } catch (e) {
      setMensagem({ tipo: "danger", texto: e.message });
    } finally {
      setProcessando(false);
      setClienteParaExcluir(null);
    }
  }

  return (
    <>
      <CabecalhoPagina titulo="Clientes" subtitulo="Cadastro de clientes da loja">
        <Button variant="primary" onClick={abrirNovo}>
          Novo cliente
        </Button>
      </CabecalhoPagina>

      <Feedback mensagem={mensagem} aoFechar={() => setMensagem(null)} />

      <Card className="shadow-sm border-0">
        <Card.Body>
          <Form.Control
            type="search"
            placeholder="Buscar por nome, e-mail ou CPF/CNPJ"
            aria-label="Buscar clientes"
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
          />
        </Card.Body>

        {carregando && <Carregando />}
        {erro && <MensagemErro texto={erro} aoTentarNovamente={recarregar} />}

        {!carregando && !erro && (
          <Table responsive hover className="mb-0 align-middle">
            <thead>
              <tr>
                <th>Nome</th>
                <th>CPF / CNPJ</th>
                <th>E-mail</th>
                <th>Telefone</th>
                <th>Cidade</th>
                <th className="text-end">Ações</th>
              </tr>
            </thead>
            <tbody>
              {clientesFiltrados.length === 0 && (
                <tr>
                  <td colSpan={6} className="text-center text-muted py-4">
                    Nenhum cliente encontrado.
                  </td>
                </tr>
              )}
              {clientesFiltrados.map((cliente) => (
                <tr key={cliente.id}>
                  <td>{cliente.nome}</td>
                  <td>{formatarDocumento(cliente.documento)}</td>
                  <td>{cliente.email}</td>
                  <td>{cliente.telefone || "-"}</td>
                  <td>{cliente.cidade ? `${cliente.cidade}/${cliente.uf}` : "-"}</td>
                  <td className="text-end text-nowrap">
                    <Button variant="outline-primary" size="sm" className="me-1" onClick={() => abrirEdicao(cliente)}>
                      Editar
                    </Button>
                    <Button variant="outline-danger" size="sm" onClick={() => setClienteParaExcluir(cliente)}>
                      Excluir
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      <Modal show={formAberto} onHide={() => setFormAberto(false)} centered size="lg">
        <Modal.Header closeButton>
          <Modal.Title className="h5">{clienteEmEdicao ? "Editar cliente" : "Novo cliente"}</Modal.Title>
        </Modal.Header>
        <ClienteForm
          key={clienteEmEdicao ? clienteEmEdicao.id : "novo"}
          cliente={clienteEmEdicao}
          erro={erroForm}
          salvando={processando}
          aoSalvar={salvar}
          aoCancelar={() => setFormAberto(false)}
        />
      </Modal>

      <ConfirmarModal
        mostrar={clienteParaExcluir !== null}
        titulo="Excluir cliente"
        texto={
          clienteParaExcluir &&
          `Tem certeza que deseja excluir "${clienteParaExcluir.nome}"? Cliente que já fez pedidos não pode ser excluído.`
        }
        textoBotao="Excluir"
        processando={processando}
        aoConfirmar={confirmarExclusao}
        aoCancelar={() => setClienteParaExcluir(null)}
      />
    </>
  );
}
