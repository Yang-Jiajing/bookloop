package yjj.trade.yjjtradeos.controller;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Cart;
import yjj.trade.yjjtradeos.service.CartService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 购物车控制器
 */
@Slf4j
@Api(tags = "购物车管理")
@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 添加到购物车
     */
    @ApiOperation("添加到购物车")
    @PostMapping("/add")
    public Result<Void> addToCart(HttpServletRequest request, @RequestBody Cart cart) {
        Long userId = (Long) request.getAttribute("userId");
        cart.setUserId(userId);
        cartService.addToCart(cart);
        return Result.success();
    }

    /**
     * 从购物车移除
     */
    @ApiOperation("从购物车移除")
    @DeleteMapping("/remove/{cartId}")
    public Result<Void> removeFromCart(HttpServletRequest request, @PathVariable Long cartId) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.removeFromCart(cartId, userId);
        return Result.success();
    }

    /**
     * 更新购物车数量
     */
    @ApiOperation("更新购物车数量")
    @PutMapping("/updateQuantity")
    public Result<Void> updateCartQuantity(HttpServletRequest request, @RequestParam Long cartId, @RequestParam Integer quantity) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.updateCartQuantity(cartId, userId, quantity);
        return Result.success();
    }

    /**
     * 获取购物车列表
     */
    @ApiOperation("获取购物车列表")
    @GetMapping("/list")
    public Result<List<Cart>> getCartList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Cart> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }

    /**
     * 清空购物车
     */
    @ApiOperation("清空购物车")
    @DeleteMapping("/clear")
    public Result<Void> clearCart(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.clearCart(userId);
        return Result.success();
    }
}
