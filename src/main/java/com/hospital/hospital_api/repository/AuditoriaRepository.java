package com.hospital.hospital_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_api.model.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
}
