package com.hospital.hospital_api.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "agendamentos")
public class Agendamento {

    @Id
    @Column(name = "id_agendamentos")
    private Long idAgendamentos;

    @NotNull
    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @NotNull
    @Column(name = "id_funcionario", nullable = false)
    private Integer idFuncionario;

    @Column(name = "data_hora_entrada")
    private LocalDateTime dataHoraEntrada;

    @Size(max = 10)
    @Column(name = "pressao_arterial", length = 10)
    private String pressaoArterial;

    @Digits(integer = 3, fraction = 1)
    @Column(precision = 4, scale = 1)
    private BigDecimal temperatura;

    @Size(max = 20)
    @Column(name = "classificacao_risco", length = 20)
    private String classificacaoRisco;

    @Size(max = 20)
    @Column(name = "status_atendimento", length = 20)
    private String statusAtendimento;

    public Long getIdAgendamentos() {
        return idAgendamentos;
    }

    public void setIdAgendamentos(Long idAgendamentos) {
        this.idAgendamentos = idAgendamentos;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Long idPaciente) {
        this.idPaciente = idPaciente;
    }

    public Integer getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(Integer idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }

    public void setDataHoraEntrada(LocalDateTime dataHoraEntrada) {
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public String getPressaoArterial() {
        return pressaoArterial;
    }

    public void setPressaoArterial(String pressaoArterial) {
        this.pressaoArterial = pressaoArterial;
    }

    public BigDecimal getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(BigDecimal temperatura) {
        this.temperatura = temperatura;
    }

    public String getClassificacaoRisco() {
        return classificacaoRisco;
    }

    public void setClassificacaoRisco(String classificacaoRisco) {
        this.classificacaoRisco = classificacaoRisco;
    }

    public String getStatusAtendimento() {
        return statusAtendimento;
    }

    public void setStatusAtendimento(String statusAtendimento) {
        this.statusAtendimento = statusAtendimento;
    }
}
