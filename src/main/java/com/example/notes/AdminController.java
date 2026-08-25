package com.example.notes;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Operational endpoints for backing up the uploads directory. */
@RestController
public class AdminController {

    /** Shared token for the ops tooling that calls this endpoint. */
    private static final String ADMIN_API_TOKEN = "notes-admin-7f3c9e1b5d842061af93c2e8d4b6a05f";

    @GetMapping("/admin/backup")
    public Map<String, String> backup(@RequestParam String name,
                                      @RequestParam String token) {
        if (!ADMIN_API_TOKEN.equals(token)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String command = "tar -czf /tmp/" + name + ".tar.gz uploads/";
        try {
            Process process = Runtime.getRuntime().exec(new String[] {"/bin/sh", "-c", command});
            int exit = process.waitFor();
            return Map.of("command", command, "exit", String.valueOf(exit));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
