package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Favorite;
import yjj.trade.yjjtradeos.service.FavoriteService;

import javax.servlet.http.HttpServletRequest;

/**
 * 收藏控制器
 */
@Slf4j
@Api(tags = "收藏管理")
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /**
     * 添加收藏
     */
    @ApiOperation("添加收藏")
    @PostMapping("/add")
    public Result<Void> addFavorite(HttpServletRequest request, @RequestBody Favorite favorite) {
        Long userId = (Long) request.getAttribute("userId");
        favorite.setUserId(userId);
        favoriteService.addFavorite(favorite);
        return Result.success();
    }

    /**
     * 取消收藏
     */
    @ApiOperation("取消收藏")
    @DeleteMapping("/remove")
    public Result<Void> removeFavorite(HttpServletRequest request, @RequestParam Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.removeFavorite(bookId, userId);
        return Result.success();
    }

    /**
     * 获取收藏列表
     */
    @ApiOperation("获取收藏列表")
    @GetMapping("/list")
    public Result<IPage<Favorite>> getFavoriteList(HttpServletRequest request, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Favorite> favorites = favoriteService.getFavoriteList(userId, page, pageSize);
        return Result.success(favorites);
    }

    /**
     * 检查是否已收藏
     */
    @ApiOperation("检查是否已收藏")
    @GetMapping("/check/{bookId}")
    public Result<Boolean> isFavorited(HttpServletRequest request, @PathVariable Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        boolean favorited = favoriteService.isFavorited(bookId, userId);
        return Result.success(favorited);
    }
}
