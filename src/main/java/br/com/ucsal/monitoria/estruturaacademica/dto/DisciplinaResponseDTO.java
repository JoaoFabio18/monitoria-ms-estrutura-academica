package br.com.ucsal.monitoria.estruturaacademica.dto;

import java.time.LocalDateTime;

public record DisciplinaResponseDTO(
        Long id,
        String sigla,
        String descricao,
        Integer cargaHoraria,
        LocalDateTime dataCadastramento,
        Boolean status,
        Long cursoId
) {
}
