package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Order;

/**
 * 订单Service接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     *
     * @param order 订单信息
     * @return 订单ID
     */
    Long createOrder(Order order);

    /**
     * 支付订单
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean payOrder(Long orderId, Long userId);

    /**
     * 发货
     *
     * @param orderId 订单ID
     * @param userId  卖家ID
     * @param trackingNumber 快递单号
     * @return 是否成功
     */
    boolean shipOrder(Long orderId, Long userId, String trackingNumber);

    /**
     * 确认收货
     *
     * @param orderId 订单ID
     * @param userId  买家ID
     * @return 是否成功
     */
    boolean receiveOrder(Long orderId, Long userId);

    /**
     * 卖家完成当面交易
     *
     * @param orderId 订单ID
     * @param userId  卖家ID
     * @return 是否成功
     */
    boolean completeFaceToFace(Long orderId, Long userId);

    /**
     * 取消订单
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 获取订单详情
     *
     * @param orderId 订单ID
     * @return 订单详情
     */
    Order getOrderDetail(Long orderId);

    /**
     * 获取订单详情（带权限验证）
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 订单详情
     */
    Order getOrderDetail(Long orderId, Long userId);

    /**
     * 获取我的订单列表
     *
     * @param userId  用户ID
     * @param status  订单状态（String类型）
     * @param page    当前页
     * @param pageSize 每页大小
     * @return 订单列表
     */
    IPage<Order> getMyOrders(Long userId, String status, Integer page, Integer pageSize);

    /**
     * 根据订单编号查询订单
     *
     * @param orderNo 订单编号
     * @return 订单信息
     */
    Order getOrderByOrderNo(String orderNo);

    /**
     * 补充历史已完成订单的完成时间
     * 用于修复数据库中已完成订单但 complete_time 为空的记录
     */
    void fixCompletedOrdersFinishTime();

    /**
     * 发起纠纷
     *
     * @param orderId 订单ID
     * @param userId 用户ID（买家或卖家）
     * @param reason 纠纷原因
     * @return 是否成功
     */
    boolean initiateDispute(Long orderId, Long userId, String reason);

    /**
     * 管理员处理纠纷
     *
     * @param orderId 订单ID
     * @param adminId 管理员ID
     * @param result 处理结果：BUYER_REFUND-退款买家，BUYER_REFUSE-拒绝退款
     * @param remark 处理备注
     * @return 是否成功
     */
    boolean handleDispute(Long orderId, Long adminId, String result, String remark);

    /**
     * 获取纠纷订单列表
     *
     * @param disputeStatus 纠纷状态
     * @param page 当前页
     * @param pageSize 每页大小
     * @return 订单列表
     */
    IPage<Order> getDisputeOrders(String disputeStatus, Integer page, Integer pageSize);
}
