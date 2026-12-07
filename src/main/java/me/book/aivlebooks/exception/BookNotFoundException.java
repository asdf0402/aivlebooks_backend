package me.book.aivlebooks.exception;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) { super("Book not found: " + id);}
}
