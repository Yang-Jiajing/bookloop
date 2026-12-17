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
import yjj.trade.yjjtradeos.entity.Order;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.mapper.OrderMapper;
import yjj.trade.yjjtradeos.service.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.List;
import java.util.UUID;

/**
 * 订单Service实现类
 */
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final BookService bookService;
    private final CartService cartService;
    private final UserService userService;

    public OrderServiceImpl(BookService bookService, CartService cartService, UserService userService) {
        this.bookService = bookService;
        this.cartService = cartService;
        this.userService = userService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Order order) {
        // 获取书籍信息
        Book book = bookService.getById(order.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查书籍状态
        if (!"AVAILABLE".equals(book.getStatus())) {
            throw new BusinessException(ResultCode.BOOK_ALREADY_SOLD);
        }

        // 获取买家信息
        User buyer = userService.getById(order.getBuyerId());
        if (buyer == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 获取卖家信息
        User seller = userService.getById(book.getSellerId());
        if (seller == null) {
            throw new BusinessException("卖家不存在");
        }

        // 生成订单编号
        String orderNo = generateOrderNo();

        // 计算总价
        BigDecimal totalPrice = book.getPrice().multiply(new BigDecimal(order.getQuantity()));

        // 设置订单信息
        order.setOrderNo(orderNo);
        order.setBookName(book.getBookName());
        order.setBookTitle(book.getBookName());
        order.setBookCover(book.getCoverImage());
        order.setBookImage(book.getCoverImage());
        order.setUnitPrice(book.getPrice());
        order.setTotalPrice(totalPrice);
        order.setTotalAmount(totalPrice);
        order.setSellerId(book.getSellerId());
        order.setSellerNickname(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
        order.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
        order.setBuyerNickname(buyer.getNickname() != null ? buyer.getNickname() : buyer.getUsername());
        order.setBuyerName(buyer.getNickname() != null ? buyer.getNickname() : buyer.getUsername());
        
        // 处理配送方式
        // 前端传的是 deliveryMethod，需要设置到 tradeMethod 保存到数据库
        String deliveryMethod = order.getDeliveryMethod();
        if (deliveryMethod != null) {
            order.setTradeMethod(deliveryMethod);
            // deliveryMethod 保持不变，前端会用它
        } else {
            // 兼容处理
            order.setTradeMethod("FACE_TO_FACE");
            order.setDeliveryMethod("FACE_TO_FACE");
        }
        
        // 收货地址已经通过 deliveryAddress 字段传入，直接保存即可
        order.setStatus("PENDING"); // 待支付

        // 保存订单
        save(order);

        // 从购物车中移除
        LambdaQueryWrapper<Cart> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.eq(Cart::getUserId, order.getBuyerId());
        cartWrapper.eq(Cart::getBookId, order.getBookId());
        cartService.remove(cartWrapper);

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是自己的订单
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 检查订单状态
        String status = order.getStatus();
        if ("PENDING".equals(status)) {
            // 正常支付流程
        } else if ("CANCELLED".equals(status)) {
            throw new BusinessException(ResultCode.ORDER_ALREADY_CANCELLED);
        } else if ("PAID".equals(status)) {
            throw new BusinessException(ResultCode.ORDER_ALREADY_PAID);
        } else if ("SHIPPED".equals(status)) {
            throw new BusinessException("订单已发货");
        } else if ("COMPLETED".equals(status)) {
            throw new BusinessException("订单已完成");
        } else {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态
        order.setStatus("PAID"); // 已支付待发货
        order.setPayTime(LocalDateTime.now());

        // 更新书籍状态并扣减库存
        Book book = bookService.getById(order.getBookId());
        if (book != null) {
            // 扣减库存
            int currentStock = book.getStock() != null ? book.getStock() : 0;
            int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
            int newStock = Math.max(0, currentStock - quantity);
            book.setStock(newStock);

            // 根据库存设置状态
            if (newStock <= 0) {
                book.setStatus("SOLD"); // 库存为0，设置为已售出
            } else {
                book.setStatus("AVAILABLE"); // 库存大于0，保持可售状态
            }

            bookService.updateById(book);
        }

        // 使用 LambdaUpdateWrapper 更新订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, orderId);
        return update(order, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean shipOrder(Long orderId, Long userId, String trackingNumber) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是卖家的订单
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException("不是卖家的订单");
        }

        // 检查订单状态
        if (!"PAID".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 如果是邮寄订单，必须填写快递单号
        // 注意：deliveryMethod 是假字段，需要使用 tradeMethod
        String deliveryMethod = order.getDeliveryMethod() != null ? order.getDeliveryMethod() : order.getTradeMethod();
        if ("MAIL".equals(deliveryMethod)) {
            if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
                throw new BusinessException("邮寄订单必须填写快递单号");
            }
            order.setTrackingNumber(trackingNumber.trim());
        }

        order.setStatus("SHIPPED"); // 已发货待收货
        order.setShipTime(LocalDateTime.now());

        // 使用 LambdaUpdateWrapper 更新订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, orderId);
        return update(order, wrapper);
    }

    /**
     * 买家确认收货/确认面交完成
     * - 邮寄订单：卖家发货后，买家确认收货
     * - 面交订单：卖家标记为已面交后，买家确认面交完成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是买家的订单
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 检查订单状态（必须是已发货/已面交）
        if (!"SHIPPED".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus("COMPLETED"); // 确认收货/确认面交完成
        order.setReceiveTime(LocalDateTime.now());
        order.setFinishTime(LocalDateTime.now());

        // 更新书籍状态为已售出
        Book book = bookService.getById(order.getBookId());
        if (book != null) {
            book.setStatus("SOLD");
            bookService.updateById(book);
        }

        // 使用 LambdaUpdateWrapper 更新订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, orderId);
        return update(order, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeFaceToFace(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是卖家的订单
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException("不是卖家的订单");
        }

        // 检查订单状态
        if (!"PAID".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 检查配送方式，必须是当面交易
        // 注意：deliveryMethod 是假字段，需要使用 tradeMethod
        String deliveryMethod = order.getDeliveryMethod() != null ? order.getDeliveryMethod() : order.getTradeMethod();
        if (!"FACE_TO_FACE".equals(deliveryMethod)) {
            throw new BusinessException("当面交易订单才能标记为已完成");
        }

        order.setStatus("SHIPPED"); // 标记为已面交，等待买家确认
        order.setShipTime(LocalDateTime.now());

        // 使用 LambdaUpdateWrapper 更新订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, orderId);
        return update(order, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是买家的订单
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 检查订单状态
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_CANCEL);
        }

        order.setStatus("CANCELLED"); // 已取消
        order.setCancelTime(LocalDateTime.now());

        // 恢复库存
        Book book = bookService.getById(order.getBookId());
        if (book != null) {
            // 恢复库存
            int currentStock = book.getStock() != null ? book.getStock() : 0;
            int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
            book.setStock(currentStock + quantity);

            // 恢复书籍状态为可售
            book.setStatus("AVAILABLE");

            bookService.updateById(book);
        }

        // 使用 LambdaUpdateWrapper 更新订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, orderId);
        return update(order, wrapper);
    }

    @Override
    public Order getOrderDetail(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 处理字段映射
        if (order.getBookName() != null) {
            order.setBookTitle(order.getBookName());
        }
        if (order.getBookCover() != null) {
            order.setBookImage(order.getBookCover());
        }
        if (order.getTotalPrice() != null) {
            order.setTotalAmount(order.getTotalPrice());
        }
        if (order.getSellerNickname() != null) {
            order.setSellerName(order.getSellerNickname());
        }
        if (order.getBuyerNickname() != null) {
            order.setBuyerName(order.getBuyerNickname());
        }
        if (order.getTradeMethod() != null) {
            order.setDeliveryMethod(order.getTradeMethod());
        }

        // 设置买家和卖家的位置信息
        setLocationInfo(order);

        return order;
    }

    @Override
    public Order getOrderDetail(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查是否是自己的订单
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 处理字段映射
        if (order.getBookName() != null) {
            order.setBookTitle(order.getBookName());
        }
        if (order.getBookCover() != null) {
            order.setBookImage(order.getBookCover());
        }
        if (order.getTotalPrice() != null) {
            order.setTotalAmount(order.getTotalPrice());
        }
        if (order.getSellerNickname() != null) {
            order.setSellerName(order.getSellerNickname());
        }
        if (order.getBuyerNickname() != null) {
            order.setBuyerName(order.getBuyerNickname());
        }
        if (order.getTradeMethod() != null) {
            order.setDeliveryMethod(order.getTradeMethod());
        }

        // 设置买家和卖家的位置信息
        setLocationInfo(order);

        return order;
    }

    @Override
    public IPage<Order> getMyOrders(Long userId, String status, Integer page, Integer pageSize) {
        Page<Order> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        // 查询买家或卖家的订单
        wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));

        // 状态筛选
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        // 使用数据库中实际存在的时间字段排序
        wrapper.orderByDesc(Order::getPayTime);
        IPage<Order> result = page(pageInfo, wrapper);

        // 处理字段映射
        if (result.getRecords() != null) {
            result.getRecords().forEach(order -> {
                if (order.getBookName() != null) {
                    order.setBookTitle(order.getBookName());
                }
                if (order.getBookCover() != null) {
                    order.setBookImage(order.getBookCover());
                }
                if (order.getTotalPrice() != null) {
                    order.setTotalAmount(order.getTotalPrice());
                }
                if (order.getSellerNickname() != null) {
                    order.setSellerName(order.getSellerNickname());
                }
                if (order.getBuyerNickname() != null) {
                    order.setBuyerName(order.getBuyerNickname());
                }
                if (order.getTradeMethod() != null) {
                    order.setDeliveryMethod(order.getTradeMethod());
                }
            });
        }

        return result;
    }

    /**
     * 生成订单编号
     */
    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public Order getOrderByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = getOne(wrapper);
        
        // 处理字段映射
        if (order != null) {
            if (order.getBookName() != null) {
                order.setBookTitle(order.getBookName());
            }
            if (order.getBookCover() != null) {
                order.setBookImage(order.getBookCover());
            }
            if (order.getTotalPrice() != null) {
                order.setTotalAmount(order.getTotalPrice());
            }
            if (order.getSellerNickname() != null) {
                order.setSellerName(order.getSellerNickname());
            }
            if (order.getBuyerNickname() != null) {
                order.setBuyerName(order.getBuyerNickname());
            }
            if (order.getTradeMethod() != null) {
                order.setDeliveryMethod(order.getTradeMethod());
            }
        }
        
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fixCompletedOrdersFinishTime() {
        log.info("开始补充历史已完成订单的完成时间");

        // 查询所有已完成但 complete_time 为空的订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, "COMPLETED");
        wrapper.isNull(Order::getFinishTime);

        List<Order> completedOrders = list(wrapper);
        log.info("找到 {} 个需要补充完成时间的订单", completedOrders.size());

        for (Order order : completedOrders) {
            LocalDateTime finishTime = null;

            // 优先级：receiveTime > shipTime > payTime
            if (order.getReceiveTime() != null) {
                finishTime = order.getReceiveTime();
            } else if (order.getShipTime() != null) {
                finishTime = order.getShipTime();
            } else if (order.getPayTime() != null) {
                finishTime = order.getPayTime();
            }

            if (finishTime != null) {
                order.setFinishTime(finishTime);
                updateById(order);
                log.info("已更新订单 {} 的完成时间为 {}", order.getOrderNo(), finishTime);
            } else {
                log.warn("订单 {} 没有可用的时间字段，无法补充完成时间", order.getOrderNo());
            }
        }

        log.info("完成历史订单完成时间补充");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean initiateDispute(Long orderId, Long userId, String reason) {
        log.info("用户 {} 发起纠纷，订单ID: {}, 原因: {}", userId, orderId, reason);

        // 获取订单信息
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 验证用户身份：必须是买家或卖家
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException("只有订单买家或卖家才能发起纠纷");
        }

        // 检查订单状态
        String status = order.getStatus();
        if ("PENDING".equals(status) || "CANCELLED".equals(status) || "REFUNDED".equals(status)) {
            throw new BusinessException("该订单状态不允许发起纠纷");
        }

        // 检查纠纷状态
        if ("IN_DISPUTE".equals(order.getDisputeStatus())) {
            throw new BusinessException("该订单已有纠纷正在处理中");
        }
        if ("RESOLVED".equals(order.getDisputeStatus())) {
            throw new BusinessException("该订单纠纷已处理完成");
        }

        // 更新订单为纠纷中
        order.setDisputeStatus("IN_DISPUTE");
        order.setDisputeReason(reason);
        order.setDisputeTime(LocalDateTime.now());
        order.setDisputeInitiatorId(userId);

        boolean result = updateById(order);
        log.info("纠纷发起{}", result ? "成功" : "失败");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleDispute(Long orderId, Long adminId, String result, String remark) {
        log.info("管理员 {} 处理纠纷，订单ID: {}, 结果: {}, 备注: {}", adminId, orderId, result, remark);

        // 获取订单信息
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 验证纠纷状态
        if (!"IN_DISPUTE".equals(order.getDisputeStatus())) {
            throw new BusinessException("该订单无待处理的纠纷");
        }

        // 验证处理结果
        if (!"BUYER_REFUND".equals(result) && !"BUYER_REFUSE".equals(result)) {
            throw new BusinessException("无效的处理结果");
        }

        // 根据处理结果执行相应操作
        if ("BUYER_REFUND".equals(result)) {
            // 退款给买家
            log.info("执行退款逻辑，订单ID: {}", orderId);

            // 1. 更新订单状态为已退款
            order.setStatus("REFUNDED");

            // 2. 恢复库存
            Book book = bookService.getById(order.getBookId());
            if (book != null) {
                int currentStock = book.getStock() != null ? book.getStock() : 0;
                int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
                book.setStock(currentStock + quantity);
                book.setStatus("AVAILABLE");
                bookService.updateById(book);
                log.info("已恢复书籍库存，书籍ID: {}, 新库存: {}", book.getId(), book.getStock());
            }

            // 3. 扣除卖家信誉分（因为退款说明是卖家的问题）
            if (order.getSellerId() != null) {
                User seller = userService.getById(order.getSellerId());
                if (seller != null) {
                    int currentCredit = seller.getCreditScore() != null ? seller.getCreditScore() : 100;
                    seller.setCreditScore(Math.max(0, currentCredit - 10)); // 扣除10分，最低0分
                    userService.updateById(seller);
                    log.info("已扣除卖家信誉分，卖家ID: {}, 扣除前: {}, 扣除后: {}",
                            seller.getId(), currentCredit, seller.getCreditScore());
                }
            }
        } else {
            // 拒绝退款，订单状态保持不变
            log.info("拒绝退款，订单状态保持不变，订单ID: {}", orderId);

            // 扣除买家信誉分（因为拒绝退款说明是买家的问题）
            if (order.getBuyerId() != null) {
                User buyer = userService.getById(order.getBuyerId());
                if (buyer != null) {
                    int currentCredit = buyer.getCreditScore() != null ? buyer.getCreditScore() : 100;
                    buyer.setCreditScore(Math.max(0, currentCredit - 5)); // 扣除5分，最低0分
                    userService.updateById(buyer);
                    log.info("已扣除买家信誉分，买家ID: {}, 扣除前: {}, 扣除后: {}",
                            buyer.getId(), currentCredit, buyer.getCreditScore());
                }
            }
        }

        // 更新纠纷处理信息
        order.setDisputeResult(result);
        order.setDisputeHandlerId(adminId);
        order.setDisputeHandleTime(LocalDateTime.now());
        order.setDisputeRemark(remark);
        order.setDisputeStatus("RESOLVED");

        boolean updateResult = updateById(order);
        log.info("纠纷处理{}", updateResult ? "成功" : "失败");
        return updateResult;
    }

    @Override
    public IPage<Order> getDisputeOrders(String disputeStatus, Integer page, Integer pageSize) {
        Page<Order> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        // 只查询有纠纷的订单
        wrapper.ne(Order::getDisputeStatus, "NO_DISPUTE");

        // 根据纠纷状态筛选
        if (disputeStatus != null) {
            wrapper.eq(Order::getDisputeStatus, disputeStatus);
        }

        // 按纠纷时间倒序排列
        wrapper.orderByDesc(Order::getDisputeTime);

        IPage<Order> result = page(pageInfo, wrapper);

        // 处理字段映射
        if (result.getRecords() != null) {
            result.getRecords().forEach(order -> {
                if (order.getBookName() != null) {
                    order.setBookTitle(order.getBookName());
                }
                if (order.getBookCover() != null) {
                    order.setBookImage(order.getBookCover());
                }
                if (order.getTotalPrice() != null) {
                    order.setTotalAmount(order.getTotalPrice());
                }
                if (order.getSellerNickname() != null) {
                    order.setSellerName(order.getSellerNickname());
                }
                if (order.getBuyerNickname() != null) {
                    order.setBuyerName(order.getBuyerNickname());
                }
                if (order.getTradeMethod() != null) {
                    order.setDeliveryMethod(order.getTradeMethod());
                }
            });
        }

        return result;
    }

    /**
     * 设置买家和卖家的位置信息
     */
    private void setLocationInfo(Order order) {
        // 获取买家位置信息
        if (order.getBuyerId() != null) {
            User buyer = userService.getById(order.getBuyerId());
            if (buyer != null) {
                order.setBuyerLatitude(buyer.getLatitude());
                order.setBuyerLongitude(buyer.getLongitude());
                order.setBuyerAddress(buyer.getLocationAddress());
                order.setBuyerLocationName(buyer.getLocationName());
            }
        }

        // 获取卖家位置信息
        if (order.getSellerId() != null) {
            User seller = userService.getById(order.getSellerId());
            if (seller != null) {
                order.setSellerLatitude(seller.getLatitude());
                order.setSellerLongitude(seller.getLongitude());
                order.setSellerAddress(seller.getLocationAddress());
                order.setSellerLocationName(seller.getLocationName());
            }
        }
    }
}
