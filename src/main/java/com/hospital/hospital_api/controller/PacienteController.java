package com.hospital.hospital_api.controller;
import java.util.List;
import java.util.ArrayList;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.hospital_api.model.Paciente;
import com.hospital.hospital_api.exception.ApiErrorResponse;
import com.hospital.hospital_api.repository.ConvenioRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import com.hospital.hospital_api.service.ClinicalAccessService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteRepository pacienteRepository;
    private final ConvenioRepository convenioRepository;
    private final AuditoriaService auditoriaService;
    private final ClinicalAccessService clinicalAccessService;

    public PacienteController(
            PacienteRepository pacienteRepository,
            ConvenioRepository convenioRepository,
            AuditoriaService auditoriaService,
            ClinicalAccessService clinicalAccessService) {
        this.pacienteRepository = pacienteRepository;
        this.convenioRepository = convenioRepository;
        this.auditoriaService = auditoriaService;
        this.clinicalAccessService = clinicalAccessService;
    }

    // LISTAR TODOS (GET)
    @GetMapping
    public List<?> listarTodos() {
        if (clinicalAccessService.isAdmin()) {
            return pacienteRepository.findAll();
        }
        if (clinicalAccessService.isAttendant()) {
            return pacienteRepository.findAll().stream()
                    .map(this::toDemographicResponse)
                    .toList();
        }
        return clinicalAccessService.findPatientsLinkedToCurrentPhysician();
    }

    // BUSCAR POR ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Paciente paciente = pacienteRepository.findById(id).orElse(null);
        if (paciente == null
                || !clinicalAccessService.isAdmin()
                && !clinicalAccessService.isAttendant()
                && !clinicalAccessService.canAccessPatient(id)) {
            return ResponseEntity.notFound().build();
        }
        if (clinicalAccessService.isAttendant()) {
            return ResponseEntity.ok(toDemographicResponse(paciente));
        }
        return ResponseEntity.ok(paciente);
    }

    // CADASTRAR NOVO PACIENTE (POST)
    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Paciente paciente, HttpServletRequest request) {
        if (clinicalAccessService.isAttendant() && hasRestrictedPatientData(paciente)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ApiErrorResponse("Atendentes podem enviar somente dados demograficos", List.of()));
        }
        List<ApiErrorResponse.FieldError> errors = validarCamposCondicionais(paciente);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Dados enviados invalidos", errors));
        }
        Paciente novoPaciente = pacienteRepository.save(paciente);
        auditoriaService.registrar("CREATE", "paciente", novoPaciente.getId(), request);
        if (clinicalAccessService.isAttendant()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(toDemographicResponse(novoPaciente));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(novoPaciente);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Paciente dados,
            HttpServletRequest request) {
        Paciente paciente = pacienteRepository.findById(id).orElse(null);
        if (paciente == null) {
            return ResponseEntity.notFound().build();
        }
        if (clinicalAccessService.isPhysician() && !clinicalAccessService.canAccessPatient(id)) {
            return ResponseEntity.notFound().build();
        }
        if (clinicalAccessService.isAttendant() && hasRestrictedPatientData(dados)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ApiErrorResponse("Atendentes podem enviar somente dados demograficos", List.of()));
        }

        List<ApiErrorResponse.FieldError> errors = validarCamposCondicionais(dados);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Dados enviados invalidos", errors));
        }

        paciente.setNome(dados.getNome());
        paciente.setNomeSocial(dados.getNomeSocial());
        paciente.setCpf(dados.getCpf());
        paciente.setRg(dados.getRg());
        paciente.setDataNascimento(dados.getDataNascimento());
        paciente.setTelefone(dados.getTelefone());
        paciente.setEmail(dados.getEmail());
        paciente.setEndereco(dados.getEndereco());
        paciente.setSexoBiologico(dados.getSexoBiologico());
        if (!clinicalAccessService.isAttendant()) {
            paciente.setTipoSanguineo(dados.getTipoSanguineo());
            paciente.setPossuiConvenio(dados.isPossuiConvenio());
            paciente.setIdConvenio(dados.getIdConvenio());
            paciente.setNumeroCarteiraConvenio(dados.getNumeroCarteiraConvenio());
            paciente.setValidadeCarteiraConvenio(dados.getValidadeCarteiraConvenio());
            paciente.setNomeContatoEmergencia(dados.getNomeContatoEmergencia());
            paciente.setParentescoEmergencia(dados.getParentescoEmergencia());
            paciente.setTelefoneEmergencia(dados.getTelefoneEmergencia());
            paciente.setConsentimentoLgpd(dados.isConsentimentoLgpd());
            paciente.setDataConsentimentoLgpd(dados.getDataConsentimentoLgpd());
        }
        Paciente atualizado = pacienteRepository.save(paciente);
        auditoriaService.registrar("UPDATE", "paciente", atualizado.getId(), request);
        if (clinicalAccessService.isAttendant()) {
            return ResponseEntity.ok(toDemographicResponse(atualizado));
        }
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Long id, HttpServletRequest request) {
        return pacienteRepository.findById(id)
                .map(paciente -> {
                    pacienteRepository.delete(paciente);
                    auditoriaService.registrar("DELETE", "paciente", id, request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private List<ApiErrorResponse.FieldError> validarCamposCondicionais(Paciente paciente) {
        List<ApiErrorResponse.FieldError> errors = new ArrayList<>();
        if (paciente.isPossuiConvenio()) {
            if (paciente.getIdConvenio() == null) {
                errors.add(new ApiErrorResponse.FieldError("idConvenio", "O convenio e obrigatorio"));
            } else if (!convenioRepository.existsById(paciente.getIdConvenio())) {
                errors.add(new ApiErrorResponse.FieldError("idConvenio", "O convenio informado nao existe"));
            }
            if (paciente.getNumeroCarteiraConvenio() == null
                    || paciente.getNumeroCarteiraConvenio().isBlank()) {
                errors.add(new ApiErrorResponse.FieldError(
                        "numeroCarteiraConvenio", "O numero da carteira e obrigatorio"));
            }
        }

        boolean hasEmergencyContact = paciente.getNomeContatoEmergencia() != null
                && !paciente.getNomeContatoEmergencia().isBlank()
                || paciente.getParentescoEmergencia() != null
                && !paciente.getParentescoEmergencia().isBlank()
                || paciente.getTelefoneEmergencia() != null
                && !paciente.getTelefoneEmergencia().isBlank();
        if (hasEmergencyContact) {
            if (paciente.getNomeContatoEmergencia() == null
                    || paciente.getNomeContatoEmergencia().isBlank()) {
                errors.add(new ApiErrorResponse.FieldError(
                        "nomeContatoEmergencia", "O nome do contato de emergencia e obrigatorio"));
            }
            if (paciente.getParentescoEmergencia() == null
                    || paciente.getParentescoEmergencia().isBlank()) {
                errors.add(new ApiErrorResponse.FieldError(
                        "parentescoEmergencia", "O parentesco do contato de emergencia e obrigatorio"));
            }
            if (paciente.getTelefoneEmergencia() == null
                    || paciente.getTelefoneEmergencia().isBlank()) {
                errors.add(new ApiErrorResponse.FieldError(
                        "telefoneEmergencia", "O telefone do contato de emergencia e obrigatorio"));
            }
        }

        if (paciente.isConsentimentoLgpd() && paciente.getDataConsentimentoLgpd() == null) {
            errors.add(new ApiErrorResponse.FieldError(
                    "dataConsentimentoLgpd", "A data e obrigatoria quando ha consentimento"));
        } else if (!paciente.isConsentimentoLgpd() && paciente.getDataConsentimentoLgpd() != null) {
            errors.add(new ApiErrorResponse.FieldError(
                    "dataConsentimentoLgpd", "Nao informe a data sem consentimento"));
        }
        return errors;
    }

    private boolean hasRestrictedPatientData(Paciente paciente) {
        return hasText(paciente.getTipoSanguineo())
                || paciente.isPossuiConvenio()
                || paciente.getIdConvenio() != null
                || hasText(paciente.getNumeroCarteiraConvenio())
                || paciente.getValidadeCarteiraConvenio() != null
                || hasText(paciente.getNomeContatoEmergencia())
                || hasText(paciente.getParentescoEmergencia())
                || hasText(paciente.getTelefoneEmergencia())
                || paciente.isConsentimentoLgpd()
                || paciente.getDataConsentimentoLgpd() != null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private PacienteDemographicResponse toDemographicResponse(Paciente paciente) {
        return new PacienteDemographicResponse(
                paciente.getId(),
                paciente.getNome(),
                paciente.getNomeSocial(),
                paciente.getCpf(),
                paciente.getRg(),
                paciente.getDataNascimento(),
                paciente.getTelefone(),
                paciente.getEmail(),
                paciente.getEndereco(),
                paciente.getSexoBiologico());
    }

    public record PacienteDemographicResponse(
            Long id,
            String nome,
            String nomeSocial,
            String cpf,
            String rg,
            java.time.LocalDate dataNascimento,
            String telefone,
            String email,
            String endereco,
            String sexoBiologico) {
    }
}