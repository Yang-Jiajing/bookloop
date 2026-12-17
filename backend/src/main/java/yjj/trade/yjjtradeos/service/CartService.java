package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Cart;

import java.util.List;

/**
 * 购物车Service接口
 */
public interface CartService extends IService<Cart> {

    /**
     * 添加到购物车
     *
     * @param cart 购物车信息
     * @return 是否成功
     */
    boolean addToCart(Cart cart);

    /**
     * 从购物车移除
     *
     * @param cartId 购物车ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean removeFromCart(Long cartId, Long userId);

    /**
     * 更新购物车数量
     *
     * @param cartId 购物车ID
     * @param userId  用户ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean updateCartQuantity(Long cartId, Long userId, Integer quantity);

    /**
     * 获取购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> getCartList(Long userId);

    /**
     * 清空购物车
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean clearCart(Long userId);
}
