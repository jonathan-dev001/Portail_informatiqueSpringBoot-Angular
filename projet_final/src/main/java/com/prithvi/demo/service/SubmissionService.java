package com.prithvi.demo.service;

import com.prithvi.demo.model.Submission;
import com.prithvi.demo.repository.SubmissionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubmissionService {

    @Autowired
    private SubmissionRepository submissionRepository;

    public List<Submission> findSubmissionsByProjectId(Long partId) {
        return submissionRepository.findByProjectId(partId);
    }

    public void submitGrades(Long projectId, List<Long> studentIds, List<String> grades) {
        if (studentIds.size() != grades.size()) {
            throw new IllegalArgumentException("Mismatch between the number of students and the number of grades.");
        }
        for (int i = 0; i < studentIds.size(); i++) {
            Long studentId = studentIds.get(i);
            String gradeStr = grades.get(i);
            // Proceed only if a grade was actually provided
            if (gradeStr != null && !gradeStr.trim().isEmpty()) {
                try {
                    Float grade = Float.parseFloat(gradeStr.trim());
                    // Fetch all submissions for the given student in the specified project
                    Submission submission = submissionRepository.findByProjectIdAndStudentId(projectId,
                            studentId);
                    if (submission != null) {
                        submission.setGrade(grade);
                        submissionRepository.save(submission);
                    }
                } catch (NumberFormatException e) {
                    // Handle the case where the grade is not a valid integer
                    throw new IllegalArgumentException("Invalid grade input: " + gradeStr, e);
                }
            }
        }
    }

    @Transactional
    public void toggleGoodSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            throw new EntityNotFoundException("Submission not found");
        }
        submission.setIsGoodSubmission(!submission.getIsGoodSubmission());
        submissionRepository.save(submission);
    }

    public List<Submission> findGoodSubmissionsWithVideoLinks() {
        return submissionRepository.findByIsGoodSubmissionTrueAndVideoLinkIsNotNullOrderBySubmissionDateDesc();
    }

    public void saveSubmission(Submission submission) {
        this.submissionRepository.save(submission);
    }

    public void updateCommentaire(Long submissionId, String commentaire) {
        Optional<Submission> submissionOptional = submissionRepository.findById(submissionId);
        if (submissionOptional.isPresent()) {
            Submission submission = submissionOptional.get();
            submission.setCommentaire(commentaire);
            submissionRepository.save(submission);
        }
    }

}
