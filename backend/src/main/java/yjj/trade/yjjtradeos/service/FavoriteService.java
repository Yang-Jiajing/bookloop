package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Favorite;

/**
 * 收藏Service接口
 */
public interface FavoriteService extends IService<Favorite> {

    /**
     * 添加收藏
     *
     * @param favorite 收藏信息
     * @return 是否成功
     */
    boolean addFavorite(Favorite favorite);

    /**
     * 取消收藏
     *
     * @param bookId 书籍ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean removeFavorite(Long bookId, Long userId);

    /**
     * 获取收藏列表
     *
     * @param userId   用户ID
     * @param page     当前页
     * @param pageSize 每页大小
     * @return 收藏列表
     */
    IPage<Favorite> getFavoriteList(Long userId, Integer page, Integer pageSize);

    /**
     * 检查是否已收藏
     *
     * @param bookId 书籍ID
     * @param userId 用户ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long bookId, Long userId);
}
