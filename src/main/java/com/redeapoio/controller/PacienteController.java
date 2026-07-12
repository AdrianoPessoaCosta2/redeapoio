package com.redeapoio.controller;

import com.redeapoio.dto.PacienteRequest;
import com.redeapoio.exception.RecursoNaoEncontradoException;
import com.redeapoio.exception.RegraNegocioException;
import com.redeapoio.model.Paciente;
import com.redeapoio.repository.PacienteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteRepository pacienteRepository;

    public PacienteController(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @PostMapping
    public ResponseEntity<Paciente> cadastrar(@Valid @RequestBody PacienteRequest requisicao) {
        if (pacienteRepository.existsByCpf(requisicao.cpf())) {
            throw new RegraNegocioException("Já existe um paciente cadastrado com este CPF");
        }
        Paciente paciente = new Paciente();
        paciente.setNomeCompleto(requisicao.nomeCompleto());
        paciente.setCpf(requisicao.cpf());
        paciente.setDataNascimento(requisicao.dataNascimento());
        paciente.setTelefone(requisicao.telefone());
        paciente.setEndereco(requisicao.endereco());

        Paciente salvo = pacienteRepository.save(paciente);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public Paciente buscarPorId(@PathVariable Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado: " + id));
    }
}
