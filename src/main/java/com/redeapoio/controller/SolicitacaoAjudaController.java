package com.redeapoio.controller;

import com.redeapoio.dto.AceitarSolicitacaoRequest;
import com.redeapoio.dto.SolicitacaoAjudaRequest;
import com.redeapoio.exception.RecursoNaoEncontradoException;
import com.redeapoio.exception.RegraNegocioException;
import com.redeapoio.model.*;
import com.redeapoio.repository.AjudadorRepository;
import com.redeapoio.repository.PacienteRepository;
import com.redeapoio.repository.SolicitacaoAjudaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes")
public class SolicitacaoAjudaController {

    private final SolicitacaoAjudaRepository solicitacaoRepository;
    private final PacienteRepository pacienteRepository;
    private final AjudadorRepository ajudadorRepository;

    public SolicitacaoAjudaController(SolicitacaoAjudaRepository solicitacaoRepository,
                                       PacienteRepository pacienteRepository,
                                       AjudadorRepository ajudadorRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.pacienteRepository = pacienteRepository;
        this.ajudadorRepository = ajudadorRepository;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoAjuda> criar(@Valid @RequestBody SolicitacaoAjudaRequest requisicao) {
        Paciente paciente = pacienteRepository.findById(requisicao.pacienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado: " + requisicao.pacienteId()));

        SolicitacaoAjuda solicitacao = new SolicitacaoAjuda();
        solicitacao.setPaciente(paciente);
        solicitacao.setTitulo(requisicao.titulo());
        solicitacao.setDescricao(requisicao.descricao());
        solicitacao.setCategoria(requisicao.categoria());
        solicitacao.setUrgencia(requisicao.urgencia());
        solicitacao.setStatus(StatusSolicitacao.CRIADA);

        SolicitacaoAjuda salva = solicitacaoRepository.save(solicitacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @GetMapping
    public List<SolicitacaoAjuda> listar(@RequestParam(required = false) StatusSolicitacao status) {
        if (status != null) {
            return solicitacaoRepository.findByStatus(status);
        }
        return solicitacaoRepository.findAll();
    }

    @GetMapping("/{id}")
    public SolicitacaoAjuda buscarPorId(@PathVariable Long id) {
        return buscarOuFalhar(id);
    }

    @PostMapping("/{id}/aceitar")
    public SolicitacaoAjuda aceitar(@PathVariable Long id, @Valid @RequestBody AceitarSolicitacaoRequest requisicao) {
        SolicitacaoAjuda solicitacao = buscarOuFalhar(id);

        if (solicitacao.getStatus() != StatusSolicitacao.CRIADA) {
            throw new RegraNegocioException("Solicitação não está disponível para ser aceita (status atual: " + solicitacao.getStatus() + ")");
        }

        Ajudador ajudador = ajudadorRepository.findById(requisicao.ajudadorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ajudador não encontrado: " + requisicao.ajudadorId()));

        solicitacao.setAjudador(ajudador);
        solicitacao.setStatus(StatusSolicitacao.ACEITA);
        solicitacao.setAceitoEm(LocalDateTime.now());

        return solicitacaoRepository.save(solicitacao);
    }

    @PostMapping("/{id}/concluir")
    public SolicitacaoAjuda concluir(@PathVariable Long id) {
        SolicitacaoAjuda solicitacao = buscarOuFalhar(id);

        if (solicitacao.getStatus() != StatusSolicitacao.ACEITA) {
            throw new RegraNegocioException("Solicitação precisa estar ACEITA para ser concluída (status atual: " + solicitacao.getStatus() + ")");
        }

        solicitacao.setStatus(StatusSolicitacao.CONCLUIDA);
        solicitacao.setConcluidoEm(LocalDateTime.now());

        return solicitacaoRepository.save(solicitacao);
    }

    @PostMapping("/{id}/cancelar")
    public SolicitacaoAjuda cancelar(@PathVariable Long id) {
        SolicitacaoAjuda solicitacao = buscarOuFalhar(id);

        if (solicitacao.getStatus() == StatusSolicitacao.CONCLUIDA) {
            throw new RegraNegocioException("Não é possível cancelar uma solicitação já concluída");
        }

        solicitacao.setStatus(StatusSolicitacao.CANCELADA);
        return solicitacaoRepository.save(solicitacao);
    }

    private SolicitacaoAjuda buscarOuFalhar(Long id) {
        return solicitacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: " + id));
    }
}
