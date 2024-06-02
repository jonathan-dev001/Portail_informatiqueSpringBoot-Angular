package com.prithvi.demo.repository;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StageRepository extends JpaRepository<Stage, Long> {

    List<Stage> findByCoursId(Long courseId);

    List<Stage> findByCours(Course cours);

    List<Stage> findByCoursIdAndPublierTrue(Long courseId);
}
