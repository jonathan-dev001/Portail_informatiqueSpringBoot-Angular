package com.prithvi.demo.model.util;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Document;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileService {

    @Autowired
    private DocumentService documentService;

    private static final String BASE_DIR = "src/main/resources/static/courses";

    public Document saveFile(MultipartFile file, String subDir, String id, Course course, Project project) throws Exception {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        String uniqueFileName = UUID.randomUUID() + "_" + fileName;
        Path projectPath = Paths.get(BASE_DIR, subDir, id);

        // Ensure the project directory exists
        if (!Files.exists(projectPath)) {
            Files.createDirectories(projectPath);
            System.out.println("Directory created: " + projectPath.toString());
        }

        try (InputStream inputStream = file.getInputStream()) {
            Path filePath = projectPath.resolve(uniqueFileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("File saved at: " + filePath.toString());
            return documentService.saveDocument(filePath, file, course, project);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
            throw new Exception("File saving failed", e);
        }
    }

    public void deleteFile(String fileName, Path projectPath, Long documentId) throws IOException {
        Path filePath = projectPath.resolve(fileName);

        try {
            Files.deleteIfExists(filePath);
            documentService.deleteDocument(documentId);
            System.out.println("File deleted at: " + filePath.toString());
        } catch (Exception e) {
            System.out.println("Error deleting file: " + e.getMessage());
            throw new IOException("File deletion failed", e);
        }
    }


}
