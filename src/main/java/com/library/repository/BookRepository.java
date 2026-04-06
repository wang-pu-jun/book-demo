package com.library.repository;

import com.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 图书数据访问层
 * 提供图书的数据库查询操作
 *
 * @author library
 * @since 1.0.0
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * 根据ISBN查询图书
     *
     * @param isbn 图书ISBN编号
     * @return 图书信息
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * 检查ISBN是否已存在
     *
     * @param isbn 图书ISBN编号
     * @return 是否存在
     */
    boolean existsByIsbn(String isbn);

    /**
     * 根据书名模糊查询
     *
     * @param title 图书标题（支持模糊匹配）
     * @return 图书列表
     */
    List<Book> findByTitleContaining(String title);

    /**
     * 根据作者查询图书
     *
     * @param author 作者姓名
     * @return 图书列表
     */
    List<Book> findByAuthor(String author);

    /**
     * 根据出版社查询图书
     *
     * @param publisher 出版社名称
     * @return 图书列表
     */
    List<Book> findByPublisher(String publisher);

    /**
     * 根据库存大于零查询有库存的图书
     *
     * @return 有库存的图书列表
     */
    List<Book> findByStockGreaterThan(Integer stock);

    /**
     * 复杂条件组合查询
     * 支持按书名、作者、出版社多条件组合查询
     *
     * @param title 书名（模糊匹配，可为null）
     * @param author 作者（模糊匹配，可为null）
     * @param publisher 出版社（模糊匹配，可为null）
     * @return 符合条件的图书列表
     */
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR b.title LIKE %:title%) AND " +
           "(:author IS NULL OR b.author LIKE %:author%) AND " +
           "(:publisher IS NULL OR b.publisher LIKE %:publisher%)")
    List<Book> searchBooks(@Param("title") String title,
                           @Param("author") String author,
                           @Param("publisher") String publisher);
}