package br.com.ucsal.monitoria.estruturaacademica.model.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.ucsal.monitoria.estruturaacademica.client.AuditoriaClient;
import br.com.ucsal.monitoria.estruturaacademica.dto.CursoRequestDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.CursoResponseDTO;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.CentroAcademico;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.Curso;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CentroAcademicoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CursoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.DisciplinaRepository;

@Service
public class CursoService {

    private final CursoRepository repository;
    private final CentroAcademicoRepository centroRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AuditoriaClient auditoria;

    public CursoService(CursoRepository repository, CentroAcademicoRepository centroRepository,
                        DisciplinaRepository disciplinaRepository, AuditoriaClient auditoria) {
        this.repository = repository;
        this.centroRepository = centroRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.auditoria = auditoria;
    }

    @Transactional
    public CursoResponseDTO cadastrar(CursoRequestDTO dto) {
        validar(dto);
        Curso curso = new Curso();
        preencher(curso, dto);
        Curso salvo = repository.save(curso);
        auditoria.registrar("CADASTRO_CURSO", "Curso " + salvo.getId() + " cadastrado (" + salvo.getSigla() + ")");
        return toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarTodos() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarPorCentroAcademico(Long centroAcademicoId) {
        return repository.findByCentroAcademico_Id(centroAcademicoId).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponseDTO buscarPorId(Long id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional
    public CursoResponseDTO atualizar(Long id, CursoRequestDTO dto) {
        Curso curso = buscarEntidade(id);
        validar(dto);
        preencher(curso, dto);
        Curso salvo = repository.save(curso);
        auditoria.registrar("ATUALIZACAO_CURSO", "Curso " + id + " atualizado");
        return toDTO(salvo);
    }

    @Transactional
    public void deletar(Long id) {
        Curso curso = buscarEntidade(id);
        if (disciplinaRepository.existsByCurso_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir o curso: existem disciplinas vinculadas a ele.");
        }
        repository.delete(curso);
        auditoria.registrar("EXCLUSAO_CURSO", "Curso " + id + " excluído");
    }

    private Curso buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Curso não encontrado com id: " + id));
    }

    private void validar(CursoRequestDTO dto) {
        validarObrigatorio(dto.sigla(), "sigla");
        validarObrigatorio(dto.descricao(), "descricao");
        validarObrigatorio(dto.turnos(), "turnos");
        validarObrigatorio(dto.identificacaoCoordenador(), "identificacaoCoordenador");
        if (dto.centroAcademicoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo 'centroAcademicoId' é obrigatório.");
        }
    }

    private void preencher(Curso curso, CursoRequestDTO dto) {
        CentroAcademico centro = centroRepository.findById(dto.centroAcademicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Centro acadêmico não encontrado com id: " + dto.centroAcademicoId()));
        if (!Boolean.TRUE.equals(centro.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O centro acadêmico vinculado precisa estar ativo");
        }
        curso.setSigla(dto.sigla().trim());
        curso.setDescricao(dto.descricao().trim());
        curso.setTurnos(dto.turnos().trim());
        curso.setIdentificacaoCoordenador(dto.identificacaoCoordenador().trim());
        curso.setCentroAcademico(centro);
        if (dto.status() != null) {
            curso.setStatus(dto.status());
        }
    }

    private void validarObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo '" + campo + "' é obrigatório.");
        }
    }

    private CursoResponseDTO toDTO(Curso curso) {
        return new CursoResponseDTO(curso.getId(), curso.getSigla(), curso.getDescricao(), curso.getTurnos(),
                curso.getIdentificacaoCoordenador(), curso.getDataCadastramento(), curso.getStatus(),
                curso.getCentroAcademico().getId());
    }
}
