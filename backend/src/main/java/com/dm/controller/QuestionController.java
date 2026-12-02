package com.dm.controller;

import com.dm.dto.Result;
import com.dm.entity.Question;
import com.dm.entity.User;
import com.dm.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 题目Controller
 * 题目查询对登录用户开放；新增、修改、删除仅限管理员（role=2）。
 */
@RestController
@RequestMapping("/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * 从会话取当前登录用户
     */
    private User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    /**
     * 校验当前用户是否为管理员，否则抛出无权限异常
     */
    private void requireAdmin(HttpServletRequest request) {
        User user = currentUser(request);
        if (user == null) {
            throw new RuntimeException("登录状态异常，请重新登录");
        }
        if (user.getRole() == null || user.getRole() != 2) {
            throw new RuntimeException("无权限：仅管理员可维护题库");
        }
    }

    /**
     * 查询题目列表
     */
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String subject,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false) String keyword) {
        List<Question> list = questionService.list(subject, type, keyword);
        return Result.success(list);
    }

    /**
     * 根据ID查询题目详情
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Question question = questionService.getById(id);
        return Result.success(question);
    }

    /**
     * 新增题目（仅管理员）
     */
    @PostMapping
    public Result add(HttpServletRequest request, @RequestBody Question question) {
        requireAdmin(request);
        questionService.add(question);
        return Result.success("添加成功", null);
    }

    /**
     * 更新题目（仅管理员）
     */
    @PutMapping("/{id}")
    public Result update(HttpServletRequest request, @PathVariable Integer id,
                         @RequestBody Question question) {
        requireAdmin(request);
        question.setId(id);
        questionService.update(question);
        return Result.success("更新成功", null);
    }

    /**
     * 删除题目（仅管理员）
     */
    @DeleteMapping("/{id}")
    public Result delete(HttpServletRequest request, @PathVariable Integer id) {
        requireAdmin(request);
        questionService.delete(id);
        return Result.success("删除成功", null);
    }

    /**
     * 获取所有学科
     */
    @GetMapping("/subjects")
    public Result subjects() {
        List<String> subjects = questionService.getAllSubjects();
        return Result.success(subjects);
    }
}
