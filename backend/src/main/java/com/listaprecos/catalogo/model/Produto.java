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
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisponibilidadeProduto disponibilidade = DisponibilidadeProduto.DISPONIVEL;

    @Enumerated(EnumType.STRING)
    @Column(name = "restricao_regulamentar", nullable = false, length = 20)
    private RestricaoRegulamentar restricaoRegulamentar = RestricaoRegulamentar.NENHUMA;

    @Column(nullable = false)
    private Boolean ativo = Boolean.TRUE;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fatorConversao ASC, id ASC")
    private List<Apresentacao> apresentacoes = new ArrayList<>();

    protected Produto() {
    }

    public Produto(
            Categoria categoria,
            String nome,
            String descricao,
            DisponibilidadeProduto disponibilidade,
            RestricaoRegulamentar restricaoRegulamentar) {
        this.categoria = Objects.requireNonNull(categoria, "categoria é obrigatória");
        this.nome = exigirNome(nome);
        this.descricao = descricao;
        this.disponibilidade = Objects.requireNonNull(disponibilidade, "disponibilidade é obrigatória");
        this.restricaoRegulamentar = Objects.requireNonNull(
                restricaoRegulamentar,
                "restricaoRegulamentar é obrigatória");
        this.ativo = Boolean.TRUE;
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

    public void marcarComoDisponivel() {
        this.disponibilidade = DisponibilidadeProduto.DISPONIVEL;
    }

    public void marcarComoIndisponivel() {
        this.disponibilidade = DisponibilidadeProduto.INDISPONIVEL;
    }

    public boolean isDisponivel() {
        return this.disponibilidade.isDisponivel();
    }

    public boolean isVisivelNoCatalogoPublico() {
        return Boolean.TRUE.equals(this.ativo)
                && this.restricaoRegulamentar.isPermitidoNoCatalogoPublico();
    }

    public Apresentacao adicionarApresentacao(
            String codigo,
            TipoApresentacao tipo,
            String rotulo,
            int fatorConversao) {
        Apresentacao apresentacao = new Apresentacao(this, codigo, tipo, rotulo, fatorConversao);
        this.apresentacoes.add(apresentacao);
        return apresentacao;
    }

    private static String exigirNome(String valor) {
        Objects.requireNonNull(valor, "nome é obrigatório");
        String limpo = valor.trim();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("nome não pode ser vazio");
        }
        return limpo;
    }

    public Long getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public DisponibilidadeProduto getDisponibilidade() {
        return disponibilidade;
    }

    public RestricaoRegulamentar getRestricaoRegulamentar() {
        return restricaoRegulamentar;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public List<Apresentacao> getApresentacoes() {
        return Collections.unmodifiableList(apresentacoes);
    }
}
