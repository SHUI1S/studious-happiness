package com.dm.service.impl;

import com.dm.entity.WrongQuestion;
import com.dm.mapper.WrongQuestionMapper;
import com.dm.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 错题Service实现类
 */
@Service
public class WrongQuestionServiceImpl implements WrongQuestionService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;

    @Override
    public List<WrongQuestion> list(Integer userId, String subject, Integer mastered) {
        return wrongQuestionMapper.selectList(userId, subject, mastered);
    }

    @Override
    public WrongQuestion getById(Integer id, Integer currentUserId) {
        WrongQuestion wrong = mustOwn(id, currentUserId);
        return wrong;
    }

    @Override
    public void add(WrongQuestion wrongQuestion) {
        // 基础非空校验
        if (wrongQuestion.getUserId() == null) {
            throw new RuntimeException("登录状态异常，请重新登录");
        }
        if (wrongQuestion.getQuestionId() == null) {
            throw new RuntimeException("题目不能为空");
        }
        // 业务规则：同一道题在同一用户错题本中只能记录一次，禁止重复加入
        int count = wrongQuestionMapper.countByUserAndQuestion(
                wrongQuestion.getUserId(), wrongQuestion.getQuestionId());
        if (count > 0) {
            throw new RuntimeException("该题目已在错题本中，请勿重复添加");
        }
        // 默认标记为未掌握
        if (wrongQuestion.getMastered() == null) {
            wrongQuestion.setMastered(0);
        }
        wrongQuestionMapper.insert(wrongQuestion);
    }

    @Override
    public void update(WrongQuestion wrongQuestion, Integer currentUserId) {
        if (wrongQuestion.getId() == null) {
            throw new RuntimeException("错题记录不能为空");
        }
        // 校验该错题归属当前登录用户，防止遍历ID修改他人错题
        mustOwn(wrongQuestion.getId(), currentUserId);
        wrongQuestionMapper.update(wrongQuestion);
    }

    @Override
    public void delete(Integer id, Integer currentUserId) {
        // 校验该错题归属当前登录用户，防止遍历ID删除他人错题
        mustOwn(id, currentUserId);
        wrongQuestionMapper.deleteById(id);
    }

    /**
     * 按ID取错题并校验归属；记录不存在或不属于当前用户均抛出异常。
     */
    private WrongQuestion mustOwn(Integer id, Integer currentUserId) {
        if (id == null) {
            throw new RuntimeException("错题记录不能为空");
        }
        if (currentUserId == null) {
            throw new RuntimeException("登录状态异常，请重新登录");
        }
        WrongQuestion wrong = wrongQuestionMapper.selectById(id);
        if (wrong == null) {
            throw new RuntimeException("错题记录不存在");
        }
        if (!currentUserId.equals(wrong.getUserId())) {
            throw new RuntimeException("无权操作他人的错题记录");
        }
        return wrong;
    }
}
