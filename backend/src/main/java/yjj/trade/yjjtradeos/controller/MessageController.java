package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Message;
import yjj.trade.yjjtradeos.service.MessageService;

import javax.servlet.http.HttpServletRequest;

/**
 * 消息控制器
 */
@Slf4j
@Api(tags = "消息管理")
@RestController
@RequestMapping("/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * 发送消息
     */
    @ApiOperation("发送消息")
    @PostMapping("/send")
    public Result<Void> sendMessage(HttpServletRequest request, @RequestBody Message message) {
        Long userId = (Long) request.getAttribute("userId");
        message.setSenderId(userId);
        messageService.sendMessage(message);
        return Result.success();
    }

    /**
     * 获取收到的消息列表
     */
    @ApiOperation("获取收到的消息列表")
    @GetMapping("/received")
    public Result<IPage<Message>> getReceivedMessages(HttpServletRequest request,
                                                        @RequestParam(defaultValue = "1") Integer page,
                                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Message> messages = messageService.getReceivedMessages(userId, page, pageSize);
        return Result.success(messages);
    }

    /**
     * 获取发送的消息列表
     */
    @ApiOperation("获取发送的消息列表")
    @GetMapping("/sent")
    public Result<IPage<Message>> getSentMessages(HttpServletRequest request,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Message> messages = messageService.getSentMessages(userId, page, pageSize);
        return Result.success(messages);
    }

    /**
     * 获取对话消息列表
     */
    @ApiOperation("获取对话消息列表")
    @GetMapping("/conversation/{userId}")
    public Result<IPage<Message>> getConversation(HttpServletRequest request,
                                                   @PathVariable Long userId,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Long currentUserId = (Long) request.getAttribute("userId");
        IPage<Message> messages = messageService.getConversation(currentUserId, userId, page, pageSize);
        return Result.success(messages);
    }

    /**
     * 标记消息为已读
     */
    @ApiOperation("标记消息为已读")
    @PutMapping("/read/{messageId}")
    public Result<Void> markAsRead(HttpServletRequest request, @PathVariable Long messageId) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markAsRead(messageId, userId);
        return Result.success();
    }

    /**
     * 标记所有消息为已读
     */
    @ApiOperation("标记所有消息为已读")
    @PutMapping("/readAll")
    public Result<Void> markAllAsRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markAllAsRead(userId);
        return Result.success();
    }

    /**
     * 统计未读消息数量
     */
    @ApiOperation("统计未读消息数量")
    @GetMapping("/unreadCount")
    public Result<Integer> countUnreadMessages(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer count = messageService.countUnreadMessages(userId);
        return Result.success(count);
    }

    /**
     * 删除消息
     */
    @ApiOperation("删除消息")
    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(HttpServletRequest request, @PathVariable Long messageId) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.deleteMessage(messageId, userId);
        return Result.success();
    }

    /**
     * 删除与指定用户的所有消息
     */
    @ApiOperation("删除与指定用户的所有消息")
    @DeleteMapping("/conversation/{userId}")
    public Result<Void> deleteConversation(HttpServletRequest request, @PathVariable Long userId) {
        Long currentUserId = (Long) request.getAttribute("userId");
        messageService.deleteConversation(currentUserId, userId);
        return Result.success();
    }
}
