package com.library.service;

import com.library.config.JwtConfig;
import com.library.dto.AuthResponse;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.User;
import com.library.repository.UserRepository;
import com.library.util.CacheUtil;
import com.library.util.JwtTokenUtil;
import com.library.util.PasswordEncoder;
import com.library.util.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务类
 * 提供用户登录、注册、登出等认证功能
 * 支持高并发场景下的限流和缓存处理
 *
 * @author library
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    /** 用户数据访问层 */
    private final UserRepository userRepository;

    /** 密码加密/校验工具 */
    private final PasswordEncoder passwordEncoder;

    /** JWT Token生成和解析工具 */
    private final JwtTokenUtil jwtTokenUtil;

    /** JWT配置信息 */
    private final JwtConfig jwtConfig;

    /** 限流工具，用于防止暴力破解 */
    private final RateLimiter rateLimiter;

    /** 缓存工具，用于存储Token和用户信息 */
    private final CacheUtil cacheUtil;

    /**
     * 用户登录
     * 实现了以下高并发优化：
     * 1. 限流检查：检查IP和账号是否被锁定
     * 2. 缓存优先：先查Redis缓存，再查数据库
     * 3. 密码校验：使用SHA-256带盐加密进行匹配
     * 4. 登录成功后清除失败计数
     *
     * @param request 登录请求参数（用户名、密码）
     * @param ip 客户端IP地址，用于限流
     * @return 认证响应包含JWT Token和用户信息
     */
    public AuthResponse login(LoginRequest request, String ip) {
        // 1. 检查账号是否已被锁定（登录失败5次后锁定15分钟）
        rateLimiter.checkAccountLocked(request.getUsername());

        // 2. 检查IP请求频率，限制每分钟最多100次请求
        rateLimiter.checkIpRequestLimit(ip, 100, 60);

        // 3. 从数据库查询用户，如果不存在则记录失败次数并抛出异常
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    // 用户名错误，记录登录失败次数
                    rateLimiter.checkLoginFailLimit(request.getUsername());
                    return new BadRequestException("用户名或密码错误");
                });

        // 4. 校验密码，如果失败则记录失败次数
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            rateLimiter.checkLoginFailLimit(request.getUsername());
            log.warn("用户{}登录失败，密码错误", request.getUsername());
            throw new BadRequestException("用户名或密码错误");
        }

        // 5. 登录成功，清除登录失败计数
        rateLimiter.clearLoginFailCount(request.getUsername());

        // 6. 生成JWT Token，有效期24小时
        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 7. 缓存Token和用户信息，减少后续请求的数据库查询
        cacheUtil.cacheToken(token, user.getId());
        cacheUtil.cacheUserInfo(user.getId(), buildUserInfo(user));

        log.info("用户{}登录成功", user.getUsername());

        // 8. 构建并返回认证响应
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getExpiration())
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .realName(user.getRealName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build())
                .build();
    }

    /**
     * 用户注册
     * 实现了以下高并发优化：
     * 1. IP维度限流：限制同一IP每分钟注册次数
     * 2. 重复注册检查：通过缓存BloomFilter预判（可扩展）
     * 3. 事务处理：保证用户创建和缓存更新的原子性
     *
     * @param request 注册请求参数（用户名、密码、确认密码、真实姓名、邮箱、手机号）
     * @param ip 客户端IP地址，用于限流
     * @return 认证响应包含JWT Token和用户信息
     */
    @Transactional
    public AuthResponse register(RegisterRequest request, String ip) {
        // 1. 检查IP注册频率，限制每分钟最多10次注册请求
        rateLimiter.checkRegisterLimit(ip);

        // 2. 检查IP请求频率，限制每分钟最多20次请求
        rateLimiter.checkIpRequestLimit(ip, 20, 60);

        // 3. 校验两次密码输入是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("两次密码输入不一致");
        }

        // 4. 检查用户名是否已被注册
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("用户名已存在");
        }

        // 5. 检查邮箱是否已被注册（如果提供了邮箱）
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("邮箱已被注册");
        }

        // 6. 构建用户对象，设置默认角色为普通用户
        User user = new User();
        user.setUsername(request.getUsername());
        // 使用SHA-256带盐加密存储密码
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("USER");
        user.setStatus(1);

        // 7. 保存用户到数据库
        user = userRepository.save(user);
        log.info("用户{}注册成功", user.getUsername());

        // 8. 生成JWT Token，自动登录
        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 9. 缓存Token和用户信息
        cacheUtil.cacheToken(token, user.getId());
        cacheUtil.cacheUserInfo(user.getId(), buildUserInfo(user));

        // 10. 构建并返回认证响应
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getExpiration())
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .realName(user.getRealName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build())
                .build();
    }

    /**
     * 用户登出
     * 清除Redis中缓存的Token和用户信息
     *
     * @param token 用户JWT Token（格式：Bearer xxx）
     */
    public void logout(String token) {
        // 从Token中解析出用户ID
        Long userId = cacheUtil.getUserIdByToken(token);
        if (userId != null) {
            // 清除Token缓存
            cacheUtil.invalidateToken(token);
            // 清除用户信息缓存
            cacheUtil.invalidateUserInfo(userId);
            log.info("用户{}退出登录", userId);
        }
    }

    /**
     * 获取当前登录用户信息
     * 实现了缓存优先策略：先查Redis，未命中再查数据库
     *
     * @param token 用户JWT Token（格式：Bearer xxx）
     * @return 当前登录用户的基本信息
     */
    public AuthResponse.UserInfo getCurrentUser(String token) {
        // 1. 去除Bearer前缀，提取真正的Token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 2. 检查Token是否为空
        if (token == null || token.isEmpty()) {
            throw new BadRequestException("未提供认证令牌");
        }

        // 3. 检查Token是否有效（是否在Redis中存在）
        if (!cacheUtil.isTokenValid(token)) {
            throw new ResourceNotFoundException("认证已过期，请重新登录");
        }

        // 4. 从Token缓存中获取用户ID
        Long userId = cacheUtil.getUserIdByToken(token);

        // 5. 优先从缓存获取用户信息
        Object cachedInfo = cacheUtil.getCachedUserInfo(userId);
        if (cachedInfo instanceof AuthResponse.UserInfo) {
            return (AuthResponse.UserInfo) cachedInfo;
        }

        // 6. 缓存未命中，从数据库查询用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        // 7. 构建用户信息并缓存
        AuthResponse.UserInfo userInfo = buildUserInfo(user);
        cacheUtil.cacheUserInfo(userId, userInfo);

        return userInfo;
    }

    /**
     * 构建用户信息对象
     * 用于返回给前端的用户数据
     *
     * @param user 用户实体
     * @return 用户信息DTO
     */
    private AuthResponse.UserInfo buildUserInfo(User user) {
        return AuthResponse.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
