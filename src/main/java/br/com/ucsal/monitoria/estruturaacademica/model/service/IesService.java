package br.com.ucsal.monitoria.estruturaacademica.model.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.ucsal.monitoria.estruturaacademica.client.AuditoriaClient;
import br.com.ucsal.monitoria.estruturaacademica.dto.EstruturaIesDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.EstruturaIesDTO.EstruturaCentroDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.IesRequestDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.IesResponseDTO;
import br.com.ucsal.monitoria.estruturaacademica.model.entity.Ies;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.CentroAcademicoRepository;
import br.com.ucsal.monitoria.estruturaacademica.model.repository.IesRepository;

@Service
public class IesService {

    private final IesRepository repository;
    private final CentroAcademicoRepository centroRepository;
    private final CentroAcademicoService centroService;
    private final CursoService cursoService;
    private final AuditoriaClient auditoria;

    public IesService(IesRepository repository, CentroAcademicoRepository centroRepository,
                      CentroAcademicoService centroService, CursoService cursoService, AuditoriaClient auditoria) {
        this.repository = repository;
        this.centroRepository = centroRepository;
        this.centroService = centroService;
        this.cursoService = cursoService;
        this.auditoria = auditoria;
    }

    @Transactional
    public IesResponseDTO cadastrar(IesRequestDTO dto) {
        validar(dto);
        if (repository.existsByIdentificacaoReitorIgnoreCase(dto.identificacaoReitor().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma IES com essa identificação de reitor.");
        }
        Ies ies = new Ies();
        preencher(ies, dto);
        Ies salva = repository.save(ies);
        auditoria.registrar("CADASTRO_IES", "IES " + salva.getId() + " cadastrada (" + salva.getSigla() + ")");
        return toDTO(salva);
    }

    @Transactional(readOnly = true)
    public List<IesResponseDTO> listarTodas() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public IesResponseDTO buscarPorId(Long id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<EstruturaIesDTO> estrutura() {
        return repository.findAll().stream()
                .map(ies -> new EstruturaIesDTO(toDTO(ies),
                        centroService.listarPorIes(ies.getId()).stream()
                                .map(centro -> new EstruturaCentroDTO(centro,
                                        cursoService.listarPorCentroAcademico(centro.id())))
                                .toList()))
                .toList();
    }

    @Transactional
    public IesResponseDTO atualizar(Long id, IesRequestDTO dto) {
        Ies ies = buscarEntidade(id);
        validar(dto);
        if (repository.existsByIdentificacaoReitorIgnoreCaseAndIdNot(dto.identificacaoReitor().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma IES com essa identificação de reitor.");
        }
        preencher(ies, dto);
        Ies salva = repository.save(ies);
        auditoria.registrar("ATUALIZACAO_IES", "IES " + id + " atualizada");
        return toDTO(salva);
    }

    @Transactional
    public void deletar(Long id) {
        Ies ies = buscarEntidade(id);
        if (centroRepository.existsByIes_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir a IES: existem centros acadêmicos vinculados a ela.");
        }
        repository.delete(ies);
        auditoria.registrar("EXCLUSAO_IES", "IES " + id + " excluída");
    }

    private Ies buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "IES não encontrada com id: " + id));
    }

    private void validar(IesRequestDTO dto) {
        validarObrigatorio(dto.sigla(), "sigla");
        validarObrigatorio(dto.nome(), "nome");
        validarObrigatorio(dto.identificacaoReitor(), "identificacaoReitor");
    }

    private void preencher(Ies ies, IesRequestDTO dto) {
        ies.setSigla(dto.sigla().trim());
        ies.setNome(dto.nome().trim());
        ies.setEmailCentral(dto.emailCentral());
        ies.setTelefoneCentral(dto.telefoneCentral());
        ies.setIdentificacaoReitor(dto.identificacaoReitor().trim());
        ies.setProReitoriasNomeacoes(dto.proReitoriasNomeacoes());
        if (dto.status() != null) {
            ies.setStatus(dto.status());
        }
    }

    private void validarObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O campo '" + campo + "' é obrigatório.");
        }
    }

    private IesResponseDTO toDTO(Ies ies) {
        return new IesResponseDTO(ies.getId(), ies.getSigla(), ies.getNome(), ies.getEmailCentral(),
                ies.getTelefoneCentral(), ies.getIdentificacaoReitor(), ies.getProReitoriasNomeacoes(),
                ies.getDataCadastramento(), ies.getStatus());
    }
}
