package com.prithvi.demo.repository;

import com.prithvi.demo.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    Professor findByUsername(String username);

    boolean existsByUsernameAndActive(String username, Boolean active);
    boolean existsByEmailAndActive(String email, boolean active);

}
