package com.hospital.hospital_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_api.model.Atendimento;
import java.util.List;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findAllByIdFuncionario(Integer idFuncionario);

    boolean existsByIdPacienteAndIdFuncionario(Long idPaciente, Integer idFuncionario);

    java.util.Optional<Atendimento> findByIdAtendimentoAndIdFuncionario(Long idAtendimento, Integer idFuncionario);
}
