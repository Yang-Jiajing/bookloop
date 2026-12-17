package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.annotation.RequireRole;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.Order;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.enums.RoleEnum;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.OrderService;
import yjj.trade.yjjtradeos.service.UserService;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员接口
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
@Api(tags = "管理员管理")
public class AdminController {

    @Resource
    private UserService userService;

    @Resource
    private BookService bookService;

    @Resource
    private OrderService orderService;

    @GetMapping("/statistics")
    @ApiOperation("获取系统统计数据")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 统计用户数量
        long userCount = userService.count();
        statistics.put("userCount", userCount);

        // 统计书籍数量
        long bookCount = bookService.count();
        statistics.put("bookCount", bookCount);

        // 统计订单数量
        long orderCount = orderService.count();
        statistics.put("orderCount", orderCount);

        // 统计在线用户（简化处理，返回所有正常用户）
        LambdaQueryWrapper<User> activeUserWrapper = new LambdaQueryWrapper<>();
        activeUserWrapper.eq(User::getStatus, 1);
        long activeUserCount = userService.count(activeUserWrapper);
        statistics.put("activeUserCount", activeUserCount);

        return Result.success(statistics);
    }

    @GetMapping("/users")
    @ApiOperation("获取所有用户列表")
    public Result<IPage<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {

        Page<User> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (username != null && !username.trim().isEmpty()) {
            wrapper.like(User::getUsername, username);
        }

        wrapper.orderByDesc(User::getCreateTime);
        IPage<User> userPage = userService.page(pageParam, wrapper);

        return Result.success(userPage);
    }

    @GetMapping("/users/{id}")
    @ApiOperation("根据ID获取用户详情")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @PutMapping("/users/{id}/disable")
    @ApiOperation("禁用用户")
    public Result<String> disableUser(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 检查是否是管理员
        if (RoleEnum.ADMIN.getCode().equals(user.getRole())) {
            return Result.error("无法禁用管理员账户");
        }

        user.setStatus(0);
        boolean success = userService.updateById(user);

        return success ? Result.success("禁用成功") : Result.error("禁用失败");
    }

    @PutMapping("/users/{id}/enable")
    @ApiOperation("启用用户")
    public Result<String> enableUser(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setStatus(1);
        boolean success = userService.updateById(user);

        return success ? Result.success("启用成功") : Result.error("启用失败");
    }

    @GetMapping("/books")
    @ApiOperation("获取所有书籍列表")
    public Result<IPage<Book>> getBookList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {

        Page<Book> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Book::getStatus, status);
        }

        wrapper.orderByDesc(Book::getCreateTime);
        IPage<Book> bookPage = bookService.page(pageParam, wrapper);

        return Result.success(bookPage);
    }

    @DeleteMapping("/books/{id}")
    @ApiOperation("删除书籍")
    public Result<String> deleteBook(@PathVariable Long id) {
        boolean success = bookService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    @GetMapping("/orders")
    @ApiOperation("获取所有订单列表")
    public Result<IPage<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {

        Page<Order> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = orderService.page(pageParam, wrapper);

        return Result.success(orderPage);
    }

    @GetMapping("/orders/{id}")
    @ApiOperation("根据ID获取订单详情")
    public Result<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }
}
