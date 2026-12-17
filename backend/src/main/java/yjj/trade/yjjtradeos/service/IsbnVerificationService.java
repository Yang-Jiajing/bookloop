package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.IsbnVerification;

/**
 * ISBN验证服务接口
 */
public interface IsbnVerificationService extends IService<IsbnVerification> {

    /**
     * 创建ISBN验证请求
     * @param bookId 书籍ID
     * @param isbn ISBN编号
     * @return 验证记录
     */
    IsbnVerification createVerification(Long bookId, String isbn);

    /**
     * 投票验证ISBN
     * @param verificationId 验证ID
     * @param userId 用户ID
     * @param userName 用户昵称
     * @param voteType 投票类型：CORRECT-正确，WRONG-错误
     * @return 更新后的验证记录
     */
    IsbnVerification vote(Long verificationId, Long userId, String userName, String voteType);

    /**
     * 根据书籍ID获取验证记录
     * @param bookId 书籍ID
     * @return 验证记录
     */
    IsbnVerification getByBookId(Long bookId);

    /**
     * 检查用户是否已投票
     * @param verificationId 验证ID
     * @param userId 用户ID
     * @return 是否已投票
     */
    boolean hasVoted(Long verificationId, Long userId);
}
