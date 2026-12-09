package toolschallenge.app.pagamento.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tab_pagamento")
@Getter
@Setter
public class PagamentoEntity {
    // id da transação informado pelo cliente (único: é a chave primária)
    @Id
    @Column(length = 36)
    private String id;

    // somente o cartão mascarado (4444********1234): o número completo nunca é recebido nem gravado
    @Column(length = 19, nullable = false)
    private String cartao;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal valor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(length = 100, nullable = false)
    private String estabelecimento;

    @Column(length = 10, nullable = false)
    private String nsu;

    // só existe quando o pagamento foi AUTORIZADO
    @Column(name = "codigo_autorizacao", length = 9)
    private String codigoAutorizacao;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private PagamentoStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private FormaPagamentoTipo tipo;

    @Column(nullable = false)
    private Integer parcelas;

    // controle interno: quando a API recebeu e quando estornou
    @Column(nullable = false)
    private LocalDateTime registro = LocalDateTime.now();

    private LocalDateTime estorno;

    // trava otimista: dois estornos simultâneos do mesmo pagamento não passam juntos
    @Version
    @Setter(AccessLevel.NONE)
    private Long versao;

    public void estornar() {
        this.status = PagamentoStatus.CANCELADO;
        this.estorno = LocalDateTime.now();
    }
}
