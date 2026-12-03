package com.hospital.hospital_api.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "medicos")
public class Medico {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name = "id_medico")
	private Integer idMedico;
	
	@OneToOne
	@JoinColumn(name = "id_funcionario", nullable = false, unique = true)
	private Funcionario funcionario;
	
	@Column (name = "crm", nullable = false, unique = true, length = 20)
	@NotBlank(message = "O CRM e obrigatorio")
	@Size(max = 20, message = "O CRM deve ter no maximo 20 caracteres")
	private String crm;
	
	@Column (name = "especialidade_principal", nullable = false, length = 50)
	@NotBlank(message = "A especialidade principal e obrigatoria")
	@Size(max = 50, message = "A especialidade deve ter no maximo 50 caracteres")
	private String especialidadePrincipal;

	public Medico() {

	}

	public Medico(Integer idMedico, Funcionario funcionario, String crm, String especialidadePrincipal) {
		this.idMedico = idMedico;
		this.funcionario = funcionario;
		this.crm = crm;
		this.especialidadePrincipal = especialidadePrincipal;
	}

	public Integer getIdMedico() {
		return idMedico;
	}

	public void setIdMedico(Integer idMedico) {
		this.idMedico = idMedico;
	}

	public Funcionario getFuncionario() {
		return funcionario;
	}

	public void setFuncionario(Funcionario funcionario) {
		this.funcionario = funcionario;
	}

	public String getCrm() {
		return crm;
	}

	public void setCrm(String crm) {
		this.crm = crm;
	}

	public String getEspecialidadePrincipal() {
		return especialidadePrincipal;
	}

	public void setEspecialidadePrincipal(String especialidadePrincipal) {
		this.especialidadePrincipal = especialidadePrincipal;
	}
	
	
}