package br.com.ucsal.monitoria.estruturaacademica.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.ucsal.monitoria.estruturaacademica.model.entity.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findByCentroAcademico_Id(Long centroAcademicoId);

    boolean existsByCentroAcademico_Id(Long centroAcademicoId);
}
