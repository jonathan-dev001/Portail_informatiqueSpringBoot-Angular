package com.prithvi.demo.controller;

import com.prithvi.demo.model.Document;
import com.prithvi.demo.service.DocumentService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Controller
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private ResourceLoader resourceLoader;

    @GetMapping("/document/{idDocument}")
    public void getDocument(@PathVariable Long idDocument, HttpServletResponse response) {
        Optional<Document> documentOptional = documentService.getDocument(idDocument);

        if (documentOptional.isPresent()) {
            Document document = documentOptional.get();
            String filePath = document.getFilePath();
            Path path = Paths.get("src/main/resources/static", filePath).toAbsolutePath();
            System.out.println("Attempting to load file from: " + path.toString());

            if (Files.exists(path)) {
                try {
                    // Set the content type and headers for file download
                    response.setContentType(document.getType());
                    response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getName() + "\"");

                    // Copy the file to the output stream
                    Files.copy(path, response.getOutputStream());
                    response.getOutputStream().flush();
                } catch (IOException e) {
                    try {
                        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        e.printStackTrace();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            } else {
                try {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    System.out.println("File not found: " + path.toString());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Document not found");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


}
