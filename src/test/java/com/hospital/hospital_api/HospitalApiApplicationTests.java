package com.hospital.hospital_api;

import com.hospital.hospital_api.model.Funcionario;
import com.hospital.hospital_api.model.Medico;
import com.hospital.hospital_api.model.Paciente;
import com.hospital.hospital_api.model.Convenio;
import com.hospital.hospital_api.model.Auditoria;
import com.hospital.hospital_api.model.Agendamento;
import com.hospital.hospital_api.model.Atendimento;
import com.hospital.hospital_api.model.Prontuario;
import com.hospital.hospital_api.repository.AgendamentoRepository;
import com.hospital.hospital_api.repository.AtendimentoRepository;
import com.hospital.hospital_api.repository.AuditoriaRepository;
import com.hospital.hospital_api.repository.ConvenioRepository;
import com.hospital.hospital_api.repository.EnderecoRepository;
import com.hospital.hospital_api.controller.AuthController;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.repository.MedicoRepository;
import com.hospital.hospital_api.repository.PacienteRepository;
import com.hospital.hospital_api.repository.ProntuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HospitalApiApplicationTests {

	private static final AtomicInteger cpfSequencial = new AtomicInteger(1);

	@Autowired
	private PacienteRepository pacienteRepository;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private MedicoRepository medicoRepository;

	@Autowired
	private AtendimentoRepository atendimentoRepository;

	@Autowired
	private ConvenioRepository convenioRepository;

	@Autowired
	private EnderecoRepository enderecoRepository;

	@Autowired
	private AgendamentoRepository agendamentoRepository;

	@Autowired
	private ProntuarioRepository prontuarioRepository;

	@Autowired
	private AuditoriaRepository auditoriaRepository;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void limparBanco() {
		cpfSequencial.set(1);
		auditoriaRepository.deleteAll();
		prontuarioRepository.deleteAll();
		agendamentoRepository.deleteAll();
		atendimentoRepository.deleteAll();
		enderecoRepository.deleteAll();
		convenioRepository.deleteAll();
		medicoRepository.deleteAll();
		funcionarioRepository.deleteAll();
		pacienteRepository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void persistsEntitiesUsingMappedTablesAndColumns() {
		Paciente paciente = new Paciente(
				"Maria Silva", null, "12345678901", LocalDate.of(1990, 1, 1),
				"11999999999", "maria@example.com", "O+", "F");
		pacienteRepository.saveAndFlush(paciente);

		Funcionario funcionario = new Funcionario(
				null, "Joao Souza", "98765432100", "joao@example.com", "11888888888",
				"Medico", "MAT-001", "hash", "MEDICO", "ATIVO");
		funcionarioRepository.saveAndFlush(funcionario);

		Medico medico = new Medico(null, funcionario, "CRM-123", "Cardiologia");
		medicoRepository.saveAndFlush(medico);

		org.junit.jupiter.api.Assertions.assertTrue(pacienteRepository.findById(paciente.getId()).isPresent());
		org.junit.jupiter.api.Assertions.assertTrue(funcionarioRepository.findById(funcionario.getIdFuncionario()).isPresent());
		org.junit.jupiter.api.Assertions.assertTrue(medicoRepository.findById(medico.getIdMedico()).isPresent());
	}

	@Test
	void supportsPatientCrudEndpoints() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-001", "ADMIN");
		Paciente paciente = new Paciente(
				"Ana Lima", null, "12345678902", LocalDate.of(1992, 2, 2),
				"11999999998", "ana@example.com", "A+", "F");
		MvcResult created = mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(paciente)))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andReturn();
		Long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

		Paciente atualizado = new Paciente(
				"Ana Lima Atualizada", null, "12345678902", LocalDate.of(1992, 2, 2),
				"11999999998", "ana@example.com", "A+", "F");
		mockMvc.perform(MockMvcRequestBuilders.put("/api/pacientes/{id}", id)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(atualizado)))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.nome")
						.value("Ana Lima Atualizada"));

		mockMvc.perform(MockMvcRequestBuilders.delete("/api/pacientes/{id}", id)
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isNoContent());
	}

	@Test
	void auditsSuccessfulPatientMutationsWithActorAndRecordMetadata() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-AUDIT-PATIENT", "ADMIN");
		Funcionario actor = funcionarioRepository.findByMatricula("ADMIN-AUDIT-PATIENT").orElseThrow();

		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Paciente Auditoria\",\"cpf\":\"12345678915\","
								+ "\"dataNascimento\":\"1990-01-01\",\"telefone\":\"11999999991\","
								+ "\"sexoBiologico\":\"F\"}"))
				.andExpect(MockMvcResultMatchers.status().isCreated());

		Paciente paciente = pacienteRepository.findAll().get(0);
		Paciente atualizado = new Paciente(
				"Paciente Auditoria Atualizado", null, paciente.getCpf(), paciente.getDataNascimento(),
				paciente.getTelefone(), null, null, "F");
		mockMvc.perform(MockMvcRequestBuilders.put("/api/pacientes/{id}", paciente.getId())
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(atualizado)))
				.andExpect(MockMvcResultMatchers.status().isOk());

		mockMvc.perform(MockMvcRequestBuilders.delete("/api/pacientes/{id}", paciente.getId())
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isNoContent());

		List<Auditoria> events = auditoriaRepository.findAll().stream()
				.filter(event -> "paciente".equals(event.getTabelaAfetada()))
				.toList();
		org.junit.jupiter.api.Assertions.assertEquals(3, events.size());
		org.junit.jupiter.api.Assertions.assertTrue(events.stream()
				.allMatch(event -> actor.getIdFuncionario().equals(event.getIdFuncionario())
						&& paciente.getId().equals(event.getRegistroId())
						&& event.getIpOrigem() != null
						&& event.getDataHora() != null));
		org.junit.jupiter.api.Assertions.assertTrue(events.stream()
				.anyMatch(event -> "CREATE".equals(event.getAcao())));
		org.junit.jupiter.api.Assertions.assertTrue(events.stream()
				.anyMatch(event -> "UPDATE".equals(event.getAcao())));
		org.junit.jupiter.api.Assertions.assertTrue(events.stream()
				.anyMatch(event -> "DELETE".equals(event.getAcao())));
	}

	@Test
	void physiciansOnlyAccessPatientsLinkedThroughTheirOwnCareRecords() throws Exception {
		String physicianToken = criarEAutenticarFuncionario("MEDICO-SCOPE", "MEDICO");
		Funcionario physicianEmployee = funcionarioRepository.findByMatricula("MEDICO-SCOPE").orElseThrow();
		Medico physician = medicoRepository.saveAndFlush(
				new Medico(null, physicianEmployee, "CRM-SCOPE-1", "Clinica Geral"));
		criarEAutenticarFuncionario("ADMIN-SCOPE-OTHER", "ADMIN");
		Funcionario otherEmployee = funcionarioRepository.findByMatricula("ADMIN-SCOPE-OTHER").orElseThrow();

		Paciente linkedByAttendance = pacienteRepository.saveAndFlush(new Paciente(
				"Paciente Atendimento", null, "12345678916", LocalDate.of(1990, 1, 1),
				"11999999991", null, null, "F"));
		Paciente linkedByRecord = pacienteRepository.saveAndFlush(new Paciente(
				"Paciente Prontuario", null, "12345678917", LocalDate.of(1991, 1, 1),
				"11999999992", null, null, "F"));
		Paciente unrelated = pacienteRepository.saveAndFlush(new Paciente(
				"Paciente Sem Vinculo", null, "12345678918", LocalDate.of(1992, 1, 1),
				"11999999993", null, null, "F"));

		Atendimento ownAttendance = new Atendimento();
		ownAttendance.setIdPaciente(linkedByAttendance.getId());
		ownAttendance.setIdFuncionario(physicianEmployee.getIdFuncionario());
		ownAttendance = atendimentoRepository.saveAndFlush(ownAttendance);
		Atendimento otherAttendance = new Atendimento();
		otherAttendance.setIdPaciente(linkedByRecord.getId());
		otherAttendance.setIdFuncionario(otherEmployee.getIdFuncionario());
		otherAttendance = atendimentoRepository.saveAndFlush(otherAttendance);

		Prontuario existingRecord = new Prontuario();
		existingRecord.setIdProntuario(801L);
		existingRecord.setIdAtendimento(otherAttendance.getIdAtendimento());
		existingRecord.setIdPaciente(linkedByRecord.getId());
		existingRecord.setIdMedico(physician.getIdMedico());
		prontuarioRepository.saveAndFlush(existingRecord);

		MvcResult patientList = mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes")
						.header("Authorization", "Bearer " + physicianToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andReturn();
		var patientsJson = objectMapper.readTree(patientList.getResponse().getContentAsString());
		org.junit.jupiter.api.Assertions.assertEquals(2, patientsJson.size());

		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes/{id}", linkedByAttendance.getId())
						.header("Authorization", "Bearer " + physicianToken))
				.andExpect(MockMvcResultMatchers.status().isOk());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes/{id}", unrelated.getId())
						.header("Authorization", "Bearer " + physicianToken))
				.andExpect(MockMvcResultMatchers.status().isNotFound());

		MvcResult recordList = mockMvc.perform(MockMvcRequestBuilders.get("/api/prontuarios")
						.header("Authorization", "Bearer " + physicianToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andReturn();
		org.junit.jupiter.api.Assertions.assertEquals(
				1, objectMapper.readTree(recordList.getResponse().getContentAsString()).size());

		MvcResult attendanceList = mockMvc.perform(MockMvcRequestBuilders.get("/api/atendimentos")
						.header("Authorization", "Bearer " + physicianToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andReturn();
		org.junit.jupiter.api.Assertions.assertEquals(
				1, objectMapper.readTree(attendanceList.getResponse().getContentAsString()).size());

		String newRecord = "{\"idProntuario\":802,\"idAtendimento\":" + ownAttendance.getIdAtendimento()
				+ ",\"idPaciente\":" + linkedByAttendance.getId()
				+ ",\"idMedico\":" + physician.getIdMedico()
				+ ",\"queixaPrincipal\":\"Consulta\"}";
		mockMvc.perform(MockMvcRequestBuilders.post("/api/prontuarios")
						.header("Authorization", "Bearer " + physicianToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(newRecord))
				.andExpect(MockMvcResultMatchers.status().isCreated());
	}

	@Test
	void attendantsOnlySeeDemographicsAndTheirNonClinicalAppointments() throws Exception {
		String attendantToken = criarEAutenticarFuncionario("ATENDENTE-SCOPE", "ATENDENTE");
		Funcionario attendant = funcionarioRepository.findByMatricula("ATENDENTE-SCOPE").orElseThrow();
		criarEAutenticarFuncionario("ADMIN-ATTND", "ADMIN");
		Funcionario otherEmployee = funcionarioRepository.findByMatricula("ADMIN-ATTND").orElseThrow();

		Paciente patient = new Paciente(
				"Paciente Restrito", null, "12345678919", LocalDate.of(1988, 4, 5),
				"11999999994", "paciente@example.test", "O+", "F");
		patient.setPossuiConvenio(true);
		patient.setIdConvenio(801);
		patient.setNumeroCarteiraConvenio("RESTRITA-801");
		patient.setNomeContatoEmergencia("Contato Restrito");
		patient.setParentescoEmergencia("Familiar");
		patient.setTelefoneEmergencia("11999999995");
		patient.setConsentimentoLgpd(true);
		patient.setDataConsentimentoLgpd(LocalDateTime.of(2026, 1, 1, 9, 0));
		patient = pacienteRepository.saveAndFlush(patient);

		Agendamento ownAppointment = new Agendamento();
		ownAppointment.setIdAgendamentos(901L);
		ownAppointment.setIdPaciente(patient.getId());
		ownAppointment.setIdFuncionario(attendant.getIdFuncionario());
		ownAppointment.setPressaoArterial("120/80");
		ownAppointment.setTemperatura(new BigDecimal("36.7"));
		ownAppointment.setClassificacaoRisco("BAIXO");
		ownAppointment.setStatusAtendimento("AGENDADO");
		agendamentoRepository.saveAndFlush(ownAppointment);
		Agendamento otherAppointment = new Agendamento();
		otherAppointment.setIdAgendamentos(902L);
		otherAppointment.setIdPaciente(patient.getId());
		otherAppointment.setIdFuncionario(otherEmployee.getIdFuncionario());
		otherAppointment.setStatusAtendimento("AGENDADO");
		agendamentoRepository.saveAndFlush(otherAppointment);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes")
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].nome").value("Paciente Restrito"))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].tipoSanguineo").doesNotExist())
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].possuiConvenio").doesNotExist())
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].nomeContatoEmergencia").doesNotExist())
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].consentimentoLgpd").doesNotExist());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes/{id}", patient.getId())
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.tipoSanguineo").doesNotExist());

		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + attendantToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Paciente Novo\",\"cpf\":\"12345678920\","
								+ "\"dataNascimento\":\"1990-01-01\",\"telefone\":\"11999999996\","
								+ "\"sexoBiologico\":\"F\"}"))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.possuiConvenio").doesNotExist());
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + attendantToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Paciente Bloqueado\",\"cpf\":\"12345678921\","
								+ "\"dataNascimento\":\"1990-01-01\",\"telefone\":\"11999999997\","
								+ "\"sexoBiologico\":\"F\",\"tipoSanguineo\":\"A+\"}"))
				.andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc.perform(MockMvcRequestBuilders.put("/api/pacientes/{id}", patient.getId())
						.header("Authorization", "Bearer " + attendantToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Paciente Restrito Atualizado\",\"cpf\":\"12345678919\","
								+ "\"dataNascimento\":\"1988-04-05\",\"telefone\":\"11999999994\","
								+ "\"sexoBiologico\":\"F\"}"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.tipoSanguineo").doesNotExist());
		Paciente updatedPatient = pacienteRepository.findById(patient.getId()).orElseThrow();
		org.junit.jupiter.api.Assertions.assertEquals("O+", updatedPatient.getTipoSanguineo());
		org.junit.jupiter.api.Assertions.assertTrue(updatedPatient.isPossuiConvenio());
		org.junit.jupiter.api.Assertions.assertEquals(
				"Contato Restrito", updatedPatient.getNomeContatoEmergencia());

		mockMvc.perform(MockMvcRequestBuilders.delete("/api/pacientes/{id}", patient.getId())
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/atendimentos")
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/prontuarios")
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/medicos")
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc.perform(MockMvcRequestBuilders.get("/api/agendamentos")
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].pressaoArterial").doesNotExist())
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].temperatura").doesNotExist());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/agendamentos/{id}", otherAppointment.getIdAgendamentos())
						.header("Authorization", "Bearer " + attendantToken))
				.andExpect(MockMvcResultMatchers.status().isNotFound());
		mockMvc.perform(MockMvcRequestBuilders.put("/api/agendamentos/{id}", ownAppointment.getIdAgendamentos())
						.header("Authorization", "Bearer " + attendantToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idAgendamentos\":901,\"idPaciente\":" + patient.getId()
								+ ",\"idFuncionario\":" + attendant.getIdFuncionario()
								+ ",\"statusAtendimento\":\"CONFIRMADO\"}"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.classificacaoRisco").doesNotExist());
		Agendamento updatedAppointment = agendamentoRepository.findById(901L).orElseThrow();
		org.junit.jupiter.api.Assertions.assertEquals("120/80", updatedAppointment.getPressaoArterial());
		org.junit.jupiter.api.Assertions.assertEquals("BAIXO", updatedAppointment.getClassificacaoRisco());
		mockMvc.perform(MockMvcRequestBuilders.post("/api/agendamentos")
						.header("Authorization", "Bearer " + attendantToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idAgendamentos\":903,\"idPaciente\":" + patient.getId()
								+ ",\"idFuncionario\":" + attendant.getIdFuncionario()
								+ ",\"temperatura\":36.5}"))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
	}

	@Test
	void persistsPatientInsuranceEmergencyAndConsentFields() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-PATIENT-FIELDS", "ADMIN");
		Convenio convenio = new Convenio();
		convenio.setIdConvenio(801);
		convenio.setNomeConvenio("Convenio de Teste");
		convenioRepository.saveAndFlush(convenio);

		Paciente paciente = new Paciente(
				"Paciente Completo", null, "12345678910", LocalDate.of(1990, 1, 1),
				"11999999991", "paciente.completo@example.com", "O+", "F");
		paciente.setPossuiConvenio(true);
		paciente.setIdConvenio(801);
		paciente.setNumeroCarteiraConvenio("CARTEIRA-801");
		paciente.setValidadeCarteiraConvenio(LocalDate.of(2027, 12, 31));
		paciente.setNomeContatoEmergencia("Contato de Teste");
		paciente.setParentescoEmergencia("Familiar");
		paciente.setTelefoneEmergencia("11999999992");
		paciente.setConsentimentoLgpd(true);
		paciente.setDataConsentimentoLgpd(LocalDateTime.of(2026, 1, 2, 10, 30));

		MvcResult created = mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(paciente)))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.possuiConvenio").value(true))
				.andExpect(MockMvcResultMatchers.jsonPath("$.idConvenio").value(801))
				.andExpect(MockMvcResultMatchers.jsonPath("$.numeroCarteiraConvenio").value("CARTEIRA-801"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.nomeContatoEmergencia").value("Contato de Teste"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.consentimentoLgpd").value(true))
				.andReturn();
		Long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

		Paciente atualizado = new Paciente(
				"Paciente Completo Atualizado", null, "12345678910", LocalDate.of(1990, 1, 1),
				"11999999991", "paciente.completo@example.com", "O+", "F");
		atualizado.setPossuiConvenio(true);
		atualizado.setIdConvenio(801);
		atualizado.setNumeroCarteiraConvenio("CARTEIRA-801-ATUALIZADA");
		atualizado.setValidadeCarteiraConvenio(LocalDate.of(2028, 12, 31));
		atualizado.setNomeContatoEmergencia("Contato Atualizado");
		atualizado.setParentescoEmergencia("Responsavel");
		atualizado.setTelefoneEmergencia("11999999993");
		atualizado.setConsentimentoLgpd(true);
		atualizado.setDataConsentimentoLgpd(LocalDateTime.of(2026, 2, 3, 11, 45));

		mockMvc.perform(MockMvcRequestBuilders.put("/api/pacientes/{id}", id)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(atualizado)))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.numeroCarteiraConvenio")
						.value("CARTEIRA-801-ATUALIZADA"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.telefoneEmergencia").value("11999999993"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.dataConsentimentoLgpd")
						.value("2026-02-03T11:45:00"));
	}

	@Test
	void rejectsInconsistentPatientInsuranceEmergencyAndConsentFields() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-PATIENT-RULES", "ADMIN");

		Paciente semConvenioValido = new Paciente(
				"Paciente Invalido", null, "12345678911", LocalDate.of(1990, 1, 1),
				"11999999991", null, null, "F");
		semConvenioValido.setPossuiConvenio(true);
		semConvenioValido.setIdConvenio(999);
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(semConvenioValido)))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].field").value("idConvenio"));

		Paciente contatoParcial = new Paciente(
				"Paciente Invalido", null, "12345678912", LocalDate.of(1990, 1, 1),
				"11999999991", null, null, "F");
		contatoParcial.setNomeContatoEmergencia("Contato");
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(contatoParcial)))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors.length()").value(2));

		Paciente consentimentoSemData = new Paciente(
				"Paciente Invalido", null, "12345678913", LocalDate.of(1990, 1, 1),
				"11999999991", null, null, "F");
		consentimentoSemData.setConsentimentoLgpd(true);
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(consentimentoSemData)))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].field")
						.value("dataConsentimentoLgpd"));

		Paciente dataSemConsentimento = new Paciente(
				"Paciente Invalido", null, "12345678914", LocalDate.of(1990, 1, 1),
				"11999999991", null, null, "F");
		dataSemConsentimento.setDataConsentimentoLgpd(LocalDateTime.of(2026, 1, 2, 10, 30));
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(dataSemConsentimento)))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].field")
						.value("dataConsentimentoLgpd"));
	}

	@Test
	void rejectsInvalidPatientAndEmployeePayloads() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-002", "ADMIN");
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\" \",\"cpf\":\"123\",\"email\":\"email-invalido\"}"))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Dados enviados invalidos"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors").isArray());

		mockMvc.perform(MockMvcRequestBuilders.post("/api/funcionarios")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nomeCompleto\":\"Joao Silva\",\"cpf\":\"12345678903\","
								+ "\"telefone\":\"11999999997\",\"matricula\":\"MAT-004\"}"))
				.andExpect(MockMvcResultMatchers.status().isBadRequest())
				.andExpect(MockMvcResultMatchers.jsonPath("$.errors").isArray());
	}

	@Test
	void reportsDuplicatePatientCpfAsConflict() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-003", "ADMIN");
		String corpo = "{\"nome\":\"Joana Lima\",\"cpf\":\"12345678904\","
				+ "\"dataNascimento\":\"1990-01-01\",\"telefone\":\"11999999992\","
				+ "\"sexoBiologico\":\"F\"}";
		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(MockMvcResultMatchers.status().isCreated());

		mockMvc.perform(MockMvcRequestBuilders.post("/api/pacientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(MockMvcResultMatchers.status().isConflict())
				.andExpect(MockMvcResultMatchers.jsonPath("$.message").exists());
	}

	@Test
	void createsDoctorUsingExistingEmployee() throws Exception {
		String token = criarEAutenticarFuncionario("ADMIN-004", "ADMIN");
		Funcionario funcionario = new Funcionario(
				null, "Carlos Souza", "98765432101", "carlos@example.com", "11888888887",
				"Medico", "MAT-002", "hash", "MEDICO", "ATIVO");
		funcionario = funcionarioRepository.saveAndFlush(funcionario);

		String corpo = "{\"funcionario\":{\"idFuncionario\":" + funcionario.getIdFuncionario()
				+ "},\"crm\":\"CRM-456\",\"especialidadePrincipal\":\"Pediatria\"}";
		MvcResult created = mockMvc.perform(MockMvcRequestBuilders.post("/api/medicos")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.crm")
						.value("CRM-456"))
				.andReturn();
		Integer id = objectMapper.readTree(created.getResponse().getContentAsString()).get("idMedico").asInt();

		Funcionario segundoFuncionario = new Funcionario(
				null, "Paula Souza", "98765432102", "paula@example.com", "11888888886",
				"Medico", "MAT-003", "hash", "MEDICO", "ATIVO");
		segundoFuncionario = funcionarioRepository.saveAndFlush(segundoFuncionario);
		String segundoCorpo = "{\"funcionario\":{\"idFuncionario\":" + segundoFuncionario.getIdFuncionario()
				+ "},\"crm\":\"CRM-789\",\"especialidadePrincipal\":\"Pediatria\"}";
		mockMvc.perform(MockMvcRequestBuilders.post("/api/medicos")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(segundoCorpo))
				.andExpect(MockMvcResultMatchers.status().isCreated());

		mockMvc.perform(MockMvcRequestBuilders.put("/api/medicos/{id}", id)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"crm\":\"CRM-456-A\",\"especialidadePrincipal\":\"Pediatria\"}"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.crm").value("CRM-456-A"));

		mockMvc.perform(MockMvcRequestBuilders.delete("/api/medicos/{id}", id)
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isNoContent());
	}

	@Test
	void bootstrapsOnlyOneAdminAndIssuesWorkingJwt() throws Exception {
		AuthController.BootstrapRequest request = new AuthController.BootstrapRequest(
				"Admin Inicial", "12345678905", "admin@example.com", "11999999995",
				"Administrador", "ADMIN-BOOT", "StrongPassword123!");

		mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/bootstrap")
						.header("X-Bootstrap-Token", "wrong-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(MockMvcResultMatchers.status().isUnauthorized());

		MvcResult created = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/bootstrap")
						.header("X-Bootstrap-Token", "test-bootstrap-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.perfilAcesso").value("ADMIN"))
				.andExpect(MockMvcResultMatchers.jsonPath("$.senhaHash").doesNotExist())
				.andReturn();

		String login = objectMapper.writeValueAsString(
				new AuthController.LoginRequest("ADMIN-BOOT", "StrongPassword123!"));
		MvcResult authenticated = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(login))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andReturn();
		String token = objectMapper.readTree(authenticated.getResponse().getContentAsString())
				.get("accessToken").asText();

		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes")
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isOk());

		mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/bootstrap")
						.header("X-Bootstrap-Token", "test-bootstrap-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(MockMvcResultMatchers.status().isConflict());
	}

	@Test
	void requiresJwtAndRestrictsEmployeeRoutesToAdmins() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes"))
				.andExpect(MockMvcResultMatchers.status().isUnauthorized());

		String token = criarEAutenticarFuncionario("MEDICO-001", "MEDICO");
		mockMvc.perform(MockMvcRequestBuilders.get("/api/pacientes")
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isOk());

		mockMvc.perform(MockMvcRequestBuilders.get("/api/funcionarios")
						.header("Authorization", "Bearer " + token))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
	}

	@Test
	void storesEmployeePasswordsAsBcryptHashes() throws Exception {
		String adminToken = criarEAutenticarFuncionario("ADMIN-005", "ADMIN");
		String employee = "{\"nomeCompleto\":\"Novo Medico\",\"cpf\":\"12345678906\","
				+ "\"email\":\"novo@example.com\",\"telefone\":\"11999999994\","
				+ "\"cargo\":\"Medico\",\"matricula\":\"MED-NEW\","
				+ "\"senha\":\"AnotherStrong123!\",\"perfilAcesso\":\"MEDICO\","
				+ "\"statusConta\":\"ATIVO\"}";
		mockMvc.perform(MockMvcRequestBuilders.post("/api/funcionarios")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(employee))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.senhaHash").doesNotExist());

		String login = objectMapper.writeValueAsString(
				new AuthController.LoginRequest("MED-NEW", "AnotherStrong123!"));
		mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(login))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	@Test
	void supportsAdditionalHospitalTablesAndProtectsClinicalRecords() throws Exception {
		String adminToken = criarEAutenticarFuncionario("ADMIN-006", "ADMIN");
		Paciente paciente = pacienteRepository.saveAndFlush(new Paciente(
				"Paciente de Teste", null, "12345678907", LocalDate.of(1990, 3, 3),
				"11999999990", "paciente@example.com", "O+", "F"));
		Funcionario funcionario = funcionarioRepository.saveAndFlush(new Funcionario(
				null, "Profissional de Teste", "98765432103", "profissional@example.com",
				"11888888880", "Medico", "MED-TEST", "hash", "MEDICO", "ATIVO"));

		MvcResult atendimentoCriado = mockMvc.perform(MockMvcRequestBuilders.post("/api/atendimentos")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idPaciente\":" + paciente.getId()
								+ ",\"idFuncionario\":" + funcionario.getIdFuncionario() + "}"))
				.andExpect(MockMvcResultMatchers.status().isCreated())
				.andExpect(MockMvcResultMatchers.jsonPath("$.dataHora").exists())
				.andReturn();
		long idAtendimento = objectMapper.readTree(atendimentoCriado.getResponse().getContentAsString())
				.get("idAtendimento").asLong();

		mockMvc.perform(MockMvcRequestBuilders.post("/api/convenios")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idConvenio\":700,\"nomeConvenio\":\"Convenio Teste\"}"))
				.andExpect(MockMvcResultMatchers.status().isCreated());
		mockMvc.perform(MockMvcRequestBuilders.post("/api/enderecos")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idEndereco\":700,\"cep\":\"01001000\",\"logradouro\":\"Rua de Teste\"}"))
				.andExpect(MockMvcResultMatchers.status().isCreated());
		mockMvc.perform(MockMvcRequestBuilders.post("/api/agendamentos")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idAgendamentos\":700,\"idPaciente\":" + paciente.getId()
								+ ",\"idFuncionario\":" + funcionario.getIdFuncionario()
								+ ",\"temperatura\":36.7}"))
				.andExpect(MockMvcResultMatchers.status().isCreated());

		Medico medico = medicoRepository.saveAndFlush(
				new Medico(null, funcionario, "CRM-TEST-700", "Clinica Geral"));
		mockMvc.perform(MockMvcRequestBuilders.post("/api/prontuarios")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idProntuario\":700,\"idAtendimento\":" + idAtendimento
								+ ",\"idPaciente\":" + paciente.getId()
								+ ",\"idMedico\":" + medico.getIdMedico()
								+ ",\"queixaPrincipal\":\"Teste\"}"))
				.andExpect(MockMvcResultMatchers.status().isCreated());

		mockMvc.perform(MockMvcRequestBuilders.get("/api/auditoria")
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(MockMvcResultMatchers.status().isOk());

		String atendenteToken = criarEAutenticarFuncionario("ATENDENTE-006", "ATENDENTE");
		mockMvc.perform(MockMvcRequestBuilders.post("/api/convenios")
						.header("Authorization", "Bearer " + atendenteToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"idConvenio\":701,\"nomeConvenio\":\"Nao autorizado\"}"))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/prontuarios")
						.header("Authorization", "Bearer " + atendenteToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/auditoria")
						.header("Authorization", "Bearer " + atendenteToken))
				.andExpect(MockMvcResultMatchers.status().isForbidden());

		String medicoToken = criarEAutenticarFuncionario("MEDICO-006", "MEDICO");
		mockMvc.perform(MockMvcRequestBuilders.get("/api/prontuarios")
						.header("Authorization", "Bearer " + medicoToken))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

	private String criarEAutenticarFuncionario(String matricula, String perfil) throws Exception {
		String senha = "TestPassword123!";
		String cpf = String.format("%011d", 90_000_000_000L + cpfSequencial.getAndIncrement());
		Funcionario funcionario = new Funcionario(
				null, "Usuario de Teste", cpf, matricula + "@example.com", "11999999993",
				"Teste", matricula, passwordEncoder.encode(senha), perfil, "ATIVO");
		funcionarioRepository.saveAndFlush(funcionario);

		String login = objectMapper.writeValueAsString(new AuthController.LoginRequest(matricula, senha));
		MvcResult authenticated = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(login))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andReturn();
		return objectMapper.readTree(authenticated.getResponse().getContentAsString())
				.get("accessToken").asText();
	}
}
