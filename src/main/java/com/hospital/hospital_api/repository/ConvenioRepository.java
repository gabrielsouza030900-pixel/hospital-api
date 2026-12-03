package com.hospital.hospital_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.hospital_api.model.Convenio;

public interface ConvenioRepository extends JpaRepository<Convenio, Integer> {
}
