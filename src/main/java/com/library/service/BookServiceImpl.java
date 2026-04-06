package com.library.service;

import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.Book;
import com.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 图书服务实现类
 * 提供图书的查询、添加、修改、删除等业务逻辑实现
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    /** 图书数据访问层 */
    private final BookRepository bookRepository;

    /**
     * 根据ID查询图书
     *
     * @param id 图书ID
     * @return 图书信息
     * @throws ResourceNotFoundException 当图书不存在时抛出
     */
    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在，ID: " + id));
    }

    /**
     * 根据ISBN查询图书
     *
     * @param isbn 图书ISBN编号
     * @return 图书信息
     * @throws ResourceNotFoundException 当图书不存在时抛出
     */
    @Override
    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在，ISBN: " + isbn));
    }

    /**
     * 查询所有图书
     *
     * @return 图书列表
     */
    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * 根据书名模糊查询图书
     *
     * @param title 图书标题
     * @return 符合条件的图书列表
     */
    @Override
    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContaining(title);
    }

    /**
     * 根据作者查询图书
     *
     * @param author 作者姓名
     * @return 符合条件的图书列表
     */
    @Override
    public List<Book> getBooksByAuthor(String author) {
        return bookRepository.findByAuthor(author);
    }

    /**
     * 根据出版社查询图书
     *
     * @param publisher 出版社名称
     * @return 符合条件的图书列表
     */
    @Override
    public List<Book> getBooksByPublisher(String publisher) {
        return bookRepository.findByPublisher(publisher);
    }

    /**
     * 查询有库存的图书
     *
     * @return 有库存的图书列表
     */
    @Override
    public List<Book> getAvailableBooks() {
        return bookRepository.findByStockGreaterThan(0);
    }

    /**
     * 复杂条件组合查询图书
     *
     * @param title 书名（可选，模糊匹配）
     * @param author 作者（可选，模糊匹配）
     * @param publisher 出版社（可选，模糊匹配）
     * @return 符合条件的图书列表
     */
    @Override
    public List<Book> searchBooks(String title, String author, String publisher) {
        return bookRepository.searchBooks(title, author, publisher);
    }

    /**
     * 添加图书
     *
     * @param book 图书信息
     * @return 保存后的图书信息
     * @throws BadRequestException 当ISBN已存在时抛出
     */
    @Override
    @Transactional
    public Book addBook(Book book) {
        // 检查ISBN是否已存在
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new BadRequestException("ISBN已存在: " + book.getIsbn());
        }
        Book savedBook = bookRepository.save(book);
        log.info("添加图书成功: {}", savedBook.getTitle());
        return savedBook;
    }

    /**
     * 更新图书信息
     *
     * @param id 图书ID
     * @param book 新的图书信息
     * @return 更新后的图书信息
     * @throws ResourceNotFoundException 当图书不存在时抛出
     * @throws BadRequestException 当ISBN已被其他图书使用时抛出
     */
    @Override
    @Transactional
    public Book updateBook(Long id, Book book) {
        // 1. 查询原有图书信息
        Book existingBook = getBookById(id);

        // 2. 如果ISBN被修改，检查新ISBN是否已被其他图书使用
        if (!existingBook.getIsbn().equals(book.getIsbn()) &&
            bookRepository.existsByIsbn(book.getIsbn())) {
            throw new BadRequestException("ISBN已被其他图书使用: " + book.getIsbn());
        }

        // 3. 更新图书信息
        existingBook.setIsbn(book.getIsbn());
        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPublisher(book.getPublisher());
        existingBook.setPublishDate(book.getPublishDate());
        existingBook.setStock(book.getStock());

        Book updatedBook = bookRepository.save(existingBook);
        log.info("更新图书成功: {}", updatedBook.getTitle());
        return updatedBook;
    }

    /**
     * 删除图书
     *
     * @param id 图书ID
     * @throws ResourceNotFoundException 当图书不存在时抛出
     */
    @Override
    @Transactional
    public void deleteBook(Long id) {
        // 检查图书是否存在
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("图书不存在，ID: " + id);
        }
        bookRepository.deleteById(id);
        log.info("删除图书成功，ID: {}", id);
    }

    /**
     * 更新图书库存
     *
     * @param id 图书ID
     * @param quantity 库存变化量（正数增加，负数减少）
     * @return 更新后的图书信息
     * @throws ResourceNotFoundException 当图书不存在时抛出
     * @throws BadRequestException 当库存不足时抛出
     */
    @Override
    @Transactional
    public Book updateStock(Long id, Integer quantity) {
        Book book = getBookById(id);
        int newStock = book.getStock() + quantity;
        if (newStock < 0) {
            throw new BadRequestException("库存不足，当前库存: " + book.getStock());
        }
        book.setStock(newStock);
        return bookRepository.save(book);
    }
}