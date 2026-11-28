package br.com.ucsal.monitoria.estruturaacademica.dto;

import java.time.LocalDateTime;

public record IesResponseDTO(
        Long id,
        String sigla,
        String nome,
        String emailCentral,
        String telefoneCentral,
        String identificacaoReitor,
        String proReitoriasNomeacoes,
        LocalDateTime dataCadastramento,
        Boolean status
) {
}
