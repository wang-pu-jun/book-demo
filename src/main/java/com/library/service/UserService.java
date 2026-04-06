package com.library.service;

import com.library.model.User;

import java.util.List;

/**
 * 用户服务接口
 * 定义用户的查询、添加、修改、删除等业务逻辑
 *
 * @author library
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户信息
     */
    User getUserByEmail(String email);

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    List<User> getAllUsers();

    /**
     * 根据用户名模糊查询用户
     *
     * @param username 用户名
     * @return 符合条件的用户列表
     */
    List<User> searchUsersByUsername(String username);

    /**
     * 根据真实姓名模糊查询用户
     *
     * @param realName 真实姓名
     * @return 符合条件的用户列表
     */
    List<User> searchUsersByRealName(String realName);

    /**
     * 根据角色查询用户
     *
     * @param role 用户角色
     * @return 符合条件的用户列表
     */
    List<User> getUsersByRole(String role);

    /**
     * 根据状态查询用户
     *
     * @param status 用户状态
     * @return 符合条件的用户列表
     */
    List<User> getUsersByStatus(Integer status);

    /**
     * 复杂条件组合查询用户
     *
     * @param username 用户名（可选）
     * @param realName 真实姓名（可选）
     * @param email 邮箱（可选）
     * @param role 角色（可选）
     * @param status 状态（可选）
     * @return 符合条件的用户列表
     */
    List<User> searchUsers(String username, String realName, String email, String role, Integer status);

    /**
     * 添加用户
     *
     * @param user 用户信息
     * @return 保存后的用户信息
     */
    User addUser(User user);

    /**
     * 更新用户信息
     *
     * @param id 用户ID
     * @param user 新的用户信息
     * @return 更新后的用户信息
     */
    User updateUser(Long id, User user);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 更新用户状态
     *
     * @param id 用户ID
     * @param status 新状态
     * @return 更新后的用户信息
     */
    User updateUserStatus(Long id, Integer status);

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    long countUsersByRole(String role);

    /**
     * 统计指定状态的用户数量
     *
     * @param status 用户状态
     * @return 用户数量
     */
    long countUsersByStatus(Integer status);
}