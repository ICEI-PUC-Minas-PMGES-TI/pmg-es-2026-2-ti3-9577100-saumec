// package br.com.saumec.grupo;

// import jakarta.persistence.Entity;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;

// @Entity
// public class Grupo {

//     @Id
//     @GeneratedValue (strategy = GenerationType.IDENTITY)
//     private Long id;

//     private String nome;

//     public Long getId(){
//         return id;
//     }

//     public void setId(Long id) {
//         this.id = id;
//     }

//     public String getNome() {
//         return nome;
//     }

//     public void setNome( String nome ) {
//         this.nome = nome;
//     }
// }


package br.com.saumec.grupo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    private Boolean ativo = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "grupo_paginas_permitidas",
        joinColumns = @JoinColumn(name = "grupo_id")
    )
    @Column(name = "pagina")
    private Set<String> paginasPermitidas = new LinkedHashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Set<String> getPaginasPermitidas() {
        return paginasPermitidas;
    }

    public void setPaginasPermitidas(Set<String> paginasPermitidas) {
        this.paginasPermitidas = paginasPermitidas != null
            ? new LinkedHashSet<>(paginasPermitidas)
            : new LinkedHashSet<>();
    }
}