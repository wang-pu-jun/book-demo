package com.library.repository;

import com.library.model.User;

import java.util.List;

/**
 * 用户数据访问层自定义接口
 * 定义Spring Data JPA标准方法之外的扩展查询方法
 *
 * @author library
 * @since 1.0.0
 */
public interface UserRepositoryCustom {

    /**
     * 根据用户名模糊查询用户列表
     *
     * @param username 用户名（支持模糊匹配）
     * @return 符合条件的用户列表
     */
    List<User> findByUsernameContaining(String username);

    /**
     * 根据真实姓名模糊查询用户列表
     *
     * @param realName 真实姓名（支持模糊匹配）
     * @return 符合条件的用户列表
     */
    List<User> findByRealNameContaining(String realName);

    /**
     * 根据角色查询用户列表
     *
     * @param role 用户角色
     * @return 符合条件的用户列表
     */
    List<User> findByRole(String role);

    /**
     * 根据状态查询用户列表
     *
     * @param status 用户状态（1:正常，0:禁用）
     * @return 符合条件的用户列表
     */
    List<User> findByStatus(Integer status);

    /**
     * 复杂条件组合查询
     * 支持按用户名、真实姓名、邮箱、角色、状态多条件组合查询
     *
     * @param username 用户名（可选，模糊匹配）
     * @param realName 真实姓名（可选，模糊匹配）
     * @param email 邮箱（可选，精确匹配）
     * @param role 角色（可选，精确匹配）
     * @param status 状态（可选，精确匹配）
     * @return 符合条件的用户列表
     */
    List<User> searchUsers(String username, String realName, String email, String role, Integer status);

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    long countByRole(String role);

    /**
     * 统计指定状态的用户数量
     *
     * @param status 用户状态
     * @return 用户数量
     */
    long countByStatus(Integer status);
}