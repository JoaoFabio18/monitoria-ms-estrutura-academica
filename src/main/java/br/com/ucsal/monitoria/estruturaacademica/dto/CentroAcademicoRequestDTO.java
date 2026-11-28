package br.com.ucsal.monitoria.estruturaacademica.dto;

public record CentroAcademicoRequestDTO(
        String nome,
        String emailCentral,
        String telefoneCentral,
        String identificacaoCoordenador,
        Long iesId,
        Boolean status
) {
}
