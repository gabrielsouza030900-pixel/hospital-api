package com.hospital.hospital_api.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

import com.hospital.hospital_api.exception.ApiErrorResponse;
import com.hospital.hospital_api.model.Funcionario;
import com.hospital.hospital_api.repository.FuncionarioRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import com.hospital.hospital_api.service.JwtTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final FuncionarioRepository funcionarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuditoriaService auditoriaService;
    private final String bootstrapToken;

    public AuthController(
            FuncionarioRepository funcionarioRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            AuditoriaService auditoriaService,
            @Value("${app.security.bootstrap-token:}") String bootstrapToken) {
        this.funcionarioRepository = funcionarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.auditoriaService = auditoriaService;
        this.bootstrapToken = bootstrapToken;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Optional<Funcionario> funcionario = funcionarioRepository.findByMatricula(request.matricula());
        if (funcionario.isEmpty()
                || !"ATIVO".equalsIgnoreCase(funcionario.get().getStatusConta())
                || funcionario.get().getSenhaHash() == null
                || request.senha().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(request.senha(), funcionario.get().getSenhaHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse("Matricula ou senha invalidas", List.of()));
        }

        JwtTokenService.IssuedToken token = jwtTokenService.issue(funcionario.get());
        return ResponseEntity.ok(new LoginResponse(
                "Bearer", token.value(), token.expiresInSeconds()));
    }

    @PostMapping("/bootstrap")
    @Transactional
    public ResponseEntity<?> bootstrap(
            @RequestHeader(name = "X-Bootstrap-Token", required = false) String suppliedToken,
            @Valid @RequestBody BootstrapRequest request,
            HttpServletRequest httpRequest) {
        if (bootstrapToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiErrorResponse("A inicializacao protegida nao esta habilitada", List.of()));
        }
        if (!matchesBootstrapToken(suppliedToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse("Token de inicializacao invalido", List.of()));
        }
        if (funcionarioRepository.existsByPerfilAcessoIgnoreCase("ADMIN")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiErrorResponse("O administrador inicial ja foi criado", List.of()));
        }
        if (request.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse(
                    "A senha nao pode exceder 72 bytes em UTF-8",
                    List.of(new ApiErrorResponse.FieldError("senha", "Use uma senha menor"))));
        }

        Funcionario administrador = new Funcionario();
        administrador.setNomeCompleto(request.nomeCompleto());
        administrador.setCpf(request.cpf());
        administrador.setEmail(request.email());
        administrador.setTelefone(request.telefone());
        administrador.setCargo(request.cargo());
        administrador.setMatricula(request.matricula());
        administrador.setSenhaHash(passwordEncoder.encode(request.senha()));
        administrador.setPerfilAcesso("ADMIN");
        administrador.setStatusConta("ATIVO");
        Funcionario salvo = funcionarioRepository.saveAndFlush(administrador);
        auditoriaService.registrar(
                salvo.getIdFuncionario(), "BOOTSTRAP", "funcionario",
                salvo.getIdFuncionario().longValue(), httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BootstrapResponse(salvo.getIdFuncionario(), salvo.getMatricula(), "ADMIN"));
    }

    private boolean matchesBootstrapToken(String suppliedToken) {
        return suppliedToken != null
                && MessageDigest.isEqual(
                        bootstrapToken.getBytes(StandardCharsets.UTF_8),
                        suppliedToken.getBytes(StandardCharsets.UTF_8));
    }

    public record LoginRequest(
            @NotBlank(message = "A matricula e obrigatoria")
            String matricula,
            @NotBlank(message = "A senha e obrigatoria")
            String senha) {
    }

    public record BootstrapRequest(
            @NotBlank(message = "O nome completo e obrigatorio")
            @Size(max = 150, message = "O nome completo deve ter no maximo 150 caracteres")
            String nomeCompleto,
            @NotBlank(message = "O CPF e obrigatorio")
            @Pattern(regexp = "^(\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})$",
                    message = "O CPF deve ter 11 digitos, com ou sem formatacao")
            String cpf,
            @NotBlank(message = "O e-mail e obrigatorio")
            @Email(message = "O e-mail informado e invalido")
            @Size(max = 100, message = "O e-mail deve ter no maximo 100 caracteres")
            String email,
            @NotBlank(message = "O telefone e obrigatorio")
            @Size(max = 20, message = "O telefone deve ter no maximo 20 caracteres")
            String telefone,
            @NotBlank(message = "O cargo e obrigatorio")
            @Size(max = 50, message = "O cargo deve ter no maximo 50 caracteres")
            String cargo,
            @NotBlank(message = "A matricula e obrigatoria")
            @Size(max = 20, message = "A matricula deve ter no maximo 20 caracteres")
            String matricula,
            @NotBlank(message = "A senha e obrigatoria")
            @Size(min = 12, max = 72, message = "A senha deve ter entre 12 e 72 caracteres")
            String senha) {
    }

    public record LoginResponse(String tokenType, String accessToken, long expiresInSeconds) {
    }

    public record BootstrapResponse(Integer idFuncionario, String matricula, String perfilAcesso) {
    }
}
