package br.com.ucsal.monitoria.estruturaacademica.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.ucsal.monitoria.estruturaacademica.model.entity.Ies;

public interface IesRepository extends JpaRepository<Ies, Long> {

    boolean existsByIdentificacaoReitorIgnoreCase(String identificacaoReitor);

    boolean existsByIdentificacaoReitorIgnoreCaseAndIdNot(String identificacaoReitor, Long id);
}
