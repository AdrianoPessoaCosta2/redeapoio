package com.redeapoio.repository;

import com.redeapoio.model.SolicitacaoAjuda;
import com.redeapoio.model.StatusSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitacaoAjudaRepository extends JpaRepository<SolicitacaoAjuda, Long> {
    List<SolicitacaoAjuda> findByStatus(StatusSolicitacao status);
}
