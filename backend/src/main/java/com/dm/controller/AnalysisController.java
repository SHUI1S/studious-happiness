package com.dm.controller;

import com.dm.dto.Result;
import com.dm.entity.User;
import com.dm.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 错题分析Controller
 */
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private AnalysisService analysisService;

    private Integer currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");
        return loginUser == null ? null : loginUser.getId();
    }

    /**
     * 获取错题概览
     */
    @GetMapping("/overview")
    public Result overview(HttpServletRequest request) {
        Map<String, Object> data = analysisService.getOverview(currentUserId(request));
        return Result.success(data);
    }

    /**
     * 按学科统计
     */
    @GetMapping("/bySubject")
    public Result bySubject(HttpServletRequest request) {
        return Result.success(analysisService.countBySubject(currentUserId(request)));
    }

    /**
     * 按知识点统计
     */
    @GetMapping("/byKnowledge")
    public Result byKnowledge(HttpServletRequest request) {
        return Result.success(analysisService.countByKnowledgePoint(currentUserId(request)));
    }

    /**
     * 按题型统计
     */
    @GetMapping("/byType")
    public Result byType(HttpServletRequest request) {
        return Result.success(analysisService.countByType(currentUserId(request)));
    }

    /**
     * 生成完整学习报告
     */
    @GetMapping("/report")
    public Result report(HttpServletRequest request) {
        Map<String, Object> report = analysisService.generateReport(currentUserId(request));
        return Result.success(report);
    }
}
