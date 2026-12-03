package com.hospital.hospital_api.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table (name = "paciente")
public class Paciente {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente")
	private Long id;
	
	@Column(name = "nome_completo" , nullable = false , length = 150)
	@NotBlank(message = "O nome completo e obrigatorio")
	@Size(max = 150, message = "O nome completo deve ter no maximo 150 caracteres")
    private String nomeCompleto;
    
	@Column (name = "nome_social", length = 150)
	@Size(max = 150, message = "O nome social deve ter no maximo 150 caracteres")
	private String nomeSocial;
	
	@Column(nullable = false, unique = true, length = 14)
	@NotBlank(message = "O CPF e obrigatorio")
	@Pattern(regexp = "^\\d{11}$", message = "O CPF deve conter exatamente 11 digitos")
    private String cpf;

    @Column(length = 20)
	@Size(max = 20, message = "O RG deve ter no maximo 20 caracteres")
    private String rg;
    
    @Column(name = "data_nascimento", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
	@NotNull(message = "A data de nascimento e obrigatoria")
	@PastOrPresent(message = "A data de nascimento nao pode estar no futuro")
    private LocalDate dataNascimento;

    @Column(name = "telefone_principal", nullable = false, length = 15)
	@NotBlank(message = "O telefone principal e obrigatorio")
	@Size(max = 15, message = "O telefone deve ter no maximo 15 caracteres")
    private String telefonePrincipal;

    @Column(length = 100)
	@Email(message = "O e-mail informado e invalido")
	@Size(max = 100, message = "O e-mail deve ter no maximo 100 caracteres")
    private String email;

    @Column(name = "tipo_sanguineo", length = 10)
    @Size(max = 10, message = "O tipo sanguineo deve ter no maximo 10 caracteres")
    private String tipoSanguineo;

    @Column(length = 200)
	@Size(max = 200, message = "O endereco deve ter no maximo 200 caracteres")
    private String endereco;

	@Column(name = "sexo_biologico", nullable = false, columnDefinition = "CHAR(1)")
	@NotBlank(message = "O sexo biologico e obrigatorio")
	@Size(max = 1, message = "O sexo biologico deve ter no maximo 1 caractere")
    private String sexoBiologico;

    @Column(name = "possui_convenio")
    private boolean possuiConvenio;

    @Column(name = "id_convenio")
    private Integer idConvenio;

    @Column(name = "numero_carteira_convenio", length = 30)
    @Size(max = 30, message = "O numero da carteira deve ter no maximo 30 caracteres")
    private String numeroCarteiraConvenio;

    @Column(name = "validade_carteira_convenio")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate validadeCarteiraConvenio;

    @Column(name = "nome_contato_emergencia", length = 150)
    @Size(max = 150, message = "O nome do contato deve ter no maximo 150 caracteres")
    private String nomeContatoEmergencia;

    @Column(name = "parentesco_emergencia", length = 30)
    @Size(max = 30, message = "O parentesco deve ter no maximo 30 caracteres")
    private String parentescoEmergencia;

    @Column(name = "telefone_emergencia", length = 15)
    @Size(max = 15, message = "O telefone de emergencia deve ter no maximo 15 caracteres")
    private String telefoneEmergencia;

    @Column(name = "consentimento_lgpd", nullable = false)
    private boolean consentimentoLgpd;

    @Column(name = "data_consentimento_lgpd")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataConsentimentoLgpd;
    
    public Paciente() {
    }
    
    public Paciente(String nomeCompleto, String nomeSocial,  String cpf, LocalDate dataNascimento, String telefonePrincipal, String email, String tipoSanguineo, String sexoBiologico) {
        this.nomeCompleto = nomeCompleto;
        this.nomeSocial = nomeSocial;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefonePrincipal = telefonePrincipal;
        this.email = email;
        this.tipoSanguineo = tipoSanguineo;
        this.sexoBiologico = sexoBiologico;
    }

	public String getSexoBiologico() {
		return sexoBiologico;
	}

	public void setSexoBiologico(String sexoBiologico) {
		this.sexoBiologico = sexoBiologico;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nomeCompleto;
	}

	public void setNome(String nomeCompleto) {
		this.nomeCompleto = nomeCompleto;
	}
	public String getNomeSocial() {
		return nomeSocial;
	}

	public void setNomeSocial(String nomeSocial) {
		this.nomeSocial = nomeSocial;
	}
	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getRg() {
		return rg;
	}

	public void setRg(String rg) {
		this.rg = rg;
	}

	public LocalDate getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(LocalDate dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public String getTelefone() {
		return telefonePrincipal;
	}

	public void setTelefone(String telefonePrincipal) {
		this.telefonePrincipal = telefonePrincipal;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTipoSanguineo() {
		return tipoSanguineo;
	}

	public void setTipoSanguineo(String tipoSanguineo) {
		this.tipoSanguineo = tipoSanguineo;
	}

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}

    public boolean isPossuiConvenio() {
        return possuiConvenio;
    }

    public void setPossuiConvenio(boolean possuiConvenio) {
        this.possuiConvenio = possuiConvenio;
    }

    public Integer getIdConvenio() {
        return idConvenio;
    }

    public void setIdConvenio(Integer idConvenio) {
        this.idConvenio = idConvenio;
    }

    public String getNumeroCarteiraConvenio() {
        return numeroCarteiraConvenio;
    }

    public void setNumeroCarteiraConvenio(String numeroCarteiraConvenio) {
        this.numeroCarteiraConvenio = numeroCarteiraConvenio;
    }

    public LocalDate getValidadeCarteiraConvenio() {
        return validadeCarteiraConvenio;
    }

    public void setValidadeCarteiraConvenio(LocalDate validadeCarteiraConvenio) {
        this.validadeCarteiraConvenio = validadeCarteiraConvenio;
    }

    public String getNomeContatoEmergencia() {
        return nomeContatoEmergencia;
    }

    public void setNomeContatoEmergencia(String nomeContatoEmergencia) {
        this.nomeContatoEmergencia = nomeContatoEmergencia;
    }

    public String getParentescoEmergencia() {
        return parentescoEmergencia;
    }

    public void setParentescoEmergencia(String parentescoEmergencia) {
        this.parentescoEmergencia = parentescoEmergencia;
    }

    public String getTelefoneEmergencia() {
        return telefoneEmergencia;
    }

    public void setTelefoneEmergencia(String telefoneEmergencia) {
        this.telefoneEmergencia = telefoneEmergencia;
    }

    public boolean isConsentimentoLgpd() {
        return consentimentoLgpd;
    }

    public void setConsentimentoLgpd(boolean consentimentoLgpd) {
        this.consentimentoLgpd = consentimentoLgpd;
    }

    public LocalDateTime getDataConsentimentoLgpd() {
        return dataConsentimentoLgpd;
    }

    public void setDataConsentimentoLgpd(LocalDateTime dataConsentimentoLgpd) {
        this.dataConsentimentoLgpd = dataConsentimentoLgpd;
    }
    
    
    
}
