package com.hospital.hospital_api.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "prontuarios")
public class Prontuario {

    @Id
    @Column(name = "id_prontuario")
    private Long idProntuario;

    @NotNull
    @Column(name = "id_atendimento", nullable = false)
    private Long idAtendimento;

    @NotNull
    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @NotNull
    @Column(name = "id_medico", nullable = false)
    private Integer idMedico;

    @Column(name = "queixa_principal", columnDefinition = "TEXT")
    private String queixaPrincipal;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Size(max = 10)
    @Column(name = "codigo_internacional_doencas", length = 10)
    private String codigoInternacionalDoencas;

    @Column(name = "prescricao_medica", columnDefinition = "TEXT")
    private String prescricaoMedica;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    public Long getIdProntuario() {
        return idProntuario;
    }

    public void setIdProntuario(Long idProntuario) {
        this.idProntuario = idProntuario;
    }

    public Long getIdAtendimento() {
        return idAtendimento;
    }

    public void setIdAtendimento(Long idAtendimento) {
        this.idAtendimento = idAtendimento;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Long idPaciente) {
        this.idPaciente = idPaciente;
    }

    public Integer getIdMedico() {
        return idMedico;
    }

    public void setIdMedico(Integer idMedico) {
        this.idMedico = idMedico;
    }

    public String getQueixaPrincipal() {
        return queixaPrincipal;
    }

    public void setQueixaPrincipal(String queixaPrincipal) {
        this.queixaPrincipal = queixaPrincipal;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getCodigoInternacionalDoencas() {
        return codigoInternacionalDoencas;
    }

    public void setCodigoInternacionalDoencas(String codigoInternacionalDoencas) {
        this.codigoInternacionalDoencas = codigoInternacionalDoencas;
    }

    public String getPrescricaoMedica() {
        return prescricaoMedica;
    }

    public void setPrescricaoMedica(String prescricaoMedica) {
        this.prescricaoMedica = prescricaoMedica;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
