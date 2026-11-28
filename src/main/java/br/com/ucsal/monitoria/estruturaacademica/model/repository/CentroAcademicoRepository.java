package br.com.ucsal.monitoria.estruturaacademica.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.ucsal.monitoria.estruturaacademica.model.entity.CentroAcademico;

public interface CentroAcademicoRepository extends JpaRepository<CentroAcademico, Long> {

    List<CentroAcademico> findByIes_Id(Long iesId);

    boolean existsByIes_Id(Long iesId);

    boolean existsByIdentificacaoCoordenadorIgnoreCase(String identificacaoCoordenador);

    boolean existsByIdentificacaoCoordenadorIgnoreCaseAndIdNot(String identificacaoCoordenador, Long id);
}
