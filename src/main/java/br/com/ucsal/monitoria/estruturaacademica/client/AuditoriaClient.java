package br.com.ucsal.monitoria.estruturaacademica.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuditoriaClient {

    private static final String SERVICO_ORIGEM = "ms-estrutura-academica";

    private final RestClient restClient;

    public AuditoriaClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public void registrar(String acao, String detalhes) {
        try {
            restClient.post()
                    .uri("http://ms-auditoria/api/auditoria")
                    .body(Map.of("acao", acao, "detalhes", detalhes, "servicoOrigem", SERVICO_ORIGEM))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            return;
        }
    }
}
