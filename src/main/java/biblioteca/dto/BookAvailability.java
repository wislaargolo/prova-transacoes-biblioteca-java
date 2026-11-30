package biblioteca.dto;

import biblioteca.model.Book;

public record BookAvailability(Book book, int available) {
}