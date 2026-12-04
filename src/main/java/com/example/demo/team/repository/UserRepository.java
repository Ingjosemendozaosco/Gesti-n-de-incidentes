package com.example.demo.team.repository;

import com.example.demo.team.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "teams")
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "teams")
    List<User> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "teams")
    List<User> findByActiveTrueOrderByIdAsc();

    long countByActiveTrue();

    long countByTeamsId(Long teamId);
}
