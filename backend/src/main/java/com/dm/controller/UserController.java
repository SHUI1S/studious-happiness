package com.dm.controller;

import com.dm.dto.Result;
import com.dm.entity.User;
import com.dm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户Controller
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 登录：校验通过后把用户信息写入 Session
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            User user = userService.login(username, password);

            // 不返回密码
            user.setPassword(null);

            // 写入登录态，供拦截器与后续接口取用
            HttpSession session = request.getSession();
            session.setAttribute("loginUser", user);

            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            String nickname = params.get("nickname");
            User user = userService.register(username, password, nickname);
            user.setPassword(null);
            return Result.success("注册成功", user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 注销：销毁当前会话
     */
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.success("已退出登录", null);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result info(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
}
