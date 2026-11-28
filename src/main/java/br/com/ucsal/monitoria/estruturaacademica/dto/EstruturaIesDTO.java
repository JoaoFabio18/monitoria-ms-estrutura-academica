package br.com.ucsal.monitoria.estruturaacademica.dto;

import java.util.List;

public record EstruturaIesDTO(
        IesResponseDTO ies,
        List<EstruturaCentroDTO> centrosAcademicos
) {

    public record EstruturaCentroDTO(
            CentroAcademicoResponseDTO centroAcademico,
            List<CursoResponseDTO> cursos
    ) {
    }
}
