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

import com.hospital.hospital_api.model.Atendimento;
import com.hospital.hospital_api.repository.AtendimentoRepository;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import com.hospital.hospital_api.service.ClinicalAccessService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/atendimentos")
public class AtendimentoController {

    private final AtendimentoRepository atendimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final AuditoriaService auditoriaService;
    private final ClinicalAccessService clinicalAccessService;

    public AtendimentoController(
            AtendimentoRepository atendimentoRepository,
            PacienteRepository pacienteRepository,
            FuncionarioRepository funcionarioRepository,
            AuditoriaService auditoriaService,
            ClinicalAccessService clinicalAccessService) {
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.auditoriaService = auditoriaService;
        this.clinicalAccessService = clinicalAccessService;
    }

    @GetMapping
    public List<Atendimento> listarTodos() {
        return clinicalAccessService.findAccessibleAtendimentos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Atendimento> buscarPorId(@PathVariable Long id) {
        Atendimento atendimento = atendimentoRepository.findById(id).orElse(null);
        if (atendimento == null || !clinicalAccessService.canAccessAtendimento(atendimento)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(atendimento);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Atendimento> cadastrar(
            @Valid @RequestBody Atendimento dados,
            HttpServletRequest request) {
        if (clinicalAccessService.isPhysician()
                && !dados.getIdFuncionario().equals(clinicalAccessService.currentEmployeeId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!referenciasExistem(dados)) {
            return ResponseEntity.notFound().build();
        }
        dados.setIdAtendimento(null);
        Atendimento novo = atendimentoRepository.save(dados);
        auditoriaService.registrar("CREATE", "atendimentos", novo.getIdAtendimento(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Atendimento> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Atendimento dados,
            HttpServletRequest request) {
        return atendimentoRepository.findById(id)
                .map(atendimento -> {
                        if (!clinicalAccessService.canAccessAtendimento(atendimento)) {
                            return ResponseEntity.notFound().<Atendimento>build();
                        }
                        if (clinicalAccessService.isPhysician()
                                && !dados.getIdFuncionario().equals(clinicalAccessService.currentEmployeeId())) {
                            return ResponseEntity.status(HttpStatus.FORBIDDEN).<Atendimento>build();
                        }
                    if (!referenciasExistem(dados)) {
                        return ResponseEntity.notFound().<Atendimento>build();
                    }
                    atendimento.setIdPaciente(dados.getIdPaciente());
                    atendimento.setIdFuncionario(dados.getIdFuncionario());
                    atendimento.setDataHora(dados.getDataHora());
                    Atendimento atualizado = atendimentoRepository.save(atendimento);
                    auditoriaService.registrar("UPDATE", "atendimentos", id, request);
                    return ResponseEntity.ok(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Long id, HttpServletRequest request) {
        return atendimentoRepository.findById(id)
                .map(atendimento -> {
                    if (!clinicalAccessService.canAccessAtendimento(atendimento)) {
                        return ResponseEntity.notFound().<Void>build();
                    }
                    atendimentoRepository.delete(atendimento);
                    auditoriaService.registrar("DELETE", "atendimentos", id, request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private boolean referenciasExistem(Atendimento atendimento) {
        return pacienteRepository.existsById(atendimento.getIdPaciente())
                && funcionarioRepository.existsById(atendimento.getIdFuncionario());
    }
}
