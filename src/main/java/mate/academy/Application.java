package mate.academy;

import java.math.BigDecimal;
import mate.academy.model.Book;
import mate.academy.service.BookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner(BookService bookService) {
        return args -> {
            Book book = new Book();
            book.setTitle("Effective Java");
            book.setAuthor("Joshua Bloch");
            book.setIsbn("978-0134685991");
            book.setPrice(BigDecimal.valueOf(45.00));
            book.setDescription("Best practices for Java");
            book.setCoverImage("https://example.com/effective-java.jpg");

            Book savedBook = bookService.save(book);
            System.out.println("Saved book: " + savedBook);

            System.out.println("All books in DB:");
            bookService.findAll().forEach(System.out::println);
        };
    }
}

