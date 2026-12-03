package com.hospital.hospital_api.controller;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.hospital_api.model.Atendimento;
import com.hospital.hospital_api.model.Medico;
import com.hospital.hospital_api.model.Prontuario;
import com.hospital.hospital_api.repository.AtendimentoRepository;
import com.hospital.hospital_api.repository.MedicoRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.repository.ProntuarioRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import com.hospital.hospital_api.service.ClinicalAccessService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/prontuarios")
public class ProntuarioController {

    private final ProntuarioRepository prontuarioRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final AuditoriaService auditoriaService;
    private final ClinicalAccessService clinicalAccessService;

    public ProntuarioController(
            ProntuarioRepository prontuarioRepository,
            AtendimentoRepository atendimentoRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            AuditoriaService auditoriaService,
            ClinicalAccessService clinicalAccessService) {
        this.prontuarioRepository = prontuarioRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.auditoriaService = auditoriaService;
        this.clinicalAccessService = clinicalAccessService;
    }

    @GetMapping
    public List<Prontuario> listarTodos() {
        return clinicalAccessService.findAccessibleProntuarios();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prontuario> buscarPorId(@PathVariable Long id) {
        Prontuario prontuario = prontuarioRepository.findById(id).orElse(null);
        if (prontuario == null || !clinicalAccessService.canAccessProntuario(prontuario)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(prontuario);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Prontuario> cadastrar(
            @Valid @RequestBody Prontuario dados,
            HttpServletRequest request) {
        if (clinicalAccessService.isPhysician()
                && !Objects.equals(clinicalAccessService.currentDoctorId(), dados.getIdMedico())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (clinicalAccessService.isPhysician()
                && !clinicalAccessService.canAccessPatient(dados.getIdPaciente())) {
            return ResponseEntity.notFound().build();
        }
        if (dados.getIdProntuario() == null || !referenciasValidas(dados)) {
            return ResponseEntity.badRequest().build();
        }
        Prontuario novo = prontuarioRepository.save(dados);
        auditoriaService.registrar("CREATE", "prontuarios", novo.getIdProntuario(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Prontuario> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Prontuario dados,
            HttpServletRequest request) {
        Prontuario prontuario = prontuarioRepository.findById(id).orElse(null);
        if (prontuario == null || !clinicalAccessService.canAccessProntuario(prontuario)) {
            return ResponseEntity.notFound().build();
        }
        if (clinicalAccessService.isPhysician()
                && !Objects.equals(clinicalAccessService.currentDoctorId(), dados.getIdMedico())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (clinicalAccessService.isPhysician()
                && !clinicalAccessService.canAccessPatient(dados.getIdPaciente())) {
            return ResponseEntity.notFound().build();
        }
        if (!referenciasValidas(dados)) {
            return ResponseEntity.badRequest().build();
        }
        prontuario.setIdAtendimento(dados.getIdAtendimento());
        prontuario.setIdPaciente(dados.getIdPaciente());
        prontuario.setIdMedico(dados.getIdMedico());
        prontuario.setQueixaPrincipal(dados.getQueixaPrincipal());
        prontuario.setDiagnostico(dados.getDiagnostico());
        prontuario.setCodigoInternacionalDoencas(dados.getCodigoInternacionalDoencas());
        prontuario.setPrescricaoMedica(dados.getPrescricaoMedica());
        prontuario.setDataHora(dados.getDataHora());
        Prontuario atualizado = prontuarioRepository.save(prontuario);
        auditoriaService.registrar("UPDATE", "prontuarios", id, request);
        return ResponseEntity.ok(atualizado);
    }

    private boolean referenciasValidas(Prontuario prontuario) {
        if (!pacienteRepository.existsById(prontuario.getIdPaciente())) {
            return false;
        }
        Atendimento atendimento = atendimentoRepository.findById(prontuario.getIdAtendimento()).orElse(null);
        Medico medico = medicoRepository.findById(prontuario.getIdMedico()).orElse(null);
        return atendimento != null
                && medico != null
                && Objects.equals(atendimento.getIdPaciente(), prontuario.getIdPaciente());
    }
}
