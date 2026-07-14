package com.example.itksdata;

import com.example.itksdata.controller.BookController;
import com.example.itksdata.model.Book;
import com.example.itksdata.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllBooks_shouldReturnListOfBooks() throws Exception {
        List<Book> books = List.of(
                new Book(1L, "1984", "George Orwell", 1949),
                new Book(2L, "Brave New World", "Aldous Huxley", 1932)
        );
        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("1984"))
                .andExpect(jsonPath("$[0].author").value("George Orwell"))
                .andExpect(jsonPath("$[0].publicationYear").value(1949))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Brave New World"))
                .andExpect(jsonPath("$[1].author").value("Aldous Huxley"))
                .andExpect(jsonPath("$[1].publicationYear").value(1932));
    }

    @Test
    void getBookById_whenBookExists_shouldReturnBook() throws Exception {
        Book book = new Book(1L, "1984", "George Orwell", 1949);
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("1984"))
                .andExpect(jsonPath("$.author").value("George Orwell"))
                .andExpect(jsonPath("$.publicationYear").value(1949));
    }

    @Test
    void getBookById_whenBookDoesNotExist_shouldReturnNotFound() throws Exception {
        when(bookService.getBookById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/books/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_shouldReturnCreatedBook() throws Exception {
        Book input = new Book(null, "Fahrenheit 451", "Ray Bradbury", 1953);
        Book saved = new Book(3L, "Fahrenheit 451", "Ray Bradbury", 1953);
        when(bookService.createBook(any(Book.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Fahrenheit 451"))
                .andExpect(jsonPath("$.author").value("Ray Bradbury"))
                .andExpect(jsonPath("$.publicationYear").value(1953));
    }

    @Test
    void updateBook_whenBookExists_shouldReturnUpdatedBook() throws Exception {
        Book input = new Book(null, "Animal Farm", "George Orwell", 1945);
        Book updated = new Book(1L, "Animal Farm", "George Orwell", 1945);
        when(bookService.updateBook(eq(1L), any(Book.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Animal Farm"))
                .andExpect(jsonPath("$.author").value("George Orwell"))
                .andExpect(jsonPath("$.publicationYear").value(1945));
    }

    @Test
    void updateBook_whenBookDoesNotExist_shouldReturnNotFound() throws Exception {
        Book input = new Book(null, "Animal Farm", "George Orwell", 1945);
        when(bookService.updateBook(eq(99L), any(Book.class)))
                .thenThrow(new RuntimeException("Book not found"));

        mockMvc.perform(put("/api/v1/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_whenBookExists_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteBook_whenBookDoesNotExist_shouldReturnNotFound() throws Exception {
        doThrow(new RuntimeException("Book not found")).when(bookService).deleteBook(99L);

        mockMvc.perform(delete("/api/v1/books/99"))
                .andExpect(status().isNotFound());
    }
}