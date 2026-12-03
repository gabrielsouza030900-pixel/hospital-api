package com.hospital.hospital_api.repository;

import com.hospital.hospital_api.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Integer> {

    Optional<Funcionario> findByMatricula(String matricula);

    boolean existsByPerfilAcessoIgnoreCase(String perfilAcesso);
}
