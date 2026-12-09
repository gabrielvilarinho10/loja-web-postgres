package br.edu.ifto.web.model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String nome;
    private final String email;
    private final String senha;
    private final boolean ativo;

    public Usuario(Integer id, String nome, String email, String senha) {
        this(id, nome, email, senha, true);
    }

    public Usuario(Integer id, String nome, String email, String senha, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = ativo;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
