package br.com.logistica.logisticaapi.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "entrega")
public class Entrega {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    private String transportadora;
    private String codigoRastreio;
    private LocalDate previsaoEntrega;
    private LocalDateTime dataEntrega;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Entrega() {
    }

    public Entrega(long id, Pedido pedido, String transportadora, String codigoRastreio, LocalDate previsaoEntrega, LocalDateTime dataEntrega, LocalDateTime criadoEm) {
        this.id = id;
        this.pedido = pedido;
        this.transportadora = transportadora;
        this.codigoRastreio = codigoRastreio;
        this.previsaoEntrega = previsaoEntrega;
        this.dataEntrega = dataEntrega;
        this.criadoEm = criadoEm;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public String getTransportadora() {
        return transportadora;
    }

    public void setTransportadora(String transportadora) {
        this.transportadora = transportadora;
    }

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    public void setCodigoRastreio(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
    }

    public LocalDate getPrevisaoEntrega() {
        return previsaoEntrega;
    }

    public void setPrevisaoEntrega(LocalDate previsaoEntrega) {
        this.previsaoEntrega = previsaoEntrega;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }
}
