package com.dal;
//dal:--- Data Access Layer

import java.util.List;
import java.util.Objects;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.pojo.Book;
import com.util.HibUtil;

public class BookDAO {
	
    private final SessionFactory sf;

    public BookDAO() {
        this(HibUtil.getSessionFactory());
    }

    BookDAO(SessionFactory sf) {
        this.sf = Objects.requireNonNull(sf, "sessionFactory");
    }
	// CRUD
	// getAllBooks

	public void addBook(Book book) {
		try (Session session = sf.openSession()) {
			Transaction tx = session.beginTransaction();
			session.persist(book);
			tx.commit();
		}
	}

	public List<Book> getAllBooks() {
		try (Session session = sf.openSession()) {
			return session.createQuery("from Book", Book.class).list();
		}
	}

	public Book getBookById(int id) {
		try (Session session = sf.openSession()) {
			return session.get(Book.class, id);
		}
	}

	public void updateBook(Book book) {
		try (Session session = sf.openSession()) {
			Transaction tx = session.beginTransaction();
			session.merge(book);
			tx.commit();
		}
	}

	public void deleteBook(int id) {
		try (Session session = sf.openSession()) {
			Transaction tx = session.beginTransaction();
			Book book = session.get(Book.class, id);
			if (book != null) {
				session.remove(book);
			}
			tx.commit();
		}
	}

	public List<Book> getBookByAuthor(String author) {
		try (Session session = sf.openSession()) {
			Query<Book> query = session.createQuery("from Book bk where bk.author = :author", Book.class);
			query.setParameter("author", author);
			return query.list();
		}
	}
}


