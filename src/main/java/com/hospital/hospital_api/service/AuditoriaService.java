package com.hospital.hospital_api.service;

import java.time.LocalDateTime;

import com.hospital.hospital_api.model.Auditoria;
import com.hospital.hospital_api.repository.AuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(String acao, String tabela, Long registroId, HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new IllegalStateException("Nao foi possivel identificar o funcionario da auditoria");
        }

        Object employeeId = jwtAuthentication.getToken().getClaim("employeeId");
        if (!(employeeId instanceof Number id)) {
            throw new IllegalStateException("O token autenticado nao contem o ID do funcionario");
        }
        registrar(id.intValue(), acao, tabela, registroId, request);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(
            Integer idFuncionario,
            String acao,
            String tabela,
            Long registroId,
            HttpServletRequest request) {
        Auditoria auditoria = new Auditoria();
        auditoria.setIdFuncionario(idFuncionario);
        auditoria.setAcao(acao);
        auditoria.setTabelaAfetada(tabela);
        auditoria.setRegistroId(registroId);
        auditoria.setIpOrigem(request.getRemoteAddr());
        auditoria.setDataHora(LocalDateTime.now());
        auditoriaRepository.saveAndFlush(auditoria);
    }
}
