package com.hospital.hospital_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "convenios")
public class Convenio {

    @Id
    @Column(name = "id_convenio")
    private Integer idConvenio;

    @Size(max = 100)
    @Column(name = "nome_convenio", length = 100)
    private String nomeConvenio;

    @Size(max = 14)
    @Column(length = 14)
    private String cnpj;

    @Size(max = 150)
    @Column(name = "razao_social", length = 150)
    private String razaoSocial;

    @Size(max = 150)
    @Column(name = "registro_ans", length = 150)
    private String registroAns;

    public Integer getIdConvenio() {
        return idConvenio;
    }

    public void setIdConvenio(Integer idConvenio) {
        this.idConvenio = idConvenio;
    }

    public String getNomeConvenio() {
        return nomeConvenio;
    }

    public void setNomeConvenio(String nomeConvenio) {
        this.nomeConvenio = nomeConvenio;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getRegistroAns() {
        return registroAns;
    }

    public void setRegistroAns(String registroAns) {
        this.registroAns = registroAns;
    }
}
