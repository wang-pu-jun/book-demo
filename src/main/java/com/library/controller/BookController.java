package com.library.controller;

import com.library.dto.Result;
import com.library.model.Book;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书控制层
 * 提供图书的RESTful API接口
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * 根据ID查询图书
     *
     * @param id 图书ID
     * @return 图书信息
     */
    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return Result.success(book);
    }

    /**
     * 根据ISBN查询图书
     *
     * @param isbn 图书ISBN编号
     * @return 图书信息
     */
    @GetMapping("/isbn/{isbn}")
    public Result<Book> getBookByIsbn(@PathVariable String isbn) {
        Book book = bookService.getBookByIsbn(isbn);
        return Result.success(book);
    }

    /**
     * 查询所有图书
     *
     * @return 图书列表
     */
    @GetMapping
    public Result<List<Book>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        return Result.success(books);
    }

    /**
     * 根据书名模糊查询图书
     *
     * @param title 图书标题
     * @return 符合条件的图书列表
     */
    @GetMapping("/search")
    public Result<List<Book>> searchBooksByTitle(@RequestParam String title) {
        List<Book> books = bookService.searchBooksByTitle(title);
        return Result.success(books);
    }

    /**
     * 根据作者查询图书
     *
     * @param author 作者姓名
     * @return 符合条件的图书列表
     */
    @GetMapping("/author/{author}")
    public Result<List<Book>> getBooksByAuthor(@PathVariable String author) {
        List<Book> books = bookService.getBooksByAuthor(author);
        return Result.success(books);
    }

    /**
     * 根据出版社查询图书
     *
     * @param publisher 出版社名称
     * @return 符合条件的图书列表
     */
    @GetMapping("/publisher/{publisher}")
    public Result<List<Book>> getBooksByPublisher(@PathVariable String publisher) {
        List<Book> books = bookService.getBooksByPublisher(publisher);
        return Result.success(books);
    }

    /**
     * 查询有库存的图书
     *
     * @return 有库存的图书列表
     */
    @GetMapping("/available")
    public Result<List<Book>> getAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        return Result.success(books);
    }

    /**
     * 复杂条件组合查询图书
     *
     * @param title 书名（可选，模糊匹配）
     * @param author 作者（可选，模糊匹配）
     * @param publisher 出版社（可选，模糊匹配）
     * @return 符合条件的图书列表
     */
    @GetMapping("/search/advanced")
    public Result<List<Book>> advancedSearchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String publisher) {
        List<Book> books = bookService.searchBooks(title, author, publisher);
        return Result.success(books);
    }

    /**
     * 添加图书
     *
     * @param book 图书信息
     * @return 保存后的图书信息
     */
    @PostMapping
    public Result<Book> addBook(@RequestBody Book book) {
        Book savedBook = bookService.addBook(book);
        return Result.success(savedBook);
    }

    /**
     * 更新图书信息
     *
     * @param id 图书ID
     * @param book 新的图书信息
     * @return 更新后的图书信息
     */
    @PutMapping("/{id}")
    public Result<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        Book updatedBook = bookService.updateBook(id, book);
        return Result.success(updatedBook);
    }

    /**
     * 删除图书
     *
     * @param id 图书ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success();
    }

    /**
     * 更新图书库存
     *
     * @param id 图书ID
     * @param quantity 库存变化量（正数增加，负数减少）
     * @return 更新后的图书信息
     */
    @PatchMapping("/{id}/stock")
    public Result<Book> updateStock(@PathVariable Long id, @RequestParam Integer quantity) {
        Book book = bookService.updateStock(id, quantity);
        return Result.success(book);
    }
}