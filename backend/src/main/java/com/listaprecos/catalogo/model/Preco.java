package com.listaprecos.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(
        name = "preco",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_preco_apresentacao_modalidade",
                columnNames = {"apresentacao_id", "modalidade_pagamento"}))
public class Preco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apresentacao_id", nullable = false)
    private Apresentacao apresentacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidade_pagamento", nullable = false, length = 20)
    private ModalidadePagamento modalidadePagamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected Preco() {
    }

    public Preco(Apresentacao apresentacao, ModalidadePagamento modalidadePagamento, BigDecimal valor) {
        this.apresentacao = Objects.requireNonNull(apresentacao, "apresentacao é obrigatória");
        this.modalidadePagamento = Objects.requireNonNull(
                modalidadePagamento,
                "modalidadePagamento é obrigatória");
        this.valor = validarValorMonetario(valor);
    }

    @PrePersist
    void aoCriar() {
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void atualizarValor(BigDecimal novoValor) {
        this.valor = validarValorMonetario(novoValor);
    }

    private static BigDecimal validarValorMonetario(BigDecimal valor) {
        Objects.requireNonNull(valor, "valor monetário é obrigatório");
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("valor monetário não pode ser negativo");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Apresentacao getApresentacao() {
        return apresentacao;
    }

    public ModalidadePagamento getModalidadePagamento() {
        return modalidadePagamento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
