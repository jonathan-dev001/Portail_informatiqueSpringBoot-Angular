package com.prithvi.demo.repository;

import com.prithvi.demo.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByProjectId(Long projectId);

    Submission findByProjectIdAndStudentId(Long projectId, Long studentId);

    List<Submission> findByIsGoodSubmissionTrueAndVideoLinkIsNotNullOrderBySubmissionDateDesc();

}
