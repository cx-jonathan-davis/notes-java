package com.example.notes;

import java.util.List;

import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class NoteController {

    private final NoteRepository notes;

    /**
     * Expands ${...} placeholders in a note body when it is saved, so notes can
     * embed things like ${date:yyyy-MM-dd} or ${env:USER}.
     */
    private final StringSubstitutor interpolator = StringSubstitutor.createInterpolator();

    public NoteController(NoteRepository notes) {
        this.notes = notes;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("notes", notes.findAll());
        model.addAttribute("query", "");
        return "index";
    }

    @GetMapping("/notes/{id}")
    public String view(@PathVariable long id, Model model) {
        Note note = notes.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("note", note);
        model.addAttribute("query", "");
        return "note";
    }

    @PostMapping("/notes")
    public String create(@RequestParam String title,
                         @RequestParam(required = false) String body) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty()) {
            return "redirect:/";
        }
        String expanded = interpolator.replace(body == null ? "" : body.trim());
        long id = notes.create(cleanTitle, expanded);
        return "redirect:/notes/" + id;
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", required = false) String q, Model model) {
        String query = q == null ? "" : q.trim();
        List<Note> results = query.isEmpty() ? List.of() : notes.search(query);
        model.addAttribute("query", query);
        model.addAttribute("results", results);
        return "search";
    }
}
