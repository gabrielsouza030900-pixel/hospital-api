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

import com.hospital.hospital_api.model.Agendamento;
import com.hospital.hospital_api.repository.AgendamentoRepository;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.service.ClinicalAccessService;
import com.hospital.hospital_api.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final PacienteRepository pacienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final AuditoriaService auditoriaService;
    private final ClinicalAccessService clinicalAccessService;

    public AgendamentoController(
            AgendamentoRepository agendamentoRepository,
            PacienteRepository pacienteRepository,
            FuncionarioRepository funcionarioRepository,
            AuditoriaService auditoriaService,
            ClinicalAccessService clinicalAccessService) {
        this.agendamentoRepository = agendamentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.auditoriaService = auditoriaService;
        this.clinicalAccessService = clinicalAccessService;
    }

    @GetMapping
    public List<?> listarTodos() {
        return clinicalAccessService.findAccessibleAgendamentos().stream()
                .map(agendamento -> clinicalAccessService.isAttendant()
                        ? toAttendantResponse(agendamento)
                        : agendamento)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElse(null);
        if (agendamento == null || !clinicalAccessService.canAccessAgendamento(agendamento)) {
            return ResponseEntity.notFound().build();
        }
        if (clinicalAccessService.isAttendant()) {
            return ResponseEntity.ok(toAttendantResponse(agendamento));
        }
        return ResponseEntity.ok(agendamento);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody Agendamento dados,
            HttpServletRequest request) {
        if (dados.getIdAgendamentos() == null) {
            return ResponseEntity.badRequest().build();
        }
        if (!clinicalAccessService.isAdmin()
                && !dados.getIdFuncionario().equals(clinicalAccessService.currentEmployeeId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (clinicalAccessService.isAttendant() && hasTriageData(dados)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!referenciasExistem(dados)) {
            return ResponseEntity.notFound().build();
        }
        Agendamento novo = agendamentoRepository.save(dados);
        auditoriaService.registrar(
                "CREATE", "agendamentos", novo.getIdAgendamentos(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                clinicalAccessService.isAttendant() ? toAttendantResponse(novo) : novo);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Agendamento dados,
            HttpServletRequest request) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElse(null);
        if (agendamento == null || !clinicalAccessService.canAccessAgendamento(agendamento)) {
            return ResponseEntity.notFound().build();
        }
        if (!clinicalAccessService.isAdmin()
                && !dados.getIdFuncionario().equals(clinicalAccessService.currentEmployeeId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (clinicalAccessService.isAttendant() && hasTriageData(dados)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!referenciasExistem(dados)) {
            return ResponseEntity.notFound().build();
        }
        agendamento.setIdPaciente(dados.getIdPaciente());
        agendamento.setIdFuncionario(dados.getIdFuncionario());
        agendamento.setDataHoraEntrada(dados.getDataHoraEntrada());
        if (!clinicalAccessService.isAttendant()) {
            agendamento.setPressaoArterial(dados.getPressaoArterial());
            agendamento.setTemperatura(dados.getTemperatura());
            agendamento.setClassificacaoRisco(dados.getClassificacaoRisco());
        }
        agendamento.setStatusAtendimento(dados.getStatusAtendimento());
        Agendamento atualizado = agendamentoRepository.save(agendamento);
        auditoriaService.registrar("UPDATE", "agendamentos", id, request);
        return ResponseEntity.ok(
                clinicalAccessService.isAttendant() ? toAttendantResponse(atualizado) : atualizado);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Long id, HttpServletRequest request) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElse(null);
        if (agendamento == null || !clinicalAccessService.canAccessAgendamento(agendamento)) {
            return ResponseEntity.notFound().build();
        }
        agendamentoRepository.delete(agendamento);
        auditoriaService.registrar("DELETE", "agendamentos", id, request);
        return ResponseEntity.noContent().build();
    }

    private boolean hasTriageData(Agendamento agendamento) {
        return agendamento.getPressaoArterial() != null
                && !agendamento.getPressaoArterial().isBlank()
                || agendamento.getTemperatura() != null
                || agendamento.getClassificacaoRisco() != null
                && !agendamento.getClassificacaoRisco().isBlank();
    }

    private AttendantAgendamentoResponse toAttendantResponse(Agendamento agendamento) {
        return new AttendantAgendamentoResponse(
                agendamento.getIdAgendamentos(),
                agendamento.getIdPaciente(),
                agendamento.getIdFuncionario(),
                agendamento.getDataHoraEntrada(),
                agendamento.getStatusAtendimento());
    }

    public record AttendantAgendamentoResponse(
            Long idAgendamentos,
            Long idPaciente,
            Integer idFuncionario,
            java.time.LocalDateTime dataHoraEntrada,
            String statusAtendimento) {
    }

    private boolean referenciasExistem(Agendamento agendamento) {
        return pacienteRepository.existsById(agendamento.getIdPaciente())
                && funcionarioRepository.existsById(agendamento.getIdFuncionario());
    }
}
