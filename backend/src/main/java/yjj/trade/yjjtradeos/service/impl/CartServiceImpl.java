package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.Cart;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.mapper.CartMapper;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.CartService;
import yjj.trade.yjjtradeos.service.UserService;

import java.util.List;

/**
 * 购物车Service实现类
 */
@Slf4j
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    private final BookService bookService;
    private final UserService userService;

    public CartServiceImpl(BookService bookService, UserService userService) {
        this.bookService = bookService;
        this.userService = userService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addToCart(Cart cart) {
        // 检查书籍是否存在
        Book book = bookService.getById(cart.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查书籍是否已下架或已售出
        if (!"AVAILABLE".equals(book.getStatus())) {
            throw new BusinessException(ResultCode.BOOK_ALREADY_SOLD);
        }

        // 检查购物车是否已存在该书籍
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, cart.getUserId());
        wrapper.eq(Cart::getBookId, cart.getBookId());
        Cart existCart = getOne(wrapper);
        if (existCart != null) {
            throw new BusinessException(ResultCode.CART_ITEM_ALREADY_EXIST);
        }

        // 设置书籍信息
        cart.setBookName(book.getBookName());
        cart.setBookTitle(book.getBookName());
        cart.setBookCover(book.getCoverImage());
        cart.setBookImage(book.getCoverImage());
        cart.setPrice(book.getPrice());
        cart.setBookPrice(book.getPrice());
        cart.setSellerId(book.getSellerId());

        // 获取卖家信息
        if (book.getSellerId() != null) {
            User seller = userService.getById(book.getSellerId());
            if (seller != null) {
                String sellerName = seller.getNickname() != null ? seller.getNickname() : seller.getUsername();
                cart.setSellerNickname(sellerName);
                cart.setSellerName(sellerName);
            }
        }

        return save(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFromCart(Long cartId, Long userId) {
        Cart cart = getById(cartId);
        if (cart == null) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }

        // 检查是否是自己的购物车项
        if (!cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        return removeById(cartId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCartQuantity(Long cartId, Long userId, Integer quantity) {
        Cart cart = getById(cartId);
        if (cart == null) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }

        // 检查是否是自己的购物车项
        if (!cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        cart.setQuantity(quantity);
        return updateById(cart);
    }

    @Override
    public List<Cart> getCartList(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.orderByDesc(Cart::getCreateTime);
        List<Cart> cartList = list(wrapper);

        // 关联查询书籍和卖家信息
        for (Cart cart : cartList) {
            Book book = bookService.getById(cart.getBookId());
            if (book != null) {
                cart.setBookName(book.getBookName());
                cart.setBookTitle(book.getBookName());
                cart.setBookCover(book.getCoverImage());
                cart.setBookImage(book.getCoverImage());
                cart.setPrice(book.getPrice());
                cart.setBookPrice(book.getPrice());
                cart.setSellerId(book.getSellerId());

                // 获取卖家信息
                if (book.getSellerId() != null) {
                    User seller = userService.getById(book.getSellerId());
                    if (seller != null) {
                        String sellerName = seller.getNickname() != null ? seller.getNickname() : seller.getUsername();
                        cart.setSellerNickname(sellerName);
                        cart.setSellerName(sellerName);
                    }
                }
            }
        }

        return cartList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCart(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return remove(wrapper);
    }
}
