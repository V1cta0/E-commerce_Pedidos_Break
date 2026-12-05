import { Badge, Card, Col, Row, Table } from "react-bootstrap";
import Carregando from "../components/Carregando";
import CabecalhoPagina from "../components/CabecalhoPagina";
import MensagemErro from "../components/MensagemErro";
import SeloSituacao from "../components/SeloSituacao";
import useFetch from "../hooks/useFetch";
import { calcularTotal } from "../services/pedidoService";
import { formatarData, formatarMoeda } from "../utils/formatadores";

const LIMITE_ESTOQUE_BAIXO = 3;

function Indicador({ titulo, valor, detalhe, cor }) {
  return (
    <Card className="shadow-sm h-100 border-0">
      <Card.Body>
        <Card.Subtitle className="text-muted small text-uppercase mb-2">{titulo}</Card.Subtitle>
        <Card.Title className={`display-6 mb-1 text-${cor}`}>{valor}</Card.Title>
        <Card.Text className="text-muted small mb-0">{detalhe}</Card.Text>
      </Card.Body>
    </Card>
  );
}

export default function Dashboard() {
  const produtos = useFetch("produtos");
  const clientes = useFetch("clientes");
  const pedidos = useFetch("pedidos");

  if (produtos.carregando || clientes.carregando || pedidos.carregando) return <Carregando />;

  const erro = produtos.erro || clientes.erro || pedidos.erro;
  if (erro) {
    return (
      <MensagemErro
        texto={erro}
        aoTentarNovamente={() => {
          produtos.recarregar();
          clientes.recarregar();
          pedidos.recarregar();
        }}
      />
    );
  }

  const produtosAtivos = produtos.dados.filter((p) => p.ativo);
  const pedidosAbertos = pedidos.dados.filter((p) => p.situacao === "ABERTO");
  const faturamento = pedidos.dados
    .filter((p) => ["PAGO", "ENVIADO", "ENTREGUE"].includes(p.situacao))
    .reduce((soma, p) => soma + calcularTotal(p.itens), 0);
  const estoqueBaixo = produtosAtivos.filter((p) => p.quantidade <= LIMITE_ESTOQUE_BAIXO);
  const ultimosPedidos = [...pedidos.dados].sort((a, b) => b.data.localeCompare(a.data)).slice(0, 5);

  function nomeDoCliente(id) {
    const cliente = clientes.dados.find((c) => c.id === id);
    return cliente ? cliente.nome : "Cliente removido";
  }

  return (
    <>
      <CabecalhoPagina titulo="Painel" subtitulo="Visão geral da loja" />

      <Row className="g-3 mb-4">
        <Col sm={6} lg={3}>
          <Indicador titulo="Produtos ativos" valor={produtosAtivos.length} detalhe={`${produtos.dados.length} cadastrados`} cor="primary" />
        </Col>
        <Col sm={6} lg={3}>
          <Indicador titulo="Clientes" valor={clientes.dados.length} detalhe="cadastros ativos" cor="primary" />
        </Col>
        <Col sm={6} lg={3}>
          <Indicador titulo="Pedidos em aberto" valor={pedidosAbertos.length} detalhe="aguardando pagamento" cor="warning" />
        </Col>
        <Col sm={6} lg={3}>
          <Indicador titulo="Faturamento" valor={formatarMoeda(faturamento)} detalhe="pedidos pagos e enviados" cor="success" />
        </Col>
      </Row>

      <Row className="g-3">
        <Col lg={7}>
          <Card className="shadow-sm border-0 h-100">
            <Card.Header className="bg-white fw-semibold">Últimos pedidos</Card.Header>
            <Table responsive hover className="mb-0 align-middle">
              <thead>
                <tr>
                  <th>Número</th>
                  <th>Cliente</th>
                  <th>Data</th>
                  <th className="text-end">Total</th>
                  <th>Situação</th>
                </tr>
              </thead>
              <tbody>
                {ultimosPedidos.length === 0 && (
                  <tr>
                    <td colSpan={5} className="text-center text-muted py-4">
                      Nenhum pedido ainda.
                    </td>
                  </tr>
                )}
                {ultimosPedidos.map((pedido) => (
                  <tr key={pedido.id}>
                    <td>{pedido.numero}</td>
                    <td>{nomeDoCliente(pedido.clienteId)}</td>
                    <td>{formatarData(pedido.data)}</td>
                    <td className="text-end">{formatarMoeda(calcularTotal(pedido.itens))}</td>
                    <td>
                      <SeloSituacao situacao={pedido.situacao} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          </Card>
        </Col>

        <Col lg={5}>
          <Card className="shadow-sm border-0 h-100">
            <Card.Header className="bg-white fw-semibold">Estoque baixo</Card.Header>
            <Table responsive hover className="mb-0 align-middle">
              <thead>
                <tr>
                  <th>Produto</th>
                  <th className="text-end">Estoque</th>
                </tr>
              </thead>
              <tbody>
                {estoqueBaixo.length === 0 && (
                  <tr>
                    <td colSpan={2} className="text-center text-muted py-4">
                      Todos os produtos com estoque confortável.
                    </td>
                  </tr>
                )}
                {estoqueBaixo.map((produto) => (
                  <tr key={produto.id}>
                    <td>{produto.nome}</td>
                    <td className="text-end">
                      <Badge bg={produto.quantidade === 0 ? "danger" : "warning"} text={produto.quantidade === 0 ? undefined : "dark"}>
                        {produto.quantidade === 0 ? "Esgotado" : `${produto.quantidade} un.`}
                      </Badge>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          </Card>
        </Col>
      </Row>
    </>
  );
}
