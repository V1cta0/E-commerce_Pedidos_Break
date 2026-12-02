package com.senai.ecommercepedidosbreak.excecao;

/**
 * Documento ou e-mail que já pertence a outro cliente. Continua sendo uma IllegalArgumentException
 * (os testes da Aula 10 seguem valendo), mas a API consegue distingui-la de um dado malformado: é 409, não 400.
 */
public class ClienteDuplicadoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public ClienteDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
