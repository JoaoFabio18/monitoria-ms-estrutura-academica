package br.com.ucsal.monitoria.estruturaacademica.dto;

import java.time.LocalDateTime;

public record CursoResponseDTO(
        Long id,
        String sigla,
        String descricao,
        String turnos,
        String identificacaoCoordenador,
        LocalDateTime dataCadastramento,
        Boolean status,
        Long centroAcademicoId
) {
}
