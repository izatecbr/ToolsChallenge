package toolschallenge.app.pagamento.bean;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import toolschallenge.infra.util.GeradorCodigo;
import toolschallenge.app.pagamento.api.PagamentoRequest;
import toolschallenge.app.pagamento.api.PagamentoResponse;
import toolschallenge.app.pagamento.domain.FormaPagamentoTipo;
import toolschallenge.app.pagamento.domain.PagamentoEntity;
import toolschallenge.app.pagamento.domain.PagamentoStatus;
import toolschallenge.infra.business.BusinessException;
import toolschallenge.infra.business.BusinessMessage;
import toolschallenge.infra.business.RegistroDuplicadoException;
import toolschallenge.infra.business.RegistroNaoLocalizadoException;
import toolschallenge.infra.util.Formatos;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagamentoService {
    private static final String ENTIDADE = "Pagamento";

    private final PagamentoRepository repository;
    private final Autorizador autorizador;
    private final GeradorCodigo gerador;

    /**
     * Registra o pagamento. Dado inválido = 400 sem gravar; dado válido é sempre gravado,
     * com status AUTORIZADO ou NEGADO conforme o {@link Autorizador}.
     */
    @Transactional
    public PagamentoResponse pagar(PagamentoRequest requisicao) {
        PagamentoRequest.TransacaoRequest transacao = requisicao.getTransacao();
        if (repository.existsById(transacao.getId()))
            throw new RegistroDuplicadoException("transacao.id", transacao.getId());

        PagamentoEntity pagamento = converter(transacao);
        pagamento.setNsu(gerador.nsu());
        if (autorizador.autoriza(pagamento)) {
            pagamento.setStatus(PagamentoStatus.AUTORIZADO);
            pagamento.setCodigoAutorizacao(gerador.codigoAutorizacao());
        } else {
            pagamento.setStatus(PagamentoStatus.NEGADO);
        }

        try {
            return PagamentoResponse.of(repository.saveAndFlush(pagamento));
        } catch (DataIntegrityViolationException e) {
            throw new RegistroDuplicadoException("transacao.id", transacao.getId());
        }
    }

    /** Estorno: somente pagamento AUTORIZADO, que passa a CANCELADO. */
    @Transactional
    public PagamentoResponse estornar(String id) {
        PagamentoEntity pagamento = buscar(id);
        if (pagamento.getStatus() != PagamentoStatus.AUTORIZADO)
            throw new BusinessException(BusinessMessage.E130, id, pagamento.getStatus());

        pagamento.estornar();
        return PagamentoResponse.of(repository.saveAndFlush(pagamento));
    }

    @Transactional(readOnly = true)
    public PagamentoResponse consultar(String id) {
        return PagamentoResponse.of(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponse> listar() {
        return repository.findAllByOrderByRegistroAsc().stream()
                .map(PagamentoResponse::of)
                .toList();
    }

    private PagamentoEntity buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoLocalizadoException(ENTIDADE, id));
    }

    private PagamentoEntity converter(PagamentoRequest.TransacaoRequest transacao) {
        PagamentoRequest.DescricaoRequest descricao = transacao.getDescricao();
        PagamentoRequest.FormaPagamentoRequest forma = transacao.getFormaPagamento();

        BigDecimal valor = Formatos.lerValor(descricao.getValor());
        if (valor.signum() <= 0)
            throw new BusinessException(BusinessMessage.E121);

        FormaPagamentoTipo tipo = FormaPagamentoTipo.daDescricao(forma.getTipo());
        int parcelas = Integer.parseInt(forma.getParcelas());
        if (!tipo.aceitaParcelas(parcelas))
            throw new BusinessException(BusinessMessage.E120, tipo.getDescricao(), parcelas);

        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setId(transacao.getId());
        pagamento.setCartao(transacao.getCartao());
        pagamento.setValor(valor);
        pagamento.setDataHora(Formatos.lerDataHora(descricao.getDataHora())
                .orElseThrow(() -> new BusinessException(BusinessMessage.E122, descricao.getDataHora())));
        pagamento.setEstabelecimento(descricao.getEstabelecimento());
        pagamento.setTipo(tipo);
        pagamento.setParcelas(parcelas);
        return pagamento;
    }
}
