package com.hospital.hospital_api.controller;

import java.util.List;

import jakarta.validation.Valid;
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

import com.hospital.hospital_api.model.Endereco;
import com.hospital.hospital_api.repository.EnderecoRepository;
import com.hospital.hospital_api.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/enderecos")
public class EnderecoController {

    private final EnderecoRepository enderecoRepository;
    private final AuditoriaService auditoriaService;

    public EnderecoController(EnderecoRepository enderecoRepository, AuditoriaService auditoriaService) {
        this.enderecoRepository = enderecoRepository;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<Endereco> listarTodos() {
        return enderecoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Endereco> buscarPorId(@PathVariable Long id) {
        return enderecoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Endereco> cadastrar(
            @Valid @RequestBody Endereco dados,
            HttpServletRequest request) {
        if (dados.getIdEndereco() == null) {
            return ResponseEntity.badRequest().build();
        }
        Endereco novo = enderecoRepository.save(dados);
        auditoriaService.registrar("CREATE", "enderecos", novo.getIdEndereco(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Endereco> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Endereco dados,
            HttpServletRequest request) {
        return enderecoRepository.findById(id)
                .map(endereco -> {
                    endereco.setCep(dados.getCep());
                    endereco.setLogradouro(dados.getLogradouro());
                    endereco.setNumero(dados.getNumero());
                    endereco.setComplemento(dados.getComplemento());
                    endereco.setBairro(dados.getBairro());
                    endereco.setCidade(dados.getCidade());
                    endereco.setEstado(dados.getEstado());
                    Endereco atualizado = enderecoRepository.save(endereco);
                    auditoriaService.registrar("UPDATE", "enderecos", id, request);
                    return ResponseEntity.ok(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Long id, HttpServletRequest request) {
        return enderecoRepository.findById(id)
                .map(endereco -> {
                    enderecoRepository.delete(endereco);
                    auditoriaService.registrar("DELETE", "enderecos", id, request);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
