package br.com.ucsal.monitoria.estruturaacademica.dto;

public record CursoRequestDTO(
        String sigla,
        String descricao,
        String turnos,
        String identificacaoCoordenador,
        Long centroAcademicoId,
        Boolean status
) {
}
