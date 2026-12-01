package com.senai.ecommercepedidosbreak.excecao;

/**
 * Falha da camada de persistência, vista de cima. Quem está acima do repositório nunca vê
 * {@code SQLException} nem exceção do Hibernate: vê esta, com mensagem de negócio e a causa
 * original preservada em {@link #getCause()} (Aula 12). É unchecked, então provoca rollback
 * no {@code @Transactional} sem precisar de {@code rollbackFor}.
 */
public class RepositorioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RepositorioException(String mensagem) {
        super(mensagem);
    }

    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
