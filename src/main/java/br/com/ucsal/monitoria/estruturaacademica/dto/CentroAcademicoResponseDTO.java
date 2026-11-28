package br.com.ucsal.monitoria.estruturaacademica.dto;

import java.time.LocalDateTime;

public record CentroAcademicoResponseDTO(
        Long id,
        String nome,
        String emailCentral,
        String telefoneCentral,
        String identificacaoCoordenador,
        LocalDateTime dataCadastramento,
        Boolean status,
        Long iesId
) {
}
