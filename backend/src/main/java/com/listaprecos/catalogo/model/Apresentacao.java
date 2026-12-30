package com.listaprecos.catalogo.model;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "apresentacao")
public class Apresentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false, unique = true, length = 80)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoApresentacao tipo;

    @Column(nullable = false, length = 80)
    private String rotulo;

    @Column(name = "fator_conversao", nullable = false)
    private Integer fatorConversao;

    @Column(nullable = false)
    private Boolean ativa = Boolean.TRUE;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "apresentacao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("modalidadePagamento ASC")
    private List<Preco> precos = new ArrayList<>();

    protected Apresentacao() {
    }

    public Apresentacao(
            Produto produto,
            String codigo,
            TipoApresentacao tipo,
            String rotulo,
            int fatorConversao) {
        this.produto = Objects.requireNonNull(produto, "produto é obrigatório");
        this.codigo = exigirTexto(codigo, "codigo");
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
        this.rotulo = exigirTexto(rotulo, "rotulo");
        if (fatorConversao <= 0) {
            throw new IllegalArgumentException("fatorConversao deve ser maior que zero");
        }
        this.fatorConversao = fatorConversao;
        this.ativa = Boolean.TRUE;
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

    public Preco definirPreco(ModalidadePagamento modalidade, BigDecimal valor) {
        Objects.requireNonNull(modalidade, "modalidade é obrigatória");
        Optional<Preco> existente = this.precos.stream()
                .filter(p -> p.getModalidadePagamento() == modalidade)
                .findFirst();

        if (existente.isPresent()) {
            existente.get().atualizarValor(valor);
            return existente.get();
        }

        Preco novo = new Preco(this, modalidade, valor);
        this.precos.add(novo);
        return novo;
    }

    public Optional<BigDecimal> obterValorPara(ModalidadePagamento modalidade) {
        return this.precos.stream()
                .filter(p -> p.getModalidadePagamento() == modalidade)
                .map(Preco::getValor)
                .findFirst();
    }

    private static String exigirTexto(String valor, String campo) {
        Objects.requireNonNull(valor, campo + " é obrigatório");
        String limpo = valor.trim();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return limpo;
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoApresentacao getTipo() {
        return tipo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public Integer getFatorConversao() {
        return fatorConversao;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public List<Preco> getPrecos() {
        return Collections.unmodifiableList(precos);
    }
}
