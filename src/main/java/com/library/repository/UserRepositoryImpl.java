package com.library.repository;

import com.library.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层实现类
 * 提供用户数据库查询操作的具体实现
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {

    /** JPA实体管理器，用于创建自定义查询 */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 根据用户名模糊查询用户列表
     * 使用Criteria API构建动态查询
     *
     * @param username 用户名（支持模糊匹配）
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> findByUsernameContaining(String username) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);

        // 构建模糊查询条件：LIKE '%username%'
        Predicate likePredicate = cb.like(root.get("username"), "%" +  "%");
        query.where(likePredicate);

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        List<User> results = typedQuery.getResultList();
        log.debug("根据用户名模糊查询[{}]，返回{}条记录", username, results.size());
        return results;
    }

    /**
     * 根据真实姓名模糊查询用户列表
     *
     * @param realName 真实姓名（支持模糊匹配）
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> findByRealNameContaining(String realName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);

        Predicate likePredicate = cb.like(root.get("realName"), "%" + realName + "%");
        query.where(likePredicate);

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    /**
     * 根据角色查询用户列表
     *
     * @param role 用户角色
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> findByRole(String role) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);

        query.where(cb.equal(root.get("role"), role));

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    /**
     * 根据状态查询用户列表
     *
     * @param status 用户状态（1:正常，0:禁用）
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> findByStatus(Integer status) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);

        query.where(cb.equal(root.get("status"), status));

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    /**
     * 复杂条件组合查询
     * 支持按用户名、真实姓名、邮箱、角色、状态多条件组合查询
     * 所有条件都是可选的，只有不为空的条件才会被添加到查询中
     *
     * @param username 用户名（可选，模糊匹配）
     * @param realName 真实姓名（可选，模糊匹配）
     * @param email 邮箱（可选，精确匹配）
     * @param role 角色（可选，精确匹配）
     * @param status 状态（可选，精确匹配）
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> searchUsers(String username, String realName, String email, String role, Integer status) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);

        List<Predicate> predicates = new ArrayList<>();

        // 添加条件：用户名模糊匹配
        if (StringUtils.hasText(username)) {
            predicates.add(cb.like(root.get("username"), "%" + username + "%"));
        }

        // 添加条件：真实姓名模糊匹配
        if (StringUtils.hasText(realName)) {
            predicates.add(cb.like(root.get("realName"), "%" + realName + "%"));
        }

        // 添加条件：邮箱精确匹配
        if (StringUtils.hasText(email)) {
            predicates.add(cb.equal(root.get("email"), email));
        }

        // 添加条件：角色精确匹配
        if (StringUtils.hasText(role)) {
            predicates.add(cb.equal(root.get("role"), role));
        }

        // 添加条件：状态精确匹配
        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }

        // 将所有条件组合到查询中
        if (!predicates.isEmpty()) {
            query.where(predicates.toArray(new Predicate[0]));
        }

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        List<User> results = typedQuery.getResultList();
        log.info("复杂条件查询用户，返回{}条记录", results.size());
        return results;
    }

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    @Override
    public long countByRole(String role) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<User> root = query.from(User.class);

        query.select(cb.count(root));
        query.where(cb.equal(root.get("role"), role));

        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * 统计指定状态的用户数量
     *
     * @param status 用户状态
     * @return 用户数量
     */
    @Override
    public long countByStatus(Integer status) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<User> root = query.from(User.class);

        query.select(cb.count(root));
        query.where(cb.equal(root.get("status"), status));

        return entityManager.createQuery(query).getSingleResult();
    }
}