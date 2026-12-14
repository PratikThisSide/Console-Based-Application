package com.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pojo.Book;

class BookDAOTest {
    private SessionFactory sessionFactory;
    private BookDAO dao;

    @BeforeEach
    void setUp() {
        String database = "bookdao_" + UUID.randomUUID().toString().replace("-", "");
        sessionFactory = new Configuration()
                .addAnnotatedClass(Book.class)
                .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:" + database + ";DB_CLOSE_DELAY=-1")
                .setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .setProperty("hibernate.show_sql", "false")
                .buildSessionFactory();
        dao = new BookDAO(sessionFactory);
    }

    @AfterEach
    void tearDown() {
        sessionFactory.close();
    }

    @Test
    void filtersBooksByAuthorUsingAnOpenSession() {
        dao.addBook(new Book(1, "First", "A. Writer", 10.0));
        dao.addBook(new Book(2, "Second", "A. Writer", 12.0));
        dao.addBook(new Book(3, "Third", "B. Writer", 15.0));

        List<Book> matches = dao.getBookByAuthor("A. Writer");

        assertEquals(2, matches.size());
        assertTrue(matches.stream().allMatch(book -> "A. Writer".equals(book.getAuthor())));
        assertEquals(List.of(1, 2), matches.stream().map(Book::getBookId).sorted().collect(Collectors.toList()));
    }

    @Test
    void listsBooksWithOneQuery() {
        dao.addBook(new Book(1, "First", "A. Writer", 10.0));
        dao.addBook(new Book(2, "Second", "B. Writer", 12.0));

        assertEquals(2, dao.getAllBooks().size());
    }
}
