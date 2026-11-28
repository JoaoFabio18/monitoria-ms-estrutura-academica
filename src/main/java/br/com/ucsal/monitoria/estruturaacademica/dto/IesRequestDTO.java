package br.com.ucsal.monitoria.estruturaacademica.dto;

public record IesRequestDTO(
        String sigla,
        String nome,
        String emailCentral,
        String telefoneCentral,
        String identificacaoReitor,
        String proReitoriasNomeacoes,
        Boolean status
) {
}
