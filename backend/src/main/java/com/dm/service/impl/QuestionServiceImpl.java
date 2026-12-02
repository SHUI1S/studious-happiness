package com.dm.service.impl;

import com.dm.entity.Question;
import com.dm.mapper.QuestionMapper;
import com.dm.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 题目Service实现类
 */
@Service
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<Question> list(String subject, String type, String keyword) {
        return questionMapper.selectList(subject, type, keyword);
    }

    @Override
    public Question getById(Integer id) {
        return questionMapper.selectById(id);
    }

    @Override
    public void add(Question question) {
        validate(question);
        questionMapper.insert(question);
    }

    @Override
    public void update(Question question) {
        if (question.getId() == null) {
            throw new RuntimeException("题目ID不能为空");
        }
        validate(question);
        questionMapper.update(question);
    }

    @Override
    public void delete(Integer id) {
        Question exist = questionMapper.selectById(id);
        if (exist == null) {
            throw new RuntimeException("题目不存在或已被删除");
        }
        // 删除前校验：被错题引用的题目不允许直接删除，避免外键约束异常透出到前端
        int refs = questionMapper.countWrongReferences(id);
        if (refs > 0) {
            throw new RuntimeException("该题目已被 " + refs + " 条错题引用，不能删除；请先在错题本移除相关记录");
        }
        questionMapper.deleteById(id);
    }

    @Override
    public List<String> getAllSubjects() {
        return questionMapper.selectAllSubjects();
    }

    /**
     * 题目必填字段校验
     */
    private void validate(Question question) {
        if (isBlank(question.getSubject())) {
            throw new RuntimeException("学科不能为空");
        }
        if (isBlank(question.getContent())) {
            throw new RuntimeException("题目内容不能为空");
        }
        if (isBlank(question.getAnswer())) {
            throw new RuntimeException("正确答案不能为空");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
