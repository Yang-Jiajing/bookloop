package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.Message;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.mapper.MessageMapper;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.MessageService;
import yjj.trade.yjjtradeos.service.UserService;

/**
 * 消息Service实现类
 */
@Slf4j
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final UserService userService;
    private final BookService bookService;

    public MessageServiceImpl(UserService userService, BookService bookService) {
        this.userService = userService;
        this.bookService = bookService;
    }

    @Override
    public boolean sendMessage(Message message) {
        // 验证接收者是否存在
        User receiver = userService.getById(message.getReceiverId());
        if (receiver == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 验证发送者是否存在
        User sender = userService.getById(message.getSenderId());
        if (sender == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 不能给自己发送消息
        if (message.getSenderId().equals(message.getReceiverId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不能给自己发送消息");
        }

        // 验证关联书籍是否存在（如果有）
        if (message.getRelatedId() != null) {
            Book book = bookService.getById(message.getRelatedId());
            if (book == null) {
                throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
            }
        }

        // 设置默认值
        message.setIsRead(0); // 默认未读

        // 处理 content 字段：如果是图片消息且 content 为空，设置为空字符串
        if (message.getMessageType() != null && message.getMessageType() == 2) {
            if (!StringUtils.hasText(message.getContent())) {
                message.setContent(""); // 图片消息不需要文本内容
            }
        } else {
            // 文本消息必须有内容
            if (!StringUtils.hasText(message.getContent())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "消息内容不能为空");
            }
        }

        return save(message);
    }

    @Override
    public IPage<Message> getReceivedMessages(Long userId, Integer page, Integer pageSize) {
        Page<Message> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.orderByDesc(Message::getCreateTime);

        IPage<Message> result = page(pageInfo, wrapper);

        // 填充发送者信息和书籍信息
        fillUserInfo(result);
        fillBookInfo(result);

        return result;
    }

    @Override
    public IPage<Message> getSentMessages(Long userId, Integer page, Integer pageSize) {
        Page<Message> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getSenderId, userId);
        wrapper.orderByDesc(Message::getCreateTime);

        IPage<Message> result = page(pageInfo, wrapper);

        // 填充接收者信息和书籍信息
        fillUserInfo(result);
        fillBookInfo(result);

        return result;
    }

    @Override
    public IPage<Message> getConversation(Long userId1, Long userId2, Integer page, Integer pageSize) {
        Page<Message> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.and(w1 -> w1.eq(Message::getSenderId, userId1).eq(Message::getReceiverId, userId2))
                .or(w2 -> w2.eq(Message::getSenderId, userId2).eq(Message::getReceiverId, userId1)));
        wrapper.orderByAsc(Message::getCreateTime);

        IPage<Message> result = page(pageInfo, wrapper);

        // 填充用户信息和书籍信息
        fillUserInfo(result);
        fillBookInfo(result);

        return result;
    }

    @Override
    public boolean markAsRead(Long messageId, Long userId) {
        Message message = getById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }

        // 检查权限：只有接收者可以标记为已读
        if (!message.getReceiverId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS, "无权操作该消息");
        }

        message.setIsRead(1);
        return updateById(message);
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.eq(Message::getIsRead, 0);

        Message message = new Message();
        message.setIsRead(1);

        return update(message, wrapper);
    }

    @Override
    public Integer countUnreadMessages(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.eq(Message::getIsRead, 0);
        return Math.toIntExact(count(wrapper));
    }

    @Override
    public boolean deleteMessage(Long messageId, Long userId) {
        Message message = getById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }

        // 检查权限：只有发送者或接收者可以删除消息
        if (!message.getSenderId().equals(userId) && !message.getReceiverId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS, "无权操作该消息");
        }

        return removeById(messageId);
    }

    @Override
    public boolean deleteConversation(Long userId1, Long userId2) {
        // 删除 userId1 和 userId2 之间的所有消息
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .and(sub -> sub.eq(Message::getSenderId, userId1).eq(Message::getReceiverId, userId2))
            .or(sub -> sub.eq(Message::getSenderId, userId2).eq(Message::getReceiverId, userId1))
        );
        return remove(wrapper);
    }

    /**
     * 填充用户信息（发送者和接收者）
     */
    private void fillUserInfo(IPage<Message> page) {
        if (page.getRecords() != null) {
            page.getRecords().forEach(message -> {
                // 填充发送者信息
                if (message.getSenderId() != null) {
                    User sender = userService.getById(message.getSenderId());
                    if (sender != null) {
                        String senderName = sender.getNickname() != null ? sender.getNickname() : sender.getUsername();
                        message.setSenderNickname(senderName);
                        message.setSenderName(senderName);
                    }
                }

                // 填充接收者信息
                if (message.getReceiverId() != null) {
                    User receiver = userService.getById(message.getReceiverId());
                    if (receiver != null) {
                        String receiverName = receiver.getNickname() != null ? receiver.getNickname() : receiver.getUsername();
                        message.setReceiverNickname(receiverName);
                        message.setReceiverName(receiverName);
                    }
                }
            });
        }
    }

    /**
     * 填充书籍信息（关联书籍）
     */
    private void fillBookInfo(IPage<Message> page) {
        if (page.getRecords() != null) {
            page.getRecords().forEach(message -> {
                if (message.getRelatedId() != null) {
                    Book book = bookService.getById(message.getRelatedId());
                    if (book != null) {
                        message.setRelatedBookTitle(book.getBookName());
                    }
                }
            });
        }
    }
}
