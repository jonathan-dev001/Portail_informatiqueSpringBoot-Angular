package com.prithvi.demo.repository;

import com.prithvi.demo.model.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
    Administrator findByUsername(String username);

    boolean existsByUsernameAndActive(String username, Boolean active);
}
