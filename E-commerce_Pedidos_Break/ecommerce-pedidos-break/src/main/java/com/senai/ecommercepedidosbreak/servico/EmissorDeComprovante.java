package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.modelo.Pedido;

/**
 * Colaborador externo do pagamento (e-mail, PDF, nota fiscal...). Fica atrás de uma interface para
 * que os testes o substituam por um dublê (Aula 11) e provem, por exemplo, que um pagamento recusado
 * NÃO emite comprovante.
 */
public interface EmissorDeComprovante {

    void emitir(Pedido pedido);
}
