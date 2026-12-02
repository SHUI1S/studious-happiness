package com.dm.controller;

import com.dm.dto.Result;
import com.dm.entity.User;
import com.dm.entity.WrongQuestion;
import com.dm.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 错题Controller
 */
@RestController
@RequestMapping("/wrong")
public class WrongQuestionController {

    @Autowired
    private WrongQuestionService wrongQuestionService;

    /**
     * 从会话中取当前登录用户ID，不信任前端传入的 userId，避免越权访问他人错题
     */
    private Integer currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");
        return loginUser == null ? null : loginUser.getId();
    }

    /**
     * 查询当前用户错题列表
     */
    @GetMapping("/list")
    public Result list(HttpServletRequest request,
                       @RequestParam(required = false) String subject,
                       @RequestParam(required = false) Integer mastered) {
        Integer userId = currentUserId(request);
        List<WrongQuestion> list = wrongQuestionService.list(userId, subject, mastered);
        return Result.success(list);
    }

    /**
     * 根据ID查询错题详情
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        WrongQuestion wrongQuestion = wrongQuestionService.getById(id);
        return Result.success(wrongQuestion);
    }

    /**
     * 添加错题：归属当前登录用户
     */
    @PostMapping
    public Result add(HttpServletRequest request, @RequestBody WrongQuestion wrongQuestion) {
        wrongQuestion.setUserId(currentUserId(request));
        wrongQuestionService.add(wrongQuestion);
        return Result.success("添加成功", null);
    }

    /**
     * 更新错题（标记掌握）
     */
    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody WrongQuestion wrongQuestion) {
        wrongQuestion.setId(id);
        wrongQuestionService.update(wrongQuestion);
        return Result.success("更新成功", null);
    }

    /**
     * 删除错题
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        wrongQuestionService.delete(id);
        return Result.success("删除成功", null);
    }
}
