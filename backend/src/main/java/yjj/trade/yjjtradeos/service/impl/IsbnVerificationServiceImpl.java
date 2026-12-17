package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yjj.trade.yjjtradeos.entity.IsbnVerification;
import yjj.trade.yjjtradeos.entity.IsbnVote;
import yjj.trade.yjjtradeos.mapper.IsbnVerificationMapper;
import yjj.trade.yjjtradeos.service.IsbnVerificationService;
import yjj.trade.yjjtradeos.service.IsbnVoteService;

import java.time.LocalDateTime;

/**
 * ISBN验证服务实现类
 */
@Service
public class IsbnVerificationServiceImpl extends ServiceImpl<IsbnVerificationMapper, IsbnVerification>
        implements IsbnVerificationService {

    @Autowired
    private IsbnVoteService isbnVoteService;

    /**
     * 验证所需的最小票数（当正确票数或错误票数达到3票时，确定验证结果）
     */
    private static final int MIN_VOTE_THRESHOLD = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IsbnVerification createVerification(Long bookId, String isbn) {
        // 检查是否已存在验证记录
        LambdaQueryWrapper<IsbnVerification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IsbnVerification::getBookId, bookId);
        IsbnVerification existing = this.getOne(wrapper);

        if (existing != null) {
            return existing;
        }

        // 创建新的验证记录
        IsbnVerification verification = new IsbnVerification();
        verification.setBookId(bookId);
        verification.setIsbn(isbn);
        verification.setVerificationStatus("PENDING");
        verification.setCorrectVotes(0);
        verification.setWrongVotes(0);
        verification.setCreateTime(LocalDateTime.now());
        verification.setUpdateTime(LocalDateTime.now());

        this.save(verification);
        return verification;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IsbnVerification vote(Long verificationId, Long userId, String userName, String voteType) {
        // 检查用户是否已投票
        LambdaQueryWrapper<IsbnVote> voteWrapper = new LambdaQueryWrapper<>();
        voteWrapper.eq(IsbnVote::getVerificationId, verificationId)
                   .eq(IsbnVote::getUserId, userId);
        IsbnVote existingVote = isbnVoteService.getOne(voteWrapper);

        if (existingVote != null) {
            throw new RuntimeException("您已经投过票了");
        }

        // 获取验证记录
        IsbnVerification verification = this.getById(verificationId);
        if (verification == null) {
            throw new RuntimeException("验证记录不存在");
        }

        // 检查验证状态
        if (!"PENDING".equals(verification.getVerificationStatus())) {
            throw new RuntimeException("该ISBN已完成验证");
        }

        // 记录投票
        IsbnVote vote = new IsbnVote();
        vote.setVerificationId(verificationId);
        vote.setUserId(userId);
        vote.setUserName(userName);
        vote.setVoteType(voteType);
        vote.setCreateTime(LocalDateTime.now());
        isbnVoteService.save(vote);

        // 更新票数
        if ("CORRECT".equals(voteType)) {
            verification.setCorrectVotes(verification.getCorrectVotes() + 1);
        } else if ("WRONG".equals(voteType)) {
            verification.setWrongVotes(verification.getWrongVotes() + 1);
        }
        verification.setUpdateTime(LocalDateTime.now());

        // 检查是否达到验证阈值
        if (verification.getCorrectVotes() >= MIN_VOTE_THRESHOLD) {
            verification.setVerificationStatus("VERIFIED");
        } else if (verification.getWrongVotes() >= MIN_VOTE_THRESHOLD) {
            verification.setVerificationStatus("REJECTED");
        }

        this.updateById(verification);
        return verification;
    }

    @Override
    public IsbnVerification getByBookId(Long bookId) {
        LambdaQueryWrapper<IsbnVerification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IsbnVerification::getBookId, bookId);
        return this.getOne(wrapper);
    }

    @Override
    public boolean hasVoted(Long verificationId, Long userId) {
        LambdaQueryWrapper<IsbnVote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IsbnVote::getVerificationId, verificationId)
               .eq(IsbnVote::getUserId, userId);
        return isbnVoteService.count(wrapper) > 0;
    }
}
