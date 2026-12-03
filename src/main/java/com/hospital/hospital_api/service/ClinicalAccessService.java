package com.hospital.hospital_api.service;

import java.util.List;

import com.hospital.hospital_api.model.Agendamento;
import com.hospital.hospital_api.model.Atendimento;
import com.hospital.hospital_api.model.Paciente;
import com.hospital.hospital_api.model.Prontuario;
import com.hospital.hospital_api.repository.AgendamentoRepository;
import com.hospital.hospital_api.repository.AtendimentoRepository;
import com.hospital.hospital_api.repository.MedicoRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.repository.ProntuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class ClinicalAccessService {

    private final AgendamentoRepository agendamentoRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProntuarioRepository prontuarioRepository;

    public ClinicalAccessService(
            AgendamentoRepository agendamentoRepository,
            AtendimentoRepository atendimentoRepository,
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            ProntuarioRepository prontuarioRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.prontuarioRepository = prontuarioRepository;
    }

    public boolean isAdmin() {
        return hasRole("ROLE_ADMIN");
    }

    public boolean isPhysician() {
        return hasRole("ROLE_MEDICO");
    }

    public boolean isAttendant() {
        return hasRole("ROLE_ATENDENTE");
    }

    public Integer currentEmployeeId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new IllegalStateException("Nao foi possivel identificar o funcionario autenticado");
        }

        Object employeeId = jwtAuthentication.getToken().getClaim("employeeId");
        if (!(employeeId instanceof Number id)) {
            throw new IllegalStateException("O token autenticado nao contem o ID do funcionario");
        }
        return id.intValue();
    }

    public Integer currentDoctorId() {
        return medicoRepository.findByFuncionario_IdFuncionario(currentEmployeeId())
                .map(medico -> medico.getIdMedico())
                .orElse(null);
    }

    public boolean canAccessPatient(Long idPaciente) {
        if (isAdmin()) {
            return true;
        }
        if (!isPhysician()) {
            return false;
        }

        Integer idFuncionario = currentEmployeeId();
        Integer idMedico = currentDoctorId();
        return atendimentoRepository.existsByIdPacienteAndIdFuncionario(idPaciente, idFuncionario)
                || idMedico != null
                && prontuarioRepository.existsByIdPacienteAndIdMedico(idPaciente, idMedico);
    }

    public List<Paciente> findPatientsLinkedToCurrentPhysician() {
        Integer idMedico = currentDoctorId();
        return pacienteRepository.findLinkedToClinician(
                currentEmployeeId(), idMedico == null ? 0 : idMedico);
    }

    public boolean canAccessAtendimento(Atendimento atendimento) {
        return isAdmin()
                || isPhysician()
                && atendimento.getIdFuncionario().equals(currentEmployeeId());
    }

    public List<Atendimento> findAccessibleAtendimentos() {
        return isAdmin()
                ? atendimentoRepository.findAll()
                : atendimentoRepository.findAllByIdFuncionario(currentEmployeeId());
    }

    public boolean canAccessAgendamento(Agendamento agendamento) {
        return isAdmin()
                || (isPhysician() || isAttendant())
                && agendamento.getIdFuncionario().equals(currentEmployeeId());
    }

    public List<Agendamento> findAccessibleAgendamentos() {
        return isAdmin()
                ? agendamentoRepository.findAll()
                : agendamentoRepository.findAllByIdFuncionario(currentEmployeeId());
    }

    public boolean canAccessProntuario(Prontuario prontuario) {
        if (isAdmin()) {
            return true;
        }
        Integer idMedico = currentDoctorId();
        return isPhysician()
                && idMedico != null
                && idMedico.equals(prontuario.getIdMedico());
    }

    public List<Prontuario> findAccessibleProntuarios() {
        if (isAdmin()) {
            return prontuarioRepository.findAll();
        }
        Integer idMedico = currentDoctorId();
        return idMedico == null ? List.of() : prontuarioRepository.findAllByIdMedico(idMedico);
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
