
package com.bibliotecaonline.books.services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bibliotecaonline.books.dto.BookDTO;
import com.bibliotecaonline.books.dto.CreateBookRequest;
import com.bibliotecaonline.books.dto.UpdateStockRequest;
import com.bibliotecaonline.books.exceptions.BookNotFoundException;
import com.bibliotecaonline.books.exceptions.DuplicateIsbnException;
import com.bibliotecaonline.books.exceptions.InsufficientStockException;
import com.bibliotecaonline.books.model.Book;
import com.bibliotecaonline.books.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    private final BookRepository bookRepository;
    
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public BookDTO getBookById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));
        return convertToDTO(book);
    }
    
    public BookDTO getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ISBN: " + isbn));
        return convertToDTO(book);
    }
    
    public List<BookDTO> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> getAvailableBooks() {
        return bookRepository.findByAvailableTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> searchBooks(String query) {
        return bookRepository.searchBooks(query).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }
    
    public List<BookDTO> getFeaturedBooks() {
        return bookRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public BookDTO createBook(CreateBookRequest request) {
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new DuplicateIsbnException("Ya existe un libro con ISBN: " + request.getIsbn());
        }
        
        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategory(request.getCategory());
        book.setDescription(request.getDescription());
        book.setCover(request.getCover());
        book.setPages(request.getPages());
        book.setLanguage(request.getLanguage());
        book.setPublisher(request.getPublisher());
        book.setYear(request.getYear());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setAvailable(request.getStock() > 0);
        book.setRating(request.getRating());
        
        Book savedBook = bookRepository.save(book);
        return convertToDTO(savedBook);
    }
    
    @Transactional
    public BookDTO updateBook(Long id, CreateBookRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));
        
        // Verificar ISBN duplicado si se cambia
        if (!book.getIsbn().equals(request.getIsbn())) {
            if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
                throw new DuplicateIsbnException("Ya existe un libro con ISBN: " + request.getIsbn());
            }
        }
        
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategory(request.getCategory());
        book.setDescription(request.getDescription());
        book.setCover(request.getCover());
        book.setPages(request.getPages());
        book.setLanguage(request.getLanguage());
        book.setPublisher(request.getPublisher());
        book.setYear(request.getYear());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setRating(request.getRating());
        
        Book updatedBook = bookRepository.save(book);
        return convertToDTO(updatedBook);
    }
    
    @Transactional
    public BookDTO updateStock(Long id, UpdateStockRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));
        
        int newStock;
        switch (request.getOperation()) {
            case ADD:
                newStock = book.getStock() + request.getQuantity();
                break;
            case SUBTRACT:
                if (book.getStock() < request.getQuantity()) {
                    throw new InsufficientStockException("Stock insuficiente. Disponible: " + book.getStock());
                }
                newStock = book.getStock() - request.getQuantity();
                break;
            case SET:
                newStock = request.getQuantity();
                break;
            default:
                throw new IllegalArgumentException("Operación no válida");
        }
        
        book.setStock(newStock);
        book.setAvailable(newStock > 0);
        
        Book updatedBook = bookRepository.save(book);
        return convertToDTO(updatedBook);
    }

    @Transactional
    public BookDTO rentBook(Long id, int quantity) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad a alquilar debe ser mayor que 0");
        }

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));

        if (book.getStock() < quantity) {
            throw new InsufficientStockException("Stock insuficiente. Disponible: " + book.getStock());
        }

        int newStock = book.getStock() - quantity;
        book.setStock(newStock);
        book.setAvailable(newStock > 0);

        Book updatedBook = bookRepository.save(book);
        return convertToDTO(updatedBook);
    }

    /**
     * Devuelve libros alquilados y actualiza el stock sumando la cantidad devuelta.
     */
    @Transactional
    public BookDTO returnBook(Long id, int quantity) {
        logger.info("Intentando devolver {} unidades del libro con id {}", quantity, id);
        if (id == null) {
            logger.error("ID nulo en devolución");
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        if (quantity <= 0) {
            logger.error("Cantidad a devolver inválida: {}", quantity);
            throw new IllegalArgumentException("La cantidad a devolver debe ser mayor que 0");
        }

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));

        int oldStock = book.getStock();
        int newStock = oldStock + quantity;
        logger.info("Stock antes de devolver: {}. Stock después de devolver: {}", oldStock, newStock);
        book.setStock(newStock);
        book.setAvailable(newStock > 0);

        Book updatedBook = bookRepository.save(book);
        logger.info("Libro guardado. Nuevo stock en base de datos: {}", updatedBook.getStock());
        return convertToDTO(updatedBook);
    }
    
    @Transactional
    public void deleteBook(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException("Libro no encontrado con ID: " + id);
        }
        bookRepository.deleteById(id);
    }
    
    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setIsbn(book.getIsbn());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setDescription(book.getDescription());
        dto.setCover(book.getCover());
        dto.setPages(book.getPages());
        dto.setLanguage(book.getLanguage());
        dto.setPublisher(book.getPublisher());
        dto.setYear(book.getYear());
        dto.setPrice(book.getPrice());
        dto.setAvailable(book.getAvailable());
        dto.setStock(book.getStock());
        dto.setRating(book.getRating());
        return dto;
    }
}
