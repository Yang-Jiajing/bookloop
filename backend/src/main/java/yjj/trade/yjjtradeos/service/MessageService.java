package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Message;

/**
 * 消息Service接口
 */
public interface MessageService extends IService<Message> {

    /**
     * 发送消息
     *
     * @param message 消息信息
     * @return 是否成功
     */
    boolean sendMessage(Message message);

    /**
     * 获取收到的消息列表
     *
     * @param userId  用户ID
     * @param page    当前页
     * @param pageSize 每页大小
     * @return 消息列表
     */
    IPage<Message> getReceivedMessages(Long userId, Integer page, Integer pageSize);

    /**
     * 获取发送的消息列表
     *
     * @param userId  用户ID
     * @param page    当前页
     * @param pageSize 每页大小
     * @return 消息列表
     */
    IPage<Message> getSentMessages(Long userId, Integer page, Integer pageSize);

    /**
     * 获取对话消息列表
     *
     * @param userId1  用户1 ID
     * @param userId2  用户2 ID
     * @param page     当前页
     * @param pageSize 每页大小
     * @return 消息列表
     */
    IPage<Message> getConversation(Long userId1, Long userId2, Integer page, Integer pageSize);

    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @param userId    用户ID（用于权限验证）
     * @return 是否成功
     */
    boolean markAsRead(Long messageId, Long userId);

    /**
     * 标记所有消息为已读
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAllAsRead(Long userId);

    /**
     * 统计未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    Integer countUnreadMessages(Long userId);

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @param userId    用户ID（用于权限验证）
     * @return 是否成功
     */
    boolean deleteMessage(Long messageId, Long userId);

    /**
     * 删除与指定用户的所有消息
     *
     * @param userId1  当前用户ID
     * @param userId2  对方用户ID
     * @return 是否成功
     */
    boolean deleteConversation(Long userId1, Long userId2);
}
