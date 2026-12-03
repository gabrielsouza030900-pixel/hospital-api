package com.hospital.hospital_api.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Long idLog;

    @Column(name = "id_funcionario")
    private Integer idFuncionario;

    @Size(max = 50)
    @Column(length = 50)
    private String acao;

    @Size(max = 50)
    @Column(name = "tabela_afetada", length = 50)
    private String tabelaAfetada;

    @Column(name = "registro_id")
    private Long registroId;

    @Size(max = 45)
    @Column(name = "ip_origem", length = 45)
    private String ipOrigem;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    public Long getIdLog() {
        return idLog;
    }

    public Integer getIdFuncionario() {
        return idFuncionario;
    }

    public String getAcao() {
        return acao;
    }

    public String getTabelaAfetada() {
        return tabelaAfetada;
    }

    public Long getRegistroId() {
        return registroId;
    }

    public String getIpOrigem() {
        return ipOrigem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setIdFuncionario(Integer idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public void setAcao(String acao) {
        this.acao = acao;
    }

    public void setTabelaAfetada(String tabelaAfetada) {
        this.tabelaAfetada = tabelaAfetada;
    }

    public void setRegistroId(Long registroId) {
        this.registroId = registroId;
    }

    public void setIpOrigem(String ipOrigem) {
        this.ipOrigem = ipOrigem;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
