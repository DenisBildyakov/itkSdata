package com.example.itksdata;

import com.example.itksdata.model.Book;
import com.example.itksdata.repository.BookRepository;
import com.example.itksdata.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_shouldReturnAllBooks() {
        List<Book> expectedBooks = List.of(
                new Book(1L, "1984", "George Orwell", 1949),
                new Book(2L, "Brave New World", "Aldous Huxley", 1932)
        );
        when(bookRepository.findAll()).thenReturn(expectedBooks);

        List<Book> actualBooks = bookService.getAllBooks();

        assertThat(actualBooks).hasSize(2).isEqualTo(expectedBooks);
        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_whenBookExists_shouldReturnOptionalWithBook() {
        Book expectedBook = new Book(1L, "1984", "George Orwell", 1949);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(expectedBook));

        Optional<Book> result = bookService.getBookById(1L);

        assertThat(result).contains(expectedBook);
        verify(bookRepository).findById(1L);
    }

    @Test
    void getBookById_whenBookDoesNotExist_shouldReturnEmptyOptional() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertThat(result).isEmpty();
        verify(bookRepository).findById(99L);
    }

    @Test
    void createBook_shouldSaveAndReturnBook() {
        Book inputBook = new Book(null, "Fahrenheit 451", "Ray Bradbury", 1953);
        Book savedBook = new Book(3L, "Fahrenheit 451", "Ray Bradbury", 1953);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        Book result = bookService.createBook(inputBook);

        assertThat(result).isEqualTo(savedBook);
        // Проверяем, что сохраняется именно переданный объект (без id)
        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getTitle()).isEqualTo("Fahrenheit 451");
        assertThat(captor.getValue().getAuthor()).isEqualTo("Ray Bradbury");
        assertThat(captor.getValue().getPublicationYear()).isEqualTo(1953);
    }

    @Test
    void updateBook_whenBookExists_shouldUpdateAndReturnBook() {
        Book existingBook = new Book(1L, "1984", "George Orwell", 1949);
        Book updatedDetails = new Book(null, "Animal Farm", "George Orwell", 1945);
        Book expectedUpdated = new Book(1L, "Animal Farm", "George Orwell", 1945);

        when(bookRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.save(any(Book.class))).thenReturn(expectedUpdated);

        Book result = bookService.updateBook(1L, updatedDetails);

        assertThat(result).isEqualTo(expectedUpdated);

        // Проверяем, что перед сохранением ID был установлен
        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
        assertThat(captor.getValue().getTitle()).isEqualTo("Animal Farm");
        assertThat(captor.getValue().getAuthor()).isEqualTo("George Orwell");
        assertThat(captor.getValue().getPublicationYear()).isEqualTo(1945);

        verify(bookRepository).existsById(1L);
    }

    @Test
    void updateBook_whenBookDoesNotExist_shouldThrowException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.updateBook(99L, new Book(null, "Test", "Test", 2000)))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Book not found with id 99");

        verify(bookRepository).existsById(99L);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_whenBookExists_shouldDelete() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteBook(1L);

        verify(bookRepository).existsById(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteBook_whenBookDoesNotExist_shouldThrowException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Book not found with id 99");

        verify(bookRepository).existsById(99L);
        verify(bookRepository, never()).deleteById(anyLong());
    }
}