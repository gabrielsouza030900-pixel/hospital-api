package com.hospital.hospital_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_api.model.Agendamento;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findAllByIdFuncionario(Integer idFuncionario);

    Optional<Agendamento> findByIdAgendamentosAndIdFuncionario(Long idAgendamentos, Integer idFuncionario);
}
