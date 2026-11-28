package br.com.ucsal.monitoria.estruturaacademica;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class EstruturaAcademicaApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crudCompletoDaEstrutura() throws Exception {
        long iesId = criar("/api/ies", """
                {"sigla":"UCSAL","nome":"Universidade Católica do Salvador",
                 "emailCentral":"contato@ucsal.br","identificacaoReitor":"REITOR-1"}
                """);
        long centroId = criar("/api/centros-academicos", """
                {"nome":"CCET","identificacaoCoordenador":"COORD-CCET","iesId":%d}
                """.formatted(iesId));
        long cursoId = criar("/api/cursos", """
                {"sigla":"BES","descricao":"Engenharia de Software","turnos":"Noturno",
                 "identificacaoCoordenador":"COORD-BES","centroAcademicoId":%d}
                """.formatted(centroId));
        long disciplinaId = criar("/api/disciplinas", """
                {"sigla":"POO","descricao":"Programação Orientada a Objetos","cargaHoraria":60,"cursoId":%d}
                """.formatted(cursoId));

        mockMvc.perform(get("/api/disciplinas/{id}", disciplinaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.cursoId").value((int) cursoId));

        mockMvc.perform(get("/api/ies/estrutura"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.ies.sigla == 'UCSAL')].centrosAcademicos[0].cursos[0].sigla")
                        .value(hasItem("BES")));

        mockMvc.perform(put("/api/disciplinas/{id}", disciplinaId).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sigla":"POO","descricao":"POO Avançada","cargaHoraria":80,"cursoId":%d}
                                """.formatted(cursoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("POO Avançada"))
                .andExpect(jsonPath("$.cargaHoraria").value(80));

        mockMvc.perform(delete("/api/cursos/{id}", cursoId))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/disciplinas/{id}", disciplinaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/cursos/{id}", cursoId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/cursos/{id}", cursoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void naoVinculaACursoInativo() throws Exception {
        long iesId = criar("/api/ies", "{\"sigla\":\"X\",\"nome\":\"IES X\",\"identificacaoReitor\":\"REITOR-X\"}");
        long centroId = criar("/api/centros-academicos",
                "{\"nome\":\"CX\",\"identificacaoCoordenador\":\"COORD-X\",\"iesId\":%d}".formatted(iesId));
        long cursoId = criar("/api/cursos", """
                {"sigla":"CX1","descricao":"Curso X","turnos":"Matutino",
                 "identificacaoCoordenador":"COORD-CX1","centroAcademicoId":%d,"status":false}
                """.formatted(centroId));

        mockMvc.perform(get("/api/cursos/{id}", cursoId))
                .andExpect(jsonPath("$.status").value(false));

        mockMvc.perform(post("/api/disciplinas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sigla\":\"ED\",\"descricao\":\"Estrutura de Dados\",\"cursoId\":%d}".formatted(cursoId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void retornaErrosComMensagem() throws Exception {
        mockMvc.perform(get("/api/ies/{id}", 9999))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/ies").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sigla\":\"Y\",\"identificacaoReitor\":\"R\"}"))
                .andExpect(status().isBadRequest());

        criar("/api/ies", "{\"sigla\":\"A\",\"nome\":\"IES A\",\"identificacaoReitor\":\"REITOR-DUP\"}");
        mockMvc.perform(post("/api/ies").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sigla\":\"B\",\"nome\":\"IES B\",\"identificacaoReitor\":\"REITOR-DUP\"}"))
                .andExpect(status().isConflict());
    }

    private long criar(String url, String json) throws Exception {
        String resposta = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }
}
