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

    private String localizacao;
    private boolean ativo = true;

    public Armazem() {
    }

    public Armazem(long id, String nome, String localizacao, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.localizacao = localizacao;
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

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localicazao) {
        this.localizacao = localicazao;
    }
}
