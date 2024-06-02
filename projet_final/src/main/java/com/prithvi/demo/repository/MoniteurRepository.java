package com.prithvi.demo.repository;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Moniteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoniteurRepository extends JpaRepository<Moniteur, Long> {
    List<Moniteur> findByCours(Course cours);
}
