package com.example.demo.team.repository;

import com.example.demo.team.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByActiveTrueOrderByNameAsc();

    List<Team> findAllByOrderByNameAsc();

    Optional<Team> findByNameIgnoreCase(String name);
}
