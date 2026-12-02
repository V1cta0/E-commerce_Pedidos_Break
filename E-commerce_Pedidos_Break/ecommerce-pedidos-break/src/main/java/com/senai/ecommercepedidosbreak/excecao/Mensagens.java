package com.senai.ecommercepedidosbreak.excecao;

public final class Mensagens {

    private Mensagens() {
    }

    public static final String CAMPO_OBRIGATORIO =
            "O campo '%s' é obrigatório. Preencha-o e tente novamente.";
    public static final String VALOR_NEGATIVO =
            "O campo '%s' não pode ser negativo (recebido: %s). Informe um valor maior ou igual a zero.";
    public static final String VALOR_NAO_POSITIVO =
            "O campo '%s' deve ser maior que zero (recebido: %s). Informe um valor positivo.";
    public static final String VALOR_FORA_DO_INTERVALO =
            "O campo '%s' deve estar entre %d e %d (recebido: %d). Informe um valor dentro desse intervalo.";
    public static final String EMAIL_INVALIDO =
            "E-mail inválido: '%s'. Use o formato nome@dominio.com.";
    public static final String DOCUMENTO_INVALIDO =
            "Documento inválido: '%s'. Informe um CPF (11 dígitos) ou CNPJ (14 dígitos), com ou sem pontuação.";
    public static final String TELEFONE_INVALIDO =
            "Telefone inválido: '%s'. Informe DDD + número (10 ou 11 dígitos), como (16) 99999-1234.";
    public static final String UF_INVALIDA =
            "UF inválida: '%s'. Informe a sigla do estado com 2 letras, como SP.";
    public static final String CEP_INVALIDO =
            "CEP inválido: '%s'. Informe 8 dígitos, como 76900-000.";
    public static final String DATA_NO_PASSADO =
            "O campo '%s' (%s) já passou. Informe uma data de hoje em diante.";
    public static final String TAXA_ACIMA_DO_MAXIMO =
            "A taxa de desconto (%s%%) passa de 100%%. Informe um percentual entre 0 e 100.";

    public static final String CLIENTE_DUPLICADO =
            "Já existe um cliente cadastrado com o documento '%s'. Use o cadastro existente.";
    public static final String CLIENTE_NAO_ENCONTRADO =
            "Nenhum cliente encontrado com o documento '%s'. Confira o número digitado ou cadastre o cliente.";

    public static final String ESTOQUE_INSUFICIENTE =
            "Estoque insuficiente para '%s': você pediu %d, mas restam %d unidade(s). "
                    + "Reduza a quantidade ou escolha outro produto.";
    public static final String PRODUTO_INDISPONIVEL =
            "O produto '%s' está esgotado ou indisponível no momento. Escolha outro produto.";
    public static final String PEDIDO_NAO_ACEITA_ITENS =
            "O pedido %s está %s e não aceita novos itens. Crie um novo pedido para continuar comprando.";
    public static final String PEDIDO_SEM_ITENS_SUBTOTAL =
            "Pedido sem itens não tem subtotal. Adicione ao menos um item.";
    public static final String PEDIDO_SEM_ITENS_PAGAMENTO =
            "O pedido %s não tem itens. Adicione ao menos um produto antes de pagar.";
    public static final String PEDIDO_SEM_ITENS_FINALIZAR =
            "O pedido %s não tem itens. Adicione ao menos um produto antes de finalizar.";
    public static final String PEDIDO_JA_PAGO =
            "O pedido %s já foi pago (situação: %s). Não é possível pagá-lo novamente.";
    public static final String PEDIDO_CANCELADO =
            "O pedido %s está cancelado e não pode ser pago. Crie um novo pedido.";
    public static final String PEDIDO_NAO_PAGO =
            "O pedido %s ainda não foi pago (situação: %s). Pague o pedido antes de finalizar.";

