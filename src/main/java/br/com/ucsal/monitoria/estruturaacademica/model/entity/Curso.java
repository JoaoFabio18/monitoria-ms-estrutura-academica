package br.com.ucsal.monitoria.estruturaacademica.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_curso")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sigla;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String turnos;

    @Column(nullable = false)
    private String identificacaoCoordenador;

    private LocalDateTime dataCadastramento;

    private Boolean status;

    @ManyToOne
    @JoinColumn(name = "centro_academico_id", nullable = false)
    private CentroAcademico centroAcademico;

    public Curso() {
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

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getTurnos() { return turnos; }
    public void setTurnos(String turnos) { this.turnos = turnos; }

    public String getIdentificacaoCoordenador() { return identificacaoCoordenador; }
    public void setIdentificacaoCoordenador(String identificacaoCoordenador) { this.identificacaoCoordenador = identificacaoCoordenador; }

    public LocalDateTime getDataCadastramento() { return dataCadastramento; }
    public void setDataCadastramento(LocalDateTime dataCadastramento) { this.dataCadastramento = dataCadastramento; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public CentroAcademico getCentroAcademico() { return centroAcademico; }
    public void setCentroAcademico(CentroAcademico centroAcademico) { this.centroAcademico = centroAcademico; }
}
