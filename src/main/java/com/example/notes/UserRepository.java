package com.example.notes;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Account lookup. Parameterized, like {@link NoteRepository}. */
@Repository
public class UserRepository {

    private static final RowMapper<AppUser> MAPPER = (rs, rowNum) -> new AppUser(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("password_hash"));

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AppUser> findByUsername(String username) {
        return jdbc.query(
                "SELECT id, username, password_hash FROM users WHERE username = ?",
                MAPPER, username).stream().findFirst();
    }

    public void create(String username, String passwordHash) {
        jdbc.update("INSERT INTO users (username, password_hash) VALUES (?, ?)",
                username, passwordHash);
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        return n == null ? 0 : n;
    }
}
