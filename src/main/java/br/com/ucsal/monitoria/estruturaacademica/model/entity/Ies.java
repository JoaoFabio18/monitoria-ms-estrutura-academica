package br.com.ucsal.monitoria.estruturaacademica.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_ies")
public class Ies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sigla;

    @Column(nullable = false)
    private String nome;

    private String emailCentral;

    private String telefoneCentral;

    @Column(nullable = false, unique = true)
    private String identificacaoReitor;

    private String proReitoriasNomeacoes;

    private LocalDateTime dataCadastramento;

    private Boolean status;

    public Ies() {
    }

    @PrePersist
    public void prePersist() {
        if (dataCadastramento == null) {
            dataCadastramento = LocalDateTime.now();
        }
        if (status == null) {
            status = true;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSigla() { return sigla; }
    public void setSigla(String sigla) { this.sigla = sigla; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmailCentral() { return emailCentral; }
    public void setEmailCentral(String emailCentral) { this.emailCentral = emailCentral; }

    public String getTelefoneCentral() { return telefoneCentral; }
    public void setTelefoneCentral(String telefoneCentral) { this.telefoneCentral = telefoneCentral; }

    public String getIdentificacaoReitor() { return identificacaoReitor; }
    public void setIdentificacaoReitor(String identificacaoReitor) { this.identificacaoReitor = identificacaoReitor; }

    public String getProReitoriasNomeacoes() { return proReitoriasNomeacoes; }
    public void setProReitoriasNomeacoes(String proReitoriasNomeacoes) { this.proReitoriasNomeacoes = proReitoriasNomeacoes; }

    public LocalDateTime getDataCadastramento() { return dataCadastramento; }
    public void setDataCadastramento(LocalDateTime dataCadastramento) { this.dataCadastramento = dataCadastramento; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }
}
