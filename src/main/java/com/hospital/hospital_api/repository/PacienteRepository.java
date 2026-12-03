package com.hospital.hospital_api.repository;

import com.hospital.hospital_api.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long>{

    @Query("""
            select distinct p from Paciente p
            where p.id in (
                select a.idPaciente from Atendimento a where a.idFuncionario = :idFuncionario
            )
            or p.id in (
                select pr.idPaciente from Prontuario pr where pr.idMedico = :idMedico
            )
            """)
    List<Paciente> findLinkedToClinician(
            @Param("idFuncionario") Integer idFuncionario,
            @Param("idMedico") Integer idMedico);
}
