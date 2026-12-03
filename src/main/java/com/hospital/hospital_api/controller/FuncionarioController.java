package com.hospital.hospital_api.controller;
import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import com.hospital.hospital_api.exception.ApiErrorResponse;
import com.hospital.hospital_api.model.Funcionario;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import com.hospital.hospital_api.validation.OnCreate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {

    private final FuncionarioRepository funcionarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public FuncionarioController(
            FuncionarioRepository funcionarioRepository,
            PasswordEncoder passwordEncoder,
            AuditoriaService auditoriaService) {
        this.funcionarioRepository = funcionarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    // LISTAR TODOS (GET)
    @GetMapping
    public List<Funcionario> listarTodos() {
        return funcionarioRepository.findAll();
    }

    // BUSCAR POR ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscarPorId(@PathVariable Integer id) {
        return funcionarioRepository.findById(id)
                .map(paciente -> ResponseEntity.ok(paciente))
                .orElse(ResponseEntity.notFound().build());
    }

    // CADASTRAR NOVO PACIENTE (POST)
    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrar(
            @Validated({Default.class, OnCreate.class})
            @RequestBody Funcionario funcionario,
            HttpServletRequest request) {
        if (funcionario.getSenhaHash().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse(
                    "A senha nao pode exceder 72 bytes em UTF-8",
                    List.of(new ApiErrorResponse.FieldError("senha", "Use uma senha menor"))));
        }
        funcionario.setSenhaHash(passwordEncoder.encode(funcionario.getSenhaHash()));
        Funcionario novoFuncionario = funcionarioRepository.save(funcionario);
        auditoriaService.registrar("CREATE", "funcionario", novoFuncionario.getIdFuncionario().longValue(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoFuncionario);
    }
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizarFuncionario(
            @PathVariable Integer id,
            @Valid @RequestBody Funcionario funcionarioAtualizado,
            HttpServletRequest request) {
        return funcionarioRepository.findById(id)
                .map(funcionarioExistente -> {
                    funcionarioExistente.setNomeCompleto(funcionarioAtualizado.getNomeCompleto());
                    funcionarioExistente.setCpf(funcionarioAtualizado.getCpf());
                    funcionarioExistente.setEmail(funcionarioAtualizado.getEmail());
                    funcionarioExistente.setCargo(funcionarioAtualizado.getCargo());
                    funcionarioExistente.setTelefone(funcionarioAtualizado.getTelefone());
                    
                    
                    if (funcionarioAtualizado.getSenhaHash() != null
                            && !funcionarioAtualizado.getSenhaHash().isBlank()) {
                        if (funcionarioAtualizado.getSenhaHash().getBytes(StandardCharsets.UTF_8).length > 72) {
                            return ResponseEntity.badRequest().body(new ApiErrorResponse(
                                    "A senha nao pode exceder 72 bytes em UTF-8",
                                    List.of(new ApiErrorResponse.FieldError("senha", "Use uma senha menor"))));
                        }
                        funcionarioExistente.setSenhaHash(
                                passwordEncoder.encode(funcionarioAtualizado.getSenhaHash()));
                    }

                    Funcionario atualizado = funcionarioRepository.save(funcionarioExistente);
                    auditoriaService.registrar(
                            "UPDATE", "funcionario", atualizado.getIdFuncionario().longValue(), request);
                    return ResponseEntity.ok().body(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletarFuncionario(@PathVariable Integer id, HttpServletRequest request) {
        return funcionarioRepository.findById(id)
                .map(funcionario -> {
                    funcionarioRepository.delete(funcionario);
                    auditoriaService.registrar("DELETE", "funcionario", id.longValue(), request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
}