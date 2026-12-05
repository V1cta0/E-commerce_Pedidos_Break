import { useState } from "react";
import { Button, Card, Col, Form, Modal, Row, Table } from "react-bootstrap";
import CabecalhoPagina from "../components/CabecalhoPagina";
import Carregando from "../components/Carregando";
import ConfirmarModal from "../components/ConfirmarModal";
import DetalhesPedido from "../components/DetalhesPedido";
import Feedback from "../components/Feedback";
import MensagemErro from "../components/MensagemErro";
import PagamentoForm from "../components/PagamentoForm";
import PedidoForm from "../components/PedidoForm";
import SeloSituacao from "../components/SeloSituacao";
import useFetch from "../hooks/useFetch";
import {
  SITUACOES,
  calcularTotal,
  cancelarPedido,
  criarPedido,
  enviarPedido,
  excluirPedido,
  pagarPedido,
} from "../services/pedidoService";
import { formatarData, formatarMoeda } from "../utils/formatadores";

export default function Pedidos() {
  const pedidos = useFetch("pedidos");
  const clientes = useFetch("clientes");
  const produtos = useFetch("produtos");

  const [busca, setBusca] = useState("");
  const [filtroSituacao, setFiltroSituacao] = useState("");
  const [mensagem, setMensagem] = useState(null);

  // Qual modal está aberto: "novo" | "pagar" | "detalhes" | "cancelar" | "excluir" | null
  const [acao, setAcao] = useState({ tipo: null, pedido: null });
  const [erroModal, setErroModal] = useState("");
  const [processando, setProcessando] = useState(false);

  const carregando = pedidos.carregando || clientes.carregando || produtos.carregando;
  const erro = pedidos.erro || clientes.erro || produtos.erro;

  function recarregarTudo() {
    pedidos.recarregar();
    clientes.recarregar();
    produtos.recarregar();
  }

  function nomeDoCliente(id) {
    const cliente = clientes.dados.find((c) => c.id === id);
    return cliente ? cliente.nome : "Cliente removido";
  }

  const pedidosFiltrados = [...pedidos.dados]
    .sort((a, b) => b.data.localeCompare(a.data))
    .filter((pedido) => {
      const texto = `${pedido.numero} ${nomeDoCliente(pedido.clienteId)}`.toLowerCase();
      return texto.includes(busca.toLowerCase()) && (!filtroSituacao || pedido.situacao === filtroSituacao);
    });

  function abrir(tipo, pedido = null) {
    setErroModal("");
    setAcao({ tipo, pedido });
  }

  function fechar() {
    setAcao({ tipo: null, pedido: null });
  }

  // Executa uma ação do serviço, mostra o resultado e atualiza as listas.
  // "naModal" = o erro aparece dentro do modal (formulários); senão, no aviso da página.
  async function executar(funcao, textoSucesso, naModal = false) {
    setProcessando(true);
    setErroModal("");
    try {
      await funcao();
      fechar();
      setMensagem({ tipo: "success", texto: textoSucesso });
      recarregarTudo();
    } catch (e) {
      if (naModal) {
        setErroModal(e.message);
      } else {
        fechar();
        setMensagem({ tipo: "danger", texto: e.message });
      }
    } finally {
      setProcessando(false);
    }
  }

  const criar = (clienteId, itens) =>
    executar(() => criarPedido(clienteId, itens), "Pedido criado com sucesso.", true);

  const pagar = (forma, dados) =>
    executar(
      () => pagarPedido(acao.pedido, forma, dados),
      `Pedido ${acao.pedido.numero} pago com ${forma}.`,
      true
    );

  const enviar = (pedido) =>
    executar(() => enviarPedido(pedido), `Pedido ${pedido.numero} enviado.`);

  const cancelar = () =>
    executar(() => cancelarPedido(acao.pedido), `Pedido ${acao.pedido.numero} cancelado e estoque devolvido.`);

  const excluir = () =>
    executar(() => excluirPedido(acao.pedido), `Pedido ${acao.pedido.numero} excluído.`);

  return (
    <>
      <CabecalhoPagina titulo="Pedidos" subtitulo="Criação, pagamento e acompanhamento">
        <Button variant="primary" onClick={() => abrir("novo")} disabled={carregando || !!erro}>
          Novo pedido
        </Button>
      </CabecalhoPagina>

      <Feedback mensagem={mensagem} aoFechar={() => setMensagem(null)} />

      <Card className="shadow-sm border-0">
        <Card.Body>
          <Row className="g-2">
            <Col md={8}>
              <Form.Control
                type="search"
                placeholder="Buscar por número do pedido ou cliente"
                aria-label="Buscar pedidos"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
              />
            </Col>
            <Col md={4}>
              <Form.Select
                aria-label="Filtrar por situação"
                value={filtroSituacao}
                onChange={(e) => setFiltroSituacao(e.target.value)}
              >
                <option value="">Todas as situações</option>
                {SITUACOES.map((situacao) => (
                  <option key={situacao} value={situacao}>
                    {situacao}
                  </option>
                ))}
              </Form.Select>
            </Col>
          </Row>
        </Card.Body>

        {carregando && <Carregando />}
        {erro && <MensagemErro texto={erro} aoTentarNovamente={recarregarTudo} />}

        {!carregando && !erro && (
          <Table responsive hover className="mb-0 align-middle">
            <thead>
              <tr>
                <th>Número</th>
                <th>Cliente</th>
                <th>Data</th>
                <th className="text-end">Total</th>
                <th>Situação</th>
                <th className="text-end">Ações</th>
              </tr>
            </thead>
            <tbody>
              {pedidosFiltrados.length === 0 && (
                <tr>
                  <td colSpan={6} className="text-center text-muted py-4">
                    Nenhum pedido encontrado.
                  </td>
                </tr>
              )}
              {pedidosFiltrados.map((pedido) => (
                <tr key={pedido.id}>
                  <td>{pedido.numero}</td>
                  <td>{nomeDoCliente(pedido.clienteId)}</td>
                  <td>{formatarData(pedido.data)}</td>
                  <td className="text-end">{formatarMoeda(calcularTotal(pedido.itens))}</td>
                  <td>
                    <SeloSituacao situacao={pedido.situacao} />
                  </td>
                  <td className="text-end text-nowrap">
                    <Button variant="outline-secondary" size="sm" className="me-1" onClick={() => abrir("detalhes", pedido)}>
                      Detalhes
                    </Button>
                    {pedido.situacao === "ABERTO" && (
                      <Button variant="success" size="sm" className="me-1" onClick={() => abrir("pagar", pedido)}>
                        Pagar
                      </Button>
                    )}
                    {pedido.situacao === "PAGO" && (
                      <Button variant="primary" size="sm" className="me-1" onClick={() => enviar(pedido)}>
                        Enviar
                      </Button>
                    )}
                    {(pedido.situacao === "ABERTO" || pedido.situacao === "PAGO") && (
                      <Button variant="outline-warning" size="sm" className="me-1" onClick={() => abrir("cancelar", pedido)}>
                        Cancelar
                      </Button>
                    )}
                    {(pedido.situacao === "ABERTO" || pedido.situacao === "CANCELADO") && (
                      <Button variant="outline-danger" size="sm" onClick={() => abrir("excluir", pedido)}>
                        Excluir
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      <Modal show={acao.tipo === "novo"} onHide={fechar} centered size="lg">
        <Modal.Header closeButton>
          <Modal.Title className="h5">Novo pedido</Modal.Title>
        </Modal.Header>
        {acao.tipo === "novo" && (
          <PedidoForm
            clientes={clientes.dados}
            produtos={produtos.dados}
            erro={erroModal}
            salvando={processando}
            aoSalvar={criar}
            aoCancelar={fechar}
          />
        )}
      </Modal>

      <Modal show={acao.tipo === "pagar"} onHide={fechar} centered>
        <Modal.Header closeButton>
          <Modal.Title className="h5">Pagamento</Modal.Title>
        </Modal.Header>
        {acao.tipo === "pagar" && (
          <PagamentoForm
            pedido={acao.pedido}
            erro={erroModal}
            salvando={processando}
            aoPagar={pagar}
            aoCancelar={fechar}
          />
        )}
      </Modal>

      <Modal show={acao.tipo === "detalhes"} onHide={fechar} centered size="lg">
        <Modal.Header closeButton>
          <Modal.Title className="h5">Pedido {acao.pedido && acao.pedido.numero}</Modal.Title>
        </Modal.Header>
        {acao.tipo === "detalhes" && (
          <DetalhesPedido
            pedido={acao.pedido}
            nomeDoCliente={nomeDoCliente(acao.pedido.clienteId)}
            aoFechar={fechar}
          />
        )}
      </Modal>

      <ConfirmarModal
        mostrar={acao.tipo === "cancelar"}
        titulo="Cancelar pedido"
        texto={
          acao.pedido &&
          `Cancelar o pedido ${acao.pedido.numero}? Os itens voltam para o estoque. O pedido continua no histórico como CANCELADO.`
        }
        textoBotao="Cancelar pedido"
        variante="warning"
        processando={processando}
        aoConfirmar={cancelar}
        aoCancelar={fechar}
      />

      <ConfirmarModal
        mostrar={acao.tipo === "excluir"}
        titulo="Excluir pedido"
        texto={
          acao.pedido &&
          `Excluir definitivamente o pedido ${acao.pedido.numero}? Os itens são apagados junto. Esta ação não pode ser desfeita.`
        }
        textoBotao="Excluir"
        processando={processando}
        aoConfirmar={excluir}
        aoCancelar={fechar}
      />
    </>
  );
}
