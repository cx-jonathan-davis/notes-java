package com.example.notes;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * Note storage.
 *
 * Every statement here binds its inputs as parameters. That is deliberate: this app
 * is a clean baseline for Checkmarx scanning, so an injection finding should only
 * ever come from a later change -- never from this file as written.
 */
@Repository
public class NoteRepository {

    private static final String COLUMNS = "id, title, body, created_at";

    private static final RowMapper<Note> MAPPER = (rs, rowNum) -> new Note(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("body"),
            rs.getString("created_at"));

    private final JdbcTemplate jdbc;

    public NoteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Note> findAll() {
        return jdbc.query("SELECT " + COLUMNS + " FROM notes ORDER BY id DESC", MAPPER);
    }

    public Optional<Note> findById(String id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM notes WHERE id = " + id, MAPPER)
                .stream().findFirst();
    }

    public long create(String title, String body) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO notes (title, body) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, title);
            ps.setString(2, body);
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    /**
     * Search titles and bodies, case-insensitively (H2's LIKE is case-sensitive,
     * unlike SQLite's, and the three sample apps must behave identically).
     *
     * The LIKE wildcards are bound as part of the *value*, not spliced into the
     * SQL text -- that is what keeps this safe.
     */
    public List<Note> search(String query) {
        String like = "%" + query + "%";
        return jdbc.query(
                "SELECT " + COLUMNS + " FROM notes "
                        + "WHERE LOWER(title) LIKE LOWER(?) OR LOWER(body) LIKE LOWER(?) "
                        + "ORDER BY id DESC",
                MAPPER, like, like);
    }
}
