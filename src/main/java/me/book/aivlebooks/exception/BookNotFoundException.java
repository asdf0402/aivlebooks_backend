package me.book.aivlebooks.exception;

import java.util.UUID;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(UUID id) {
        super("Book not found: " + id);
    }

    public BookNotFoundException(String message) {
        super(message);
    }
}