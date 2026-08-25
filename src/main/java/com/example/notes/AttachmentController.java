package com.example.notes;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Serves files from the uploads directory.
 *
 * The requested name is resolved against the uploads root and the result is
 * confirmed to still sit *inside* that root before anything is opened, so '../'
 * sequences and absolute paths both fail closed.
 */
@RestController
public class AttachmentController {

    private static final String PREFIX = "/attachments/";

    private final Path root;

    public AttachmentController(@Value("${notes.uploads-dir:uploads}") String uploadsDir) {
        this.root = Paths.get(uploadsDir).toAbsolutePath().normalize();
    }

    @GetMapping("/attachments/**")
    public ResponseEntity<byte[]> serve(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (!uri.startsWith(PREFIX)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String name = URLDecoder.decode(uri.substring(PREFIX.length()), StandardCharsets.UTF_8);

        Path target = root.resolve(name).normalize();
        if (!target.startsWith(root) || !Files.isRegularFile(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        try {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(Files.readAllBytes(target));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
