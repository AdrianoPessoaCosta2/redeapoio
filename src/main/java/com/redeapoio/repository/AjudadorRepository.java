package com.redeapoio.repository;

import com.redeapoio.model.Ajudador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AjudadorRepository extends JpaRepository<Ajudador, Long> {
    Optional<Ajudador> findByCpf(String cpf);
    boolean existsByCpf(String cpf);
}
