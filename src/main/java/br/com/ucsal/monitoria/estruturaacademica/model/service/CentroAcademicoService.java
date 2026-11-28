package br.com.ucsal.monitoria.estruturaacademica.model.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.ucsal.monitoria.estruturaacademica.client.AuditoriaClient;
import br.com.ucsal.monitoria.estruturaacademica.dto.CentroAcademicoRequestDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.CentroAcademicoResponseDTO;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.CentroAcademico;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.Ies;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CentroAcademicoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CursoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.IesRepository;

@Service
public class CentroAcademicoService {

    private final CentroAcademicoRepository repository;
    private final IesRepository iesRepository;
    private final CursoRepository cursoRepository;
    private final AuditoriaClient auditoria;

    public CentroAcademicoService(CentroAcademicoRepository repository, IesRepository iesRepository,
                                  CursoRepository cursoRepository, AuditoriaClient auditoria) {
        this.repository = repository;
        this.iesRepository = iesRepository;
        this.cursoRepository = cursoRepository;
        this.auditoria = auditoria;
    }

    @Transactional
    public CentroAcademicoResponseDTO cadastrar(CentroAcademicoRequestDTO dto) {
        validar(dto);
        if (repository.existsByIdentificacaoCoordenadorIgnoreCase(dto.identificacaoCoordenador().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um centro acadêmico com essa identificação de coordenador.");
        }
        CentroAcademico centro = new CentroAcademico();
        preencher(centro, dto);
        CentroAcademico salvo = repository.save(centro);
        auditoria.registrar("CADASTRO_CENTRO_ACADEMICO",
                "Centro acadêmico " + salvo.getId() + " cadastrado (" + salvo.getNome() + ")");
        return toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<CentroAcademicoResponseDTO> listarTodos() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CentroAcademicoResponseDTO> listarPorIes(Long iesId) {
        return repository.findByIes_Id(iesId).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public CentroAcademicoResponseDTO buscarPorId(Long id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional
    public CentroAcademicoResponseDTO atualizar(Long id, CentroAcademicoRequestDTO dto) {
        CentroAcademico centro = buscarEntidade(id);
        validar(dto);
        if (repository.existsByIdentificacaoCoordenadorIgnoreCaseAndIdNot(dto.identificacaoCoordenador().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um centro acadêmico com essa identificação de coordenador.");
        }
        preencher(centro, dto);
        CentroAcademico salvo = repository.save(centro);
        auditoria.registrar("ATUALIZACAO_CENTRO_ACADEMICO", "Centro acadêmico " + id + " atualizado");
        return toDTO(salvo);
    }

    @Transactional
    public void deletar(Long id) {
        CentroAcademico centro = buscarEntidade(id);
        if (cursoRepository.existsByCentroAcademico_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir o centro acadêmico: existem cursos vinculados a ele.");
        }
        repository.delete(centro);
        auditoria.registrar("EXCLUSAO_CENTRO_ACADEMICO", "Centro acadêmico " + id + " excluído");
    }

    private CentroAcademico buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Centro acadêmico não encontrado com id: " + id));
    }

    private void validar(CentroAcademicoRequestDTO dto) {
        validarObrigatorio(dto.nome(), "nome");
        validarObrigatorio(dto.identificacaoCoordenador(), "identificacaoCoordenador");
        if (dto.iesId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo 'iesId' é obrigatório.");
        }
    }

    private void preencher(CentroAcademico centro, CentroAcademicoRequestDTO dto) {
        Ies ies = iesRepository.findById(dto.iesId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "IES não encontrada com id: " + dto.iesId()));
        if (!Boolean.TRUE.equals(ies.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A IES vinculada precisa estar ativa");
        }
        centro.setNome(dto.nome().trim());
        centro.setEmailCentral(dto.emailCentral());
        centro.setTelefoneCentral(dto.telefoneCentral());
        centro.setIdentificacaoCoordenador(dto.identificacaoCoordenador().trim());
        centro.setIes(ies);
        if (dto.status() != null) {
            centro.setStatus(dto.status());
        }
    }

    private void validarObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo '" + campo + "' é obrigatório.");
        }
    }

    private CentroAcademicoResponseDTO toDTO(CentroAcademico centro) {
        return new CentroAcademicoResponseDTO(centro.getId(), centro.getNome(), centro.getEmailCentral(),
                centro.getTelefoneCentral(), centro.getIdentificacaoCoordenador(), centro.getDataCadastramento(),
                centro.getStatus(), centro.getIes().getId());
    }
}
