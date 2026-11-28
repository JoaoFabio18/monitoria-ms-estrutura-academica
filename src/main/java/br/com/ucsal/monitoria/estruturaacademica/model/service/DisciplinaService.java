package br.com.ucsal.monitoria.estruturaacademica.model.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.ucsal.monitoria.estruturaacademica.client.AuditoriaClient;
import br.com.ucsal.monitoria.estruturaacademica.dto.DisciplinaRequestDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.DisciplinaResponseDTO;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.Curso;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.Disciplina;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CursoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.DisciplinaRepository;

@Service
public class DisciplinaService {

    private final DisciplinaRepository repository;
    private final CursoRepository cursoRepository;
    private final AuditoriaClient auditoria;

    public DisciplinaService(DisciplinaRepository repository, CursoRepository cursoRepository,
                             AuditoriaClient auditoria) {
        this.repository = repository;
        this.cursoRepository = cursoRepository;
        this.auditoria = auditoria;
    }

    @Transactional
    public DisciplinaResponseDTO cadastrar(DisciplinaRequestDTO dto) {
        validar(dto);
        Disciplina disciplina = new Disciplina();
        preencher(disciplina, dto);
        Disciplina salva = repository.save(disciplina);
        auditoria.registrar("CADASTRO_DISCIPLINA",
                "Disciplina " + salva.getId() + " cadastrada (" + salva.getSigla() + ")");
        return toDTO(salva);
    }

    @Transactional(readOnly = true)
    public List<DisciplinaResponseDTO> listarTodas() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public DisciplinaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional
    public DisciplinaResponseDTO atualizar(Long id, DisciplinaRequestDTO dto) {
        Disciplina disciplina = buscarEntidade(id);
        validar(dto);
        preencher(disciplina, dto);
        Disciplina salva = repository.save(disciplina);
        auditoria.registrar("ATUALIZACAO_DISCIPLINA", "Disciplina " + id + " atualizada");
        return toDTO(salva);
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(buscarEntidade(id));
        auditoria.registrar("EXCLUSAO_DISCIPLINA", "Disciplina " + id + " excluída");
    }

    private Disciplina buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Disciplina não encontrada com id: " + id));
    }

    private void validar(DisciplinaRequestDTO dto) {
        validarObrigatorio(dto.sigla(), "sigla");
        validarObrigatorio(dto.descricao(), "descricao");
        if (dto.cursoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo 'cursoId' é obrigatório.");
        }
    }

    private void preencher(Disciplina disciplina, DisciplinaRequestDTO dto) {
        Curso curso = cursoRepository.findById(dto.cursoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Curso não encontrado com id: " + dto.cursoId()));
        if (!Boolean.TRUE.equals(curso.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O curso vinculado precisa estar ativo");
        }
        disciplina.setSigla(dto.sigla().trim());
        disciplina.setDescricao(dto.descricao().trim());
        disciplina.setCargaHoraria(dto.cargaHoraria());
        disciplina.setCurso(curso);
        if (dto.status() != null) {
            disciplina.setStatus(dto.status());
        }
    }

    private void validarObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo '" + campo + "' é obrigatório.");
        }
    }

    private DisciplinaResponseDTO toDTO(Disciplina disciplina) {
        return new DisciplinaResponseDTO(disciplina.getId(), disciplina.getSigla(), disciplina.getDescricao(),
                disciplina.getCargaHoraria(), disciplina.getDataCadastramento(), disciplina.getStatus(),
                disciplina.getCurso().getId());
    }
}
