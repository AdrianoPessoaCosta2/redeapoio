package com.redeapoio.controller;

import com.redeapoio.dto.AjudadorRequest;
import com.redeapoio.exception.RecursoNaoEncontradoException;
import com.redeapoio.exception.RegraNegocioException;
import com.redeapoio.model.Ajudador;
import com.redeapoio.repository.AjudadorRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ajudadores")
public class AjudadorController {

    private final AjudadorRepository ajudadorRepository;

    public AjudadorController(AjudadorRepository ajudadorRepository) {
        this.ajudadorRepository = ajudadorRepository;
    }

    @PostMapping
    public ResponseEntity<Ajudador> cadastrar(@Valid @RequestBody AjudadorRequest requisicao) {
        if (ajudadorRepository.existsByCpf(requisicao.cpf())) {
            throw new RegraNegocioException("Já existe um ajudador cadastrado com este CPF");
        }
        Ajudador ajudador = new Ajudador();
        ajudador.setNomeCompleto(requisicao.nomeCompleto());
        ajudador.setCpf(requisicao.cpf());
        ajudador.setDataNascimento(requisicao.dataNascimento());
        ajudador.setTelefone(requisicao.telefone());
        ajudador.setEndereco(requisicao.endereco());
        ajudador.setDisponibilidade(requisicao.disponibilidade());

        Ajudador salvo = ajudadorRepository.save(ajudador);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public List<Ajudador> listar() {
        return ajudadorRepository.findAll();
    }

    @GetMapping("/{id}")
    public Ajudador buscarPorId(@PathVariable Long id) {
        return ajudadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ajudador não encontrado: " + id));
    }
}
