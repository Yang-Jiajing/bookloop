package yjj.trade.yjjtradeos.service;
import yjj.trade.yjjtradeos.entity.BookIsbn;
import yjj.trade.yjjtradeos.entity.BookIsbnSubmission;

/**
 * ISBN 书籍信息服务接口
 */
public interface BookIsbnService {

    /**
     * 保存或更新ISBN书籍信息
     *
     * @param isbn ISBN号
     * @param title 书名（来自聚合数据API）
     * @param author 作者
     * @param publisher 出版社
     * @param publishDate 出版日期
     * @param userId 用户ID
     * @return 保存后的书籍信息
     */
    BookIsbn saveOrUpdateBookIsbn(String isbn, String title, String author, String publisher, String publishDate, Long userId);

    /**
     * 保存提交记录
     *
     * @param submission 提交记录
     */
    void saveSubmission(BookIsbnSubmission submission);

    /**
     * 根据ISBN查询书籍信息
     *
     * @param isbn ISBN号
     * @return 书籍信息
     */
    BookIsbn getBookInfoByIsbn(String isbn);

    /**
     * 检测异常信息
     *
     * @param title 书名
     * @param author 作者
     * @param publisher 出版社
     * @param publishDate 出版日期
     * @return 是否有异常
     */
    boolean hasAnomaly(String title, String author, String publisher, String publishDate);

    /**
     * 获取异常原因
     *
     * @param title 书名
     * @param author 作者
     * @param publisher 出版社
     * @param publishDate 出版日期
     * @return 异常原因
     */
    String getAnomalyReason(String title, String author, String publisher, String publishDate);

    /**
     * 计算置信度分数
     *
     * @param submitCount 提交次数
     * @param hasAnomaly 是否有异常
     * @param hasAuthor 是否有作者
     * @param hasPublisher 是否有出版社
     * @param hasPublishDate 是否有出版日期
     * @return 置信度分数
     */
    int calculateConfidenceScore(int submitCount, boolean hasAnomaly, boolean hasAuthor, boolean hasPublisher, boolean hasPublishDate);

    /**
     * 提交ISBN书籍信息（来自前端发布页面）
     *
     * @param userId 用户ID
     * @param bookInfo 书籍信息DTO
     */
    void submitBookInfo(Long userId, Object bookInfo);

    /**
     * 获取ISBN书籍信息详情
     *
     * @param isbn ISBN号
     * @return 书籍信息详情
     */
    BookIsbn getBookIsbnDetail(String isbn);

    /**
     * 投票验证ISBN信息
     *
     * @param userId 用户ID
     * @param bookIsbnId ISBN记录ID
     * @param isCorrect 是否正确
     */
    void voteBookInfo(Long userId, Long bookIsbnId, Boolean isCorrect);
}
