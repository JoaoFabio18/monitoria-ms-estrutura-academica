package br.com.ucsal.monitoria.estruturaacademica.dto;

public record DisciplinaRequestDTO(
        String sigla,
        String descricao,
        Integer cargaHoraria,
        Long cursoId,
        Boolean status
) {
}
