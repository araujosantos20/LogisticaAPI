package br.com.logistica.logisticaapi.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estoque_id")
    private Estoque estoque;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimentacao tipo;

    private int quantidade;
    private int quantidadeAnterior;
    private int quantidadePosterior;
    private String motivo;
    private LocalDateTime criandoEm = LocalDateTime.now();

    public MovimentacaoEstoque() {
    }

    public MovimentacaoEstoque(long id, Estoque estoque, TipoMovimentacao tipo, int quantidade, int quantidadeAnterior, int quantidadePosterior, String motivo, LocalDateTime criandoEm) {
        this.id = id;
        this.estoque = estoque;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.quantidadeAnterior = quantidadeAnterior;
        this.quantidadePosterior = quantidadePosterior;
        this.motivo = motivo;
        this.criandoEm = criandoEm;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Estoque getEstoque() {
        return estoque;
    }

    public void setEstoque(Estoque estoque) {
        this.estoque = estoque;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getQuantidadeAnterior() {
        return quantidadeAnterior;
    }

    public void setQuantidadeAnterior(int quantidadeAnterior) {
        this.quantidadeAnterior = quantidadeAnterior;
    }

    public int getQuantidadePosterior() {
        return quantidadePosterior;
    }

    public void setQuantidadePosterior(int quantidadePosterior) {
        this.quantidadePosterior = quantidadePosterior;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getCriandoEm() {
        return criandoEm;
    }

    public void setCriandoEm(LocalDateTime criandoEm) {
        this.criandoEm = criandoEm;
    }
}
