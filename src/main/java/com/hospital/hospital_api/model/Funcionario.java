package com.hospital.hospital_api.model;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.hospital.hospital_api.validation.OnCreate;

@Entity
@Table (name = "funcionario")
public class Funcionario {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_funcionario")
	private Integer idFuncionario;
	
	@Column(name = "nome_completo", nullable = false, length = 150)
	@NotBlank(message = "O nome completo e obrigatorio")
	@Size(max = 150, message = "O nome completo deve ter no maximo 150 caracteres")
	private String nomeCompleto;
	
	@Column(unique = true, nullable = false, length = 14)
	@NotBlank(message = "O CPF e obrigatorio")
	@Pattern(regexp = "^(\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})$",
			message = "O CPF deve ter 11 digitos, com ou sem formatacao")
	private String cpf;
	
	@NotBlank(message = "O e-mail e obrigatorio")
	@Email(message = "O e-mail informado e invalido")
	@Column(name = "email", nullable = false, unique = true, length = 100)
	@Size(max = 100, message = "O e-mail deve ter no maximo 100 caracteres")
	private String email;
	
	@Column(name = "telefone", nullable = false,  length = 15)
	@NotBlank(message = "O telefone e obrigatorio")
	@Size(max = 15, message = "O telefone deve ter no maximo 15 caracteres")
	private String telefone;
	
	@Column(name = "cargo", nullable = false, length = 50)
	@NotBlank(message = "O cargo e obrigatorio")
	@Size(max = 50, message = "O cargo deve ter no maximo 50 caracteres")
	private String cargo;
	
	@Column(unique = true, nullable = false, length = 20)
	@NotBlank(message = "A matricula e obrigatoria")
	@Size(max = 20, message = "A matricula deve ter no maximo 20 caracteres")
	private String matricula;
	
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@JsonAlias("senha")
	@Column(name = "senha_hash", nullable = false, length = 255)
	@Size(max = 72, message = "A senha deve ter no maximo 72 caracteres")
	@NotBlank(groups = OnCreate.class, message = "A senha e obrigatoria")
	@Size(min = 12, max = 72, groups = OnCreate.class,
			message = "A senha deve ter entre 12 e 72 caracteres")
	private String senhaHash;
	
	@Column(name = "perfil_acesso", length = 30)
	@Size(max = 30, message = "O perfil de acesso deve ter no maximo 30 caracteres")
	private String perfilAcesso;
	
	@Column(name = "status_conta", length = 15)
	@Size(max = 15, message = "O status da conta deve ter no maximo 15 caracteres")
	private String statusConta;
	
	
	public Funcionario() {
		
	}
	
	public Funcionario(Integer idFuncionario, String nomeCompleto, String cpf, String email, String telefone, String cargo,
			String matricula, String senhaHash, String perfilAcesso, String statusConta) {
		
		this.idFuncionario = idFuncionario;
		this.nomeCompleto = nomeCompleto;
		this.cpf = cpf;
		this.email = email;
		this.telefone = telefone;
		this.cargo = cargo;
		this.matricula = matricula;
		this.senhaHash = senhaHash;
		this.perfilAcesso = perfilAcesso;
		this.statusConta = statusConta;
	}

	public Integer getIdFuncionario() {
		return idFuncionario;
	}

	public void setIdFuncionario(Integer idFuncionario) {
		this.idFuncionario = idFuncionario;
	}

	public String getNomeCompleto() {
		return nomeCompleto;
	}

	public void setNomeCompleto(String nomeCompleto) {
		this.nomeCompleto = nomeCompleto;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public void setSenhaHash(String senhaHash) {
		this.senhaHash = senhaHash;
	}

	public String getPerfilAcesso() {
		return perfilAcesso;
	}

	public void setPerfilAcesso(String perfilAcesso) {
		this.perfilAcesso = perfilAcesso;
	}

	public String getStatusConta() {
		return statusConta;
	}

	public void setStatusConta(String statusConta) {
		this.statusConta = statusConta;
	}
	
}

