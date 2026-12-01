package com.senai.ecommercepedidosbreak.controlador;

import com.senai.ecommercepedidosbreak.dto.CampoInvalido;
import com.senai.ecommercepedidosbreak.dto.ErroResponse;
import com.senai.ecommercepedidosbreak.excecao.ClienteDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.excecao.PedidoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Único lugar que traduz exceção em HTTP. Estende ResponseEntityExceptionHandler para que até os erros do
 * próprio Spring (JSON malformado, método não permitido, endereço inexistente) saiam no mesmo formato.
 * Regra: 4xx quando o cliente pode corrigir o que enviou; 5xx quando o problema é nosso.
 * Nenhuma mensagem de erro inesperado vaza classe, tabela ou SQL: o detalhe vai só para o log.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    // ---------- 404: o cliente pediu algo que não existe ----------
    @ExceptionHandler({ProdutoNaoEncontradoException.class, ClienteNaoEncontradoException.class,
            PedidoNaoEncontradoException.class, PagamentoNaoEncontradoException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResponse naoEncontrado(Exception e, HttpServletRequest req) {
        return erro(404, e.getMessage(), req.getRequestURI());
    }

    // ---------- 409: o pedido é válido, mas conflita com o estado atual do sistema ----------
    @ExceptionHandler({EstoqueInsuficienteException.class, ProdutoDuplicadoException.class,
            ClienteDuplicadoException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse conflito(Exception e, HttpServletRequest req) {
        return erro(409, e.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse conflitoDeVersao(HttpServletRequest req) {
        return erro(409, Mensagens.CONFLITO_DE_VERSAO, req.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse violacaoDeIntegridade(DataIntegrityViolationException e, HttpServletRequest req) {
        LOG.warn("Violação de integridade em {}", req.getRequestURI(), e);
        return erro(409, "A operação conflita com dados que já existem. Confira os valores enviados.",
                req.getRequestURI());
    }

    /** O repositório embrulha conflito de versão e integridade (409); qualquer outra falha de gravação é nossa (500). */
    @ExceptionHandler(RepositorioException.class)
    public ResponseEntity<ErroResponse> falhaDoRepositorio(RepositorioException e, HttpServletRequest req) {
        Throwable causa = e.getCause();
        if (causa instanceof OptimisticLockingFailureException || causa instanceof DataIntegrityViolationException) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(erro(409, e.getMessage(), req.getRequestURI()));
        }
        LOG.error("Falha no repositório em {}", req.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                erro(500, "Não foi possível concluir a operação. Tente novamente ou fale com o suporte.",
                        req.getRequestURI()));
    }

    // ---------- 400: dado malformado ou regra de validação do domínio (Aula 09) ----------
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse argumentoInvalido(IllegalArgumentException e, HttpServletRequest req) {
        return erro(400, e.getMessage(), req.getRequestURI());
    }

    // ---------- pagamento recusado: 422 (o cliente troca de cartão) ou 502 (a operadora caiu) ----------
    @ExceptionHandler(PagamentoRecusadoException.class)
    public ResponseEntity<ErroResponse> pagamentoRecusado(PagamentoRecusadoException e, HttpServletRequest req) {
        if (e.getCause() != null) { // a operadora não respondeu: o problema não está no que o cliente enviou
            LOG.error("Operadora indisponível em {}", req.getRequestURI(), e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(erro(502, e.getMessage(), req.getRequestURI()));
        }
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(erro(422, e.getMessage(), req.getRequestURI()));
    }

    // ---------- 5xx: problema nosso ----------
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErroResponse bancoIndisponivel(DataAccessException e, HttpServletRequest req) {
        LOG.error("Falha de acesso ao banco em {}", req.getRequestURI(), e);
        return erro(503, "O sistema está temporariamente indisponível. Tente novamente em instantes.",
                req.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErroResponse erroInesperado(Exception e, HttpServletRequest req) {
        LOG.error("Erro inesperado em {}", req.getRequestURI(), e);
        return erro(500, "Erro interno. Tente novamente ou fale com o suporte.", req.getRequestURI());
    }

    // ---------- erros do próprio Spring, no mesmo formato ----------
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        List<CampoInvalido> campos = e.getBindingResult().getFieldErrors().stream().map(CampoInvalido::new).toList();
        ErroResponse corpo = new ErroResponse(400, "Dados inválidos", "Há campos inválidos na requisição",
                caminho(request), LocalDateTime.now(), campos);
        return new ResponseEntity<>(corpo, headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        int codigo = status.value();
        String mensagem = switch (codigo) {
            case 400 -> "Requisição malformada. Confira o corpo e os parâmetros enviados.";
            case 404 -> "Endereço não encontrado.";
            case 405 -> "Método não permitido para este endereço.";
            case 415 -> "Tipo de conteúdo não suportado. Envie o corpo em application/json.";
            default -> "Não foi possível processar a requisição.";
        };
        if (codigo >= 500) {
            LOG.error("Erro do framework em {}", caminho(request), e);
        }
        return new ResponseEntity<>(new ErroResponse(codigo, titulo(codigo), mensagem, caminho(request)),
                headers, status);
    }

    private static ErroResponse erro(int status, String mensagem, String caminho) {
        return new ErroResponse(status, titulo(status), mensagem, caminho);
    }

    private static String caminho(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }

    private static String titulo(int status) {
        return switch (status) {
            case 400 -> "Requisição inválida";
            case 404 -> "Não encontrado";
            case 405 -> "Método não permitido";
            case 409 -> "Conflito";
            case 415 -> "Tipo de conteúdo não suportado";
            case 422 -> "Não processável";
            case 502 -> "Falha na operadora";
            case 503 -> "Serviço indisponível";
            default -> status >= 500 ? "Erro interno" : "Erro";
        };
    }
}
