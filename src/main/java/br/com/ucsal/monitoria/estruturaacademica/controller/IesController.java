package br.com.ucsal.monitoria.estruturaacademica.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ucsal.monitoria.estruturaacademica.dto.EstruturaIesDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.IesRequestDTO;
import br.com.ucsal.monitoria.estruturaacademica.dto.IesResponseDTO;
import br.com.ucsal.monitoria.estruturaacademica.model.service.IesService;

@RestController
@RequestMapping("/api/ies")
public class IesController {

    private final IesService service;

    public IesController(IesService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IesResponseDTO> cadastrar(@RequestBody IesRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<IesResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/estrutura")
    public ResponseEntity<List<EstruturaIesDTO>> estrutura() {
        return ResponseEntity.ok(service.estrutura());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IesResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IesResponseDTO> atualizar(@PathVariable Long id, @RequestBody IesRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
