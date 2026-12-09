package br.com.logistica.logisticaapi.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "armazem")
public class Armazem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    private String nome;

    private String localicazao;
    private boolean ativo;

    public Armazem() {
    }

    public Armazem(long id, String nome, String localicazao, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.localicazao = localicazao;
        this.ativo = ativo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalicazao() {
        return localicazao;
    }

    public void setLocalicazao(String localicazao) {
        this.localicazao = localicazao;
    }
}
