package com.hospital.hospital_api.controller;

import java.util.List;

import jakarta.validation.Valid;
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

import com.hospital.hospital_api.model.Convenio;
import com.hospital.hospital_api.repository.ConvenioRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/convenios")
public class ConvenioController {

    private final ConvenioRepository convenioRepository;
    private final AuditoriaService auditoriaService;

    public ConvenioController(ConvenioRepository convenioRepository, AuditoriaService auditoriaService) {
        this.convenioRepository = convenioRepository;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<Convenio> listarTodos() {
        return convenioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Convenio> buscarPorId(@PathVariable Integer id) {
        return convenioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Convenio> cadastrar(
            @Valid @RequestBody Convenio dados,
            HttpServletRequest request) {
        if (dados.getIdConvenio() == null) {
            return ResponseEntity.badRequest().build();
        }
        Convenio novo = convenioRepository.save(dados);
        auditoriaService.registrar("CREATE", "convenios", novo.getIdConvenio().longValue(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Convenio> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Convenio dados,
            HttpServletRequest request) {
        return convenioRepository.findById(id)
                .map(convenio -> {
                    convenio.setNomeConvenio(dados.getNomeConvenio());
                    convenio.setCnpj(dados.getCnpj());
                    convenio.setRazaoSocial(dados.getRazaoSocial());
                    convenio.setRegistroAns(dados.getRegistroAns());
                    Convenio atualizado = convenioRepository.save(convenio);
                    auditoriaService.registrar("UPDATE", "convenios", id.longValue(), request);
                    return ResponseEntity.ok(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Integer id, HttpServletRequest request) {
        return convenioRepository.findById(id)
                .map(convenio -> {
                    convenioRepository.delete(convenio);
                    auditoriaService.registrar("DELETE", "convenios", id.longValue(), request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
