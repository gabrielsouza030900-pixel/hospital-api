package com.hospital.hospital_api.controller;

import com.hospital.hospital_api.model.Medico;
import com.hospital.hospital_api.model.Funcionario;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.repository.MedicoRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {
    
    private final MedicoRepository medicoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final AuditoriaService auditoriaService;

    public MedicoController(
            MedicoRepository medicoRepository,
            FuncionarioRepository funcionarioRepository,
            AuditoriaService auditoriaService) {
        this.medicoRepository = medicoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Medico> buscarPorId(@PathVariable Integer id) {
        return medicoRepository.findById(id)
                .map(medico -> ResponseEntity.ok(medico))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Medico> cadastrar(
            @Valid @RequestBody Medico medico,
            HttpServletRequest request) {
        if (medico.getFuncionario() == null || medico.getFuncionario().getIdFuncionario() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Funcionario> funcionario = funcionarioRepository.findById(
                medico.getFuncionario().getIdFuncionario());
        if (funcionario.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        medico.setFuncionario(funcionario.get());
        Medico novoMedico = medicoRepository.save(medico);
        auditoriaService.registrar("CREATE", "medicos", novoMedico.getIdMedico().longValue(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoMedico);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Medico> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Medico dados,
            HttpServletRequest request) {
        Optional<Medico> existente = medicoRepository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Medico medico = existente.get();
        if (dados.getFuncionario() != null) {
            Integer idFuncionario = dados.getFuncionario().getIdFuncionario();
            if (idFuncionario == null) {
                return ResponseEntity.badRequest().build();
            }

            Optional<Funcionario> funcionario = funcionarioRepository.findById(idFuncionario);
            if (funcionario.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            medico.setFuncionario(funcionario.get());
        }
        medico.setCrm(dados.getCrm());
        medico.setEspecialidadePrincipal(dados.getEspecialidadePrincipal());
        Medico atualizado = medicoRepository.save(medico);
        auditoriaService.registrar("UPDATE", "medicos", atualizado.getIdMedico().longValue(), request);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Integer id, HttpServletRequest request) {
        return medicoRepository.findById(id)
                .map(medico -> {
                    medicoRepository.delete(medico);
                    auditoriaService.registrar("DELETE", "medicos", id.longValue(), request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}