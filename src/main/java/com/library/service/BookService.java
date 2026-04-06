package com.library.service;

import com.library.model.Book;

import java.util.List;

/**
 * 图书服务接口
 * 定义图书的查询、添加、修改、删除等业务逻辑
 *
 * @author library
 * @since 1.0.0
 */
public interface BookService {

    /**
     * 根据ID查询图书
     *
     * @param id 图书ID
     * @return 图书信息
     */
    Book getBookById(Long id);

    /**
     * 根据ISBN查询图书
     *
     * @param isbn 图书ISBN编号
     * @return 图书信息
     */
    Book getBookByIsbn(String isbn);

    /**
     * 查询所有图书
     *
     * @return 图书列表
     */
    List<Book> getAllBooks();

    /**
     * 根据书名模糊查询图书
     *
     * @param title 图书标题
     * @return 符合条件的图书列表
     */
    List<Book> searchBooksByTitle(String title);

    /**
     * 根据作者查询图书
     *
     * @param author 作者姓名
     * @return 符合条件的图书列表
     */
    List<Book> getBooksByAuthor(String author);

    /**
     * 根据出版社查询图书
     *
     * @param publisher 出版社名称
     * @return 符合条件的图书列表
     */
    List<Book> getBooksByPublisher(String publisher);

    /**
     * 查询有库存的图书
     *
     * @return 有库存的图书列表
     */
    List<Book> getAvailableBooks();

    /**
     * 复杂条件组合查询图书
     *
     * @param title 书名（可选，模糊匹配）
     * @param author 作者（可选，模糊匹配）
     * @param publisher 出版社（可选，模糊匹配）
     * @return 符合条件的图书列表
     */
    List<Book> searchBooks(String title, String author, String publisher);

    /**
     * 添加图书
     *
     * @param book 图书信息
     * @return 保存后的图书信息
     */
    Book addBook(Book book);

    /**
     * 更新图书信息
     *
     * @param id 图书ID
     * @param book 新的图书信息
     * @return 更新后的图书信息
     */
    Book updateBook(Long id, Book book);

    /**
     * 删除图书
     *
     * @param id 图书ID
     */
    void deleteBook(Long id);

    /**
     * 更新图书库存
     *
     * @param id 图书ID
     * @param quantity 库存变化量（正数增加，负数减少）
     * @return 更新后的图书信息
     */
    Book updateStock(Long id, Integer quantity);
}