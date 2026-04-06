package com.library.service;

import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.User;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务实现类
 * 提供用户的查询、添加、修改、删除等业务逻辑实现
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /** 用户数据访问层 */
    private final UserRepository userRepository;

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     * @throws ResourceNotFoundException 当用户不存在时抛出
     */
    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在，ID: " + id));
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     * @throws ResourceNotFoundException 当用户不存在时抛出
     */
    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在，用户名: " + username));
    }

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户信息
     * @throws ResourceNotFoundException 当用户不存在时抛出
     */
    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在，邮箱: " + email));
    }

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 根据用户名模糊查询用户
     *
     * @param username 用户名
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> searchUsersByUsername(String username) {
        return userRepository.findByUsernameContaining(username);
    }

    /**
     * 根据真实姓名模糊查询用户
     *
     * @param realName 真实姓名
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> searchUsersByRealName(String realName) {
        return userRepository.findByRealNameContaining(realName);
    }

    /**
     * 根据角色查询用户
     *
     * @param role 用户角色
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    /**
     * 根据状态查询用户
     *
     * @param status 用户状态
     * @return 符合条件的用户列表
     */
    @Override
    public List<User> getUsersByStatus(Integer status) {
        return userRepository.findByStatus(status);
    }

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
    @Override
    public List<User> searchUsers(String username, String realName, String email, String role, Integer status) {
        return userRepository.searchUsers(username, realName, email, role, status);
    }

    /**
     * 添加用户
     *
     * @param user 用户信息
     * @return 保存后的用户信息
     * @throws BadRequestException 当用户名或邮箱已存在时抛出
     */
    @Override
    @Transactional
    public User addUser(User user) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BadRequestException("用户名已存在: " + user.getUsername());
        }
        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && userRepository.existsByEmail(user.getEmail())) {
            throw new BadRequestException("邮箱已被注册: " + user.getEmail());
        }
        User savedUser = userRepository.save(user);
        log.info("添加用户成功: {}", savedUser.getUsername());
        return savedUser;
    }

    /**
     * 更新用户信息
     *
     * @param id 用户ID
     * @param user 新的用户信息
     * @return 更新后的用户信息
     * @throws ResourceNotFoundException 当用户不存在时抛出
     * @throws BadRequestException 当用户名或邮箱已被其他用户使用时抛出
     */
    @Override
    @Transactional
    public User updateUser(Long id, User user) {
        // 1. 查询原有用户信息
        User existingUser = getUserById(id);

        // 2. 如果用户名被修改，检查新用户名是否已被其他用户使用
        if (!existingUser.getUsername().equals(user.getUsername()) &&
            userRepository.existsByUsername(user.getUsername())) {
            throw new BadRequestException("用户名已被其他用户使用: " + user.getUsername());
        }

        // 3. 如果邮箱被修改，检查新邮箱是否已被其他用户使用
        if (StringUtils.hasText(user.getEmail()) &&
            !user.getEmail().equals(existingUser.getEmail()) &&
            userRepository.existsByEmail(user.getEmail())) {
            throw new BadRequestException("邮箱已被其他用户使用: " + user.getEmail());
        }

        // 4. 更新用户信息
        existingUser.setUsername(user.getUsername());
        existingUser.setRealName(user.getRealName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());

        User updatedUser = userRepository.save(existingUser);
        log.info("更新用户成功: {}", updatedUser.getUsername());
        return updatedUser;
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @throws ResourceNotFoundException 当用户不存在时抛出
     */
    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("用户不存在，ID: " + id);
        }
        userRepository.deleteById(id);
        log.info("删除用户成功，ID: {}", id);
    }

    /**
     * 更新用户状态
     *
     * @param id 用户ID
     * @param status 新状态
     * @return 更新后的用户信息
     * @throws ResourceNotFoundException 当用户不存在时抛出
     */
    @Override
    @Transactional
    public User updateUserStatus(Long id, Integer status) {
        User user = getUserById(id);
        user.setStatus(status);
        User updatedUser = userRepository.save(user);
        log.info("更新用户状态成功: {} -> {}", id, status);
        return updatedUser;
    }

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    @Override
    public long countUsersByRole(String role) {
        return userRepository.countByRole(role);
    }

    /**
     * 统计指定状态的用户数量
     *
     * @param status 用户状态
     * @return 用户数量
     */
    @Override
    public long countUsersByStatus(Integer status) {
        return userRepository.countByStatus(status);
    }
}