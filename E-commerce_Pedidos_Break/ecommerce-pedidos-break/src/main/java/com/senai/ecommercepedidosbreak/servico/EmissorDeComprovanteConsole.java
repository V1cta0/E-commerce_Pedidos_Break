package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.util.PedidoUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Implementação de verdade, simples: escreve o recibo no log. Trocável por e-mail ou PDF sem mexer no serviço. */
@Component
public class EmissorDeComprovanteConsole implements EmissorDeComprovante {

    private static final Logger LOG = LoggerFactory.getLogger(EmissorDeComprovanteConsole.class);

    @Override
    public void emitir(Pedido pedido) {
        LOG.info("Comprovante do pedido {} ({}):{}{}", pedido.getNumero(), pedido.getNomeDaFormaDePagamento(),
                System.lineSeparator(), PedidoUtils.montarRecibo(pedido.getItens()));
    }
}
