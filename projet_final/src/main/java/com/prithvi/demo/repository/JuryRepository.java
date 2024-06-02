package com.prithvi.demo.repository;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Jury;
import com.prithvi.demo.model.Moniteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JuryRepository extends JpaRepository<Jury, Long> {
    List<Jury> findByCours(Course cours);

}
