package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Book;

/**
 * 书籍Service接口
 */
public interface BookService extends IService<Book> {

    /**
     * 发布书籍
     *
     * @param book 书籍信息
     * @return 发布的书籍（包含ID）
     */
    Book publishBook(Book book);

    /**
     * 更新书籍信息
     *
     * @param book 书籍信息
     * @return 是否成功
     */
    boolean updateBook(Book book);

    /**
     * 下架书籍
     *
     * @param bookId  书籍ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean offShelfBook(Long bookId, Long userId);

    /**
     * 上架书籍
     *
     * @param bookId  书籍ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean onShelfBook(Long bookId, Long userId);

    /**
     * 分页查询书籍列表
     *
     * @param page     当前页
     * @param pageSize 每页大小
     * @param keyword  关键词
     * @param category 分类
     * @param bookIds  书籍ID列表
     * @return 书籍列表
     */
    IPage<Book> pageBooks(Integer page, Integer pageSize, String keyword, String category, java.util.List<Long> bookIds);

    /**
     * 获取书籍详情
     *
     * @param bookId 书籍ID
     * @return 书籍详情
     */
    Book getBookDetail(Long bookId);

    /**
     * 增加浏览次数
     *
     * @param bookId 书籍ID
     * @return 是否成功
     */
    boolean increaseViewCount(Long bookId);

    /**
     * 获取我的书籍列表
     *
     * @param userId  用户ID
     * @param page    当前页
     * @param pageSize 每页大小
     * @return 书籍列表
     */
    IPage<Book> getMyBooks(Long userId, Integer page, Integer pageSize);

    /**
     * 补货
     *
     * @param bookId  书籍ID
     * @param userId  用户ID
     * @param stock   补充数量
     * @return 是否成功
     */
    boolean restockBook(Long bookId, Long userId, Integer stock);

    /**
     * 删除书籍（物理删除）
     *
     * @param bookId  书籍ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean deleteBook(Long bookId, Long userId);
}
