package com.hospital.hospital_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_api.model.Prontuario;
import java.util.List;
import java.util.Optional;

public interface ProntuarioRepository extends JpaRepository<Prontuario, Long> {
    List<Prontuario> findAllByIdMedico(Integer idMedico);

    Optional<Prontuario> findByIdProntuarioAndIdMedico(Long idProntuario, Integer idMedico);

    boolean existsByIdPacienteAndIdMedico(Long idPaciente, Integer idMedico);
}
