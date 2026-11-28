package br.com.ucsal.monitoria.estruturaacademica.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.ucsal.monitoria.estruturaacademica.model.entity.Disciplina;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    boolean existsByCurso_Id(Long cursoId);
}
