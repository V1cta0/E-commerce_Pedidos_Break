package com.senai.ecommercepedidosbreak.fluxo;

import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.servico.EmissorDeComprovante;

import java.util.ArrayList;
import java.util.List;

/**
 * FAKE (Aula 11): implementação simplificada de verdade, com uma lista no lugar do e-mail/PDF.
 * Escolhido no lugar de um mock quando o que importa é o RESULTADO ("que comprovantes saíram?"),
 * e não a sequência exata de chamadas. Fica mais legível e não quebra a cada refatoração.
 */
public class EmissorDeComprovanteFake implements EmissorDeComprovante {

    private final List<String> numerosEmitidos = new ArrayList<>();

    @Override
    public void emitir(Pedido pedido) {
        numerosEmitidos.add(pedido.getNumero());
    }

    public List<String> getNumerosEmitidos() {
        return numerosEmitidos;
    }
}
