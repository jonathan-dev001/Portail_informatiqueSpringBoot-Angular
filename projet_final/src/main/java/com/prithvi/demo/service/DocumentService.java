package com.prithvi.demo.service;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Document;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    public Document saveDocument(Path targetLocation, MultipartFile file, Course course, Project project) throws Exception {
        Document document = new Document();
        document.setName(file.getOriginalFilename());
        document.setType(file.getContentType());
        document.setFilePath(targetLocation.toString().split("static")[1]);
        document.setCourse(course);
        document.setProject(project);
        return documentRepository.save(document);
    }

    public void deleteDocument(Long documentId) throws Exception {
        Document document = getDocument(documentId).orElseThrow(() -> new Exception("Document not found"));
        documentRepository.deleteById(documentId);
    }

    public Optional<Document> getDocument(Long documentId) {
        return documentRepository.findById(documentId);
    }

    public List<Document> findDocumentsByCourseId(Long courseId) {
        return documentRepository.findByCourse_Id(courseId);
    }
}
