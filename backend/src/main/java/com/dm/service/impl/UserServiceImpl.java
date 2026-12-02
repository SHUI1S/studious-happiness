package com.dm.service.impl;

import com.dm.entity.User;
import com.dm.mapper.UserMapper;
import com.dm.service.UserService;
import com.dm.util.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户Service实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new RuntimeException("用户名和密码不能为空");
        }
        User user = userMapper.selectByUsername(username.trim());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!PasswordUtils.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        return user;
    }

    @Override
    public User register(String username, String password, String nickname) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new RuntimeException("用户名和密码不能为空");
        }
        if (password.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(username.trim());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username.trim());
        // 入库前做哈希，不保存明文密码
        user.setPassword(PasswordUtils.hash(password));
        user.setNickname(nickname == null ? username.trim() : nickname);
        user.setRole(1); // 默认学生角色
        userMapper.insert(user);
        return user;
    }

    @Override
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }
}
