import { Button, Modal, Table } from "react-bootstrap";
import { calcularTotal } from "../services/pedidoService";
import { formatarData, formatarMoeda } from "../utils/formatadores";
import SeloSituacao from "./SeloSituacao";

export default function DetalhesPedido({ pedido, nomeDoCliente, aoFechar }) {
  return (
    <>
      <Modal.Body>
        <dl className="row mb-3">
          <dt className="col-sm-4">Cliente</dt>
          <dd className="col-sm-8">{nomeDoCliente}</dd>
          <dt className="col-sm-4">Criado em</dt>
          <dd className="col-sm-8">{formatarData(pedido.data)}</dd>
          <dt className="col-sm-4">Situação</dt>
          <dd className="col-sm-8">
            <SeloSituacao situacao={pedido.situacao} />
          </dd>
          {pedido.formaPagamento && (
            <>
              <dt className="col-sm-4">Pagamento</dt>
              <dd className="col-sm-8">
                {pedido.formaPagamento} em {formatarData(pedido.dataPagamento)}
              </dd>
            </>
          )}
        </dl>
        <Table size="sm" responsive className="align-middle mb-0">
          <thead>
            <tr>
              <th>Produto</th>
              <th className="text-end">Qtd.</th>
              <th className="text-end">Preço praticado</th>
              <th className="text-end">Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {pedido.itens.map((item) => (
              <tr key={item.produtoId}>
                <td>{item.nome}</td>
                <td className="text-end">{item.quantidade}</td>
                <td className="text-end">{formatarMoeda(item.precoPraticado)}</td>
                <td className="text-end">{formatarMoeda(item.precoPraticado * item.quantidade)}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <th colSpan={3} className="text-end">
                Total
              </th>
              <th className="text-end">{formatarMoeda(calcularTotal(pedido.itens))}</th>
            </tr>
          </tfoot>
        </Table>
      </Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoFechar}>
          Fechar
        </Button>
      </Modal.Footer>
    </>
  );
}