    public static final String VALOR_PAGAMENTO_DIVERGENTE =
            "O valor do pagamento (R$ %s) é diferente do total do pedido (R$ %s). "
                    + "Gere o pagamento com o valor correto.";
    public static final String PAGAMENTO_RECUSADO =
            "Pagamento de R$ %s via %s não foi concluído: %s. "
                    + "Tente novamente ou escolha outra forma de pagamento.";
    public static final String MOTIVO_CARTAO_NAO_AUTORIZADO =
            "a operadora não autorizou a transação";
    public static final String MOTIVO_GATEWAY_INDISPONIVEL =
            "não foi possível contatar a operadora do cartão";
    public static final String MOTIVO_BOLETO_VENCIDO =
            "o boleto venceu em %s";
    public static final String CARTAO_INVALIDO =
            "Número do cartão inválido: '%s'. Informe o cartão mascarado terminando com 4 dígitos, como **** 1234.";

    // ---- Pedido: cancelamento e exclusão (Aula 13) ----
    public static final String PEDIDO_JA_CANCELADO =
            "O pedido %s já está cancelado.";
    public static final String PEDIDO_NAO_CANCELAVEL =
            "O pedido %s está %s e não pode mais ser cancelado.";
    public static final String PEDIDO_NAO_EXCLUIVEL =
            "O pedido %s está %s e não pode ser excluído. Pedido pago não se exclui: cancele-o.";
    public static final String PEDIDO_NAO_ENCONTRADO =
            "Nenhum pedido encontrado com o número '%s'. Confira o número digitado.";
    public static final String TRANSICAO_NAO_PERMITIDA =
            "A situação %s não pode ser definida por esta operação. Use ENVIADO ou CANCELADO.";
    public static final String PAGAMENTO_NAO_ENCONTRADO =
            "O pedido %s ainda não tem pagamento registrado.";
    public static final String PEDIDO_SEM_ITENS_SOLICITADOS =
            "Informe ao menos um item para criar o pedido.";

    // ---- Persistência (Aulas 12, 13 e 14) ----
    public static final String REGISTRO_SEM_ID =
            "%s sem id não pode ser %s.";
    public static final String PRODUTO_DUPLICADO =
            "Já existe um produto cadastrado com o código '%s' ou com o nome '%s'. Use o cadastro existente.";
    public static final String PRODUTO_NAO_ENCONTRADO =
            "Produto %d não encontrado. Confira o código informado.";
    public static final String PRODUTO_EM_PEDIDOS =
            "O produto %d está em pedidos e não pode ser excluído. Use a inativação para tirá-lo de linha.";
    public static final String CLIENTE_EMAIL_DUPLICADO =
            "Já existe um cliente cadastrado com o e-mail '%s'. Use o cadastro existente.";
    public static final String CLIENTE_NAO_ENCONTRADO_ID =
            "Cliente %d não encontrado. Confira o código informado.";
    public static final String CLIENTE_COM_PEDIDOS =
            "O cliente %d tem pedidos e não pode ser excluído: o histórico de vendas precisa ser preservado.";
    public static final String CONFLITO_DE_VERSAO =
            "O registro foi alterado por outra pessoa enquanto você o editava. Recarregue e tente de novo.";
    public static final String FALHA_AO_GRAVAR =
            "Falha ao gravar %s. Tente novamente ou fale com o suporte.";
    public static final String FALHA_AO_EXCLUIR =
            "Falha ao excluir %s. Tente novamente ou fale com o suporte.";

    public static final String IMPORTACAO_ARQUIVO =
            "Não foi possível ler o arquivo '%s'. Verifique se ele existe, se você tem permissão "
                    + "de leitura e se está salvo em UTF-8.";
    public static final String IMPORTACAO_LINHA_IGNORADA =
            "Linha %d ignorada: %s";
    public static final String IMPORTACAO_CAMPOS =
            "esperado 'codigo;nome;preco;estoque', mas a linha tem %d campo(s). Corrija a linha no arquivo.";
    public static final String IMPORTACAO_NUMERO =
            "'%s' não é um número válido para %s. Corrija o valor no arquivo.";
}
