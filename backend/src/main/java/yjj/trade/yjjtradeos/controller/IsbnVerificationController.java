package yjj.trade.yjjtradeos.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.IsbnVerification;
import yjj.trade.yjjtradeos.service.IsbnVerificationService;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * ISBN验证控制器
 */
@RestController
@RequestMapping("/isbn")
@CrossOrigin
public class IsbnVerificationController {

    @Autowired
    private IsbnVerificationService isbnVerificationService;

    /**
     * 创建ISBN验证请求
     * @param bookId 书籍ID
     * @param isbn ISBN编号
     * @return 验证记录
     */
    @PostMapping("/createVerification")
    public Result<IsbnVerification> createVerification(@RequestParam Long bookId, @RequestParam String isbn) {
        try {
            IsbnVerification verification = isbnVerificationService.createVerification(bookId, isbn);
            return Result.success(verification);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 投票验证ISBN
     * @param verificationId 验证ID
     * @param voteType 投票类型：CORRECT-正确，WRONG-错误
     * @return 更新后的验证记录
     */
    @PostMapping("/vote")
    public Result<IsbnVerification> vote(
            HttpServletRequest request,
            @RequestParam Long verificationId,
            @RequestParam String voteType) {
        try {
            // 从request中获取用户ID
            Long userId = (Long) request.getAttribute("userId");
            String userName = (String) request.getAttribute("username");

            IsbnVerification verification = isbnVerificationService.vote(verificationId, userId, userName, voteType);
            return Result.success(verification);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据书籍ID获取验证记录
     * @param bookId 书籍ID
     * @return 验证记录
     */
    @GetMapping("/getByBookId")
    public Result<Map<String, Object>> getByBookId(HttpServletRequest request, @RequestParam Long bookId) {
        try {
            IsbnVerification verification = isbnVerificationService.getByBookId(bookId);

            Map<String, Object> result = new HashMap<>();
            if (verification != null) {
                result.put("id", verification.getId());
                result.put("isbn", verification.getIsbn());
                result.put("verificationStatus", verification.getVerificationStatus());
                result.put("correctVotes", verification.getCorrectVotes());
                result.put("wrongVotes", verification.getWrongVotes());

                // 检查当前用户是否已投票
                Long userId = (Long) request.getAttribute("userId");
                if (userId != null) {
                    boolean hasVoted = isbnVerificationService.hasVoted(verification.getId(), userId);
                    result.put("hasVoted", hasVoted);
                } else {
                    result.put("hasVoted", false);
                }
            } else {
                return Result.success(null);
            }

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
