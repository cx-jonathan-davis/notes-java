package com.example.notes;

/** An account that can log in. Only the BCrypt hash is ever stored. */
public record AppUser(long id, String username, String passwordHash) {}
