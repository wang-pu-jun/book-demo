package com.library.controller;

import com.library.dto.Result;
import com.library.model.User;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制层
 * 提供用户的RESTful API接口
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    @GetMapping("/username/{username}")
    public Result<User> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);
        return Result.success(user);
    }

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户信息
     */
    @GetMapping("/email/{email}")
    public Result<User> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        return Result.success(user);
    }

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    @GetMapping
    public Result<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return Result.success(users);
    }

    /**
     * 根据用户名模糊查询用户
     *
     * @param username 用户名
     * @return 符合条件的用户列表
     */
    @GetMapping("/search/username")
    public Result<List<User>> searchUsersByUsername(@RequestParam String username) {
        List<User> users = userService.searchUsersByUsername(username);
        return Result.success(users);
    }

    /**
     * 根据真实姓名模糊查询用户
     *
     * @param realName 真实姓名
     * @return 符合条件的用户列表
     */
    @GetMapping("/search/realname")
    public Result<List<User>> searchUsersByRealName(@RequestParam String realName) {
        List<User> users = userService.searchUsersByRealName(realName);
        return Result.success(users);
    }

    /**
     * 根据角色查询用户
     *
     * @param role 用户角色
     * @return 符合条件的用户列表
     */
    @GetMapping("/role/{role}")
    public Result<List<User>> getUsersByRole(@PathVariable String role) {
        List<User> users = userService.getUsersByRole(role);
        return Result.success(users);
    }

    /**
     * 根据状态查询用户
     *
     * @param status 用户状态
     * @return 符合条件的用户列表
     */
    @GetMapping("/status/{status}")
    public Result<List<User>> getUsersByStatus(@PathVariable Integer status) {
        List<User> users = userService.getUsersByStatus(status);
        return Result.success(users);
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
    @GetMapping("/search/advanced")
    public Result<List<User>> advancedSearchUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        List<User> users = userService.searchUsers(username, realName, email, role, status);
        return Result.success(users);
    }

    /**
     * 添加用户
     *
     * @param user 用户信息
     * @return 保存后的用户信息
     */
    @PostMapping
    public Result<User> addUser(@RequestBody User user) {
        User savedUser = userService.addUser(user);
        return Result.success(savedUser);
    }

    /**
     * 更新用户信息
     *
     * @param id 用户ID
     * @param user 新的用户信息
     * @return 更新后的用户信息
     */
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return Result.success(updatedUser);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 更新用户状态
     *
     * @param id 用户ID
     * @param status 新状态
     * @return 更新后的用户信息
     */
    @PatchMapping("/{id}/status")
    public Result<User> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userService.updateUserStatus(id, status);
        return Result.success(user);
    }

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    @GetMapping("/check/username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return Result.success(exists);
    }

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    @GetMapping("/check/email")
    public Result<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        return Result.success(exists);
    }

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    @GetMapping("/count/role/{role}")
    public Result<Long> countUsersByRole(@PathVariable String role) {
        long count = userService.countUsersByRole(role);
        return Result.success(count);
    }

    /**
     * 统计指定状态的用户数量
     *
     * @param status 用户状态
     * @return 用户数量
     */
    @GetMapping("/count/status/{status}")
    public Result<Long> countUsersByStatus(@PathVariable Integer status) {
        long count = userService.countUsersByStatus(status);
        return Result.success(count);
    }
}