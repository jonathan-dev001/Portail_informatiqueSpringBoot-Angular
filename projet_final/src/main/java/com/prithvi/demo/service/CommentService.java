package com.prithvi.demo.service;

import com.prithvi.demo.model.Comment;
import com.prithvi.demo.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    public List<Comment> findAllComments() {
        return commentRepository.findAll();
    }

    public Optional<Comment> findCommentById(Long id) {
        return commentRepository.findById(id);
    }

    @Transactional
    public Comment saveComment(Comment comment) {
        return commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    @Transactional
    public List<Comment> findCommentsByCourseId(Long courseId) {
        return commentRepository.findAll().stream()
                .filter(comment -> comment.getCourse() != null && comment.getCourse().getId().equals(courseId))
                .toList();
    }

    @Transactional
    public List<Comment> findCommentsByProjectId(Long projectId) {
        return commentRepository.findAll().stream()
                .filter(comment -> comment.getProject() != null && comment.getProject().getId().equals(projectId))
                .toList();
    }
}
