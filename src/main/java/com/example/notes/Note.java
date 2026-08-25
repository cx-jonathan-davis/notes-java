package com.example.notes;

/** A single note. */
public record Note(long id, String title, String body, String createdAt) {}
