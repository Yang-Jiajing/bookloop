package yjj.trade.yjjtradeos.controller;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Order;
import yjj.trade.yjjtradeos.service.AlipayService;
import yjj.trade.yjjtradeos.service.OrderService;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 订单控制器
 */
@Slf4j
@Api(tags = "订单管理")
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final AlipayService alipayService;

    public OrderController(OrderService orderService, AlipayService alipayService) {
        this.orderService = orderService;
        this.alipayService = alipayService;
    }

    /**
     * 创建订单
     */
    @ApiOperation("创建订单")
    @PostMapping("/create")
    public Result<Long> createOrder(HttpServletRequest request, @RequestBody Order order) {
        Long userId = (Long) request.getAttribute("userId");
        order.setBuyerId(userId);
        Long orderId = orderService.createOrder(order);
        return Result.success(orderId);
    }

    /**
     * 支付订单
     */
    @ApiOperation("支付订单")
    @PostMapping("/pay/{orderNo}")
    public Result<Void> payOrder(HttpServletRequest request, @PathVariable String orderNo) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        orderService.payOrder(order.getId(), userId);
        return Result.success();
    }

    /**
     * 获取支付宝支付参数（用于唤起支付宝支付）
     */
    @ApiOperation("获取支付宝支付参数")
    @PostMapping("/pay/alipay")
    public Result<Map<String, String>> getAlipayPayParams(
            HttpServletRequest request,
            @RequestBody Map<String, String> params) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            String orderNo = params.get("orderNo");
            
            // 根据订单编号查询订单
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
            }
            
            // 验证订单所有者
            if (!order.getBuyerId().equals(userId)) {
                throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
            }
            
            // 创建支付宝支付参数
            Map<String, String> payParams = alipayService.createPayment(order, params.get("buyerAlipayId"));
            
            return Result.success(payParams);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取支付宝支付参数失败 - orderNo: {}", params.get("orderNo"), e);
            return Result.error("获取支付宝支付参数失败：" + e.getMessage());
        }
    }

    /**
     * 支付宝同步回调验证
     * 用于前端支付完成后验证并更新订单状态
     * 
     * 由于异步通知可能因网络问题延迟或失败，
     * 前端在收到同步回调后可以调用此接口立即更新订单状态
     */
    @ApiOperation("支付宝同步回调验证")
    @PostMapping("/alipay/verify-return")
    public Result<Void> verifyAlipayReturn(@RequestBody Map<String, Object> params) {
        try {
            String outTradeNo = (String) params.get("out_trade_no");
            String tradeNo = (String) params.get("trade_no");
            String tradeStatus = (String) params.get("trade_status");
            
            log.info("收到支付宝同步回调验证请求 - outTradeNo: {}, tradeNo: {}, tradeStatus: {}", 
                    outTradeNo, tradeNo, tradeStatus);
            
            // 参数验证：out_trade_no 和 trade_no 是必须的
            if (outTradeNo == null || outTradeNo.isEmpty()) {
                log.warn("参数错误：缺少商户订单号");
                return Result.error("缺少商户订单号");
            }
            
            // trade_no 存在表示支付成功
            // 同步返回可能没有 trade_status，但有 trade_no 就够了
            if (tradeNo == null || tradeNo.isEmpty()) {
                log.warn("参数错误：缺少支付宝交易号，可能支付未成功");
                return Result.error("支付未完成，请检查支付状态");
            }
            
            // 获取订单
            Order order = orderService.getOrderByOrderNo(outTradeNo);
            if (order == null) {
                log.warn("订单不存在 - orderNo: {}", outTradeNo);
                return Result.error("订单不存在");
            }
            
            log.info("找到订单 - orderNo: {}, 当前状态: {}", outTradeNo, order.getStatus());
            
            // 如果订单已经是PAID状态，说明已处理过
            if ("PAID".equals(order.getStatus())) {
                log.info("订单已是PAID状态，跳过更新 - orderNo: {}", outTradeNo);
                return Result.success();
            }
            
            // 更新订单状态
            order.setStatus("PAID");
            order.setPayTime(LocalDateTime.now());
            order.setPaymentMethod("ALIPAY");
            order.setTradeNo(tradeNo);  // 保存支付宝交易号到数据库字段
            
            orderService.updateById(order);
            
            log.info("支付宝同步回调验证成功，订单已更新为PAID - orderNo: {}", outTradeNo);
            
            return Result.success();
            
        } catch (Exception e) {
            log.error("处理支付宝同步回调验证失败", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }

    /**
     * 支付宝异步回调通知
     * 同时支持 GET 和 POST 请求
     */
    @ApiOperation("支付宝异步回调通知")
    @RequestMapping(value = "/alipay/notify", method = {RequestMethod.GET, RequestMethod.POST})
    public String alipayNotify(HttpServletRequest request) {
        try {
            // 获取所有参数（兼容 GET 和 POST）
            Map<String, String> params = new java.util.HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                // 将 String[] 数组转换为逗号分隔的字符串
                // 例如: ["a", "b", "c"] -> "a,b,c"
                for (int i = 0; i < values.length; i++) {
                    // 如果是最后一个元素，不加逗号；否则加逗号
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            log.info("收到支付宝异步回调 - params: {}", JSONUtil.toJsonStr(params));
            
            // 验证签名
            if (!alipayService.verifySignature(params)) {
                log.error("支付宝回调签名验证失败");
                return "fail";
            }
            
            // 处理回调
            boolean success = alipayService.handleNotify(params);
            
            if (success) {
                return "success";
            } else {
                return "fail";
            }
        } catch (Exception e) {
            log.error("处理支付宝异步回调失败", e);
            return "fail";
        }
    }

    /**
     * 支付宝同步回调（用户支付完成后跳转回商户）
     */
    @ApiOperation("支付宝同步回调")
    @GetMapping("/alipay/return")
    public Result<Void> alipayReturn(HttpServletRequest request) {
        try {
            // 获取回调参数
            Map<String, String> params = new java.util.HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            log.info("收到支付宝同步回调 - params: {}", JSONUtil.toJsonStr(params));
            
            // 验证签名
            if (!alipayService.verifySignature(params)) {
                log.error("支付宝同步回调签名验证失败");
                throw new BusinessException("签名验证失败");
            }
            
            // 获取商户订单号
            String outTradeNo = params.get("out_trade_no");
            
            // 查询订单状态并返回
            String tradeStatus = alipayService.queryTrade(outTradeNo);
            log.info("支付宝同步回调 - outTradeNo: {}, tradeStatus: {}", outTradeNo, tradeStatus);
            
            return Result.success();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("处理支付宝同步回调失败", e);
            throw new BusinessException("处理回调失败：" + e.getMessage());
        }
    }

    /**
     * 查询支付宝交易状态
     */
    @ApiOperation("查询支付宝交易状态")
    @GetMapping("/alipay/query/{orderNo}")
    public Result<String> queryAlipayTrade(@PathVariable String orderNo) {
        try {
            // 根据订单编号查询订单
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
            }
            
            // 从订单备注中获取支付宝交易号
            String tradeNo = order.getRemark();
            if (tradeNo == null || !tradeNo.startsWith("支付宝交易号:")) {
                return Result.error("未找到支付宝交易号");
            }
            
            tradeNo = tradeNo.replace("支付宝交易号:", "");
            
            // 查询交易状态
            String tradeStatus = alipayService.queryTrade(tradeNo);
            
            if (tradeStatus == null) {
                return Result.error("查询交易状态失败");
            }
            
            return Result.success(tradeStatus);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询支付宝交易状态失败 - orderNo: {}", orderNo, e);
            return Result.error("查询交易状态失败：" + e.getMessage());
        }
    }

    /**
     * 执行商家分账
     */
    @ApiOperation("执行商家分账")
    @PostMapping("/alipay/profit-sharing/{orderNo}")
    public Result<Map<String, Object>> executeProfitSharing(@PathVariable String orderNo) {
        try {
            // 根据订单编号查询订单
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
            }
            
            // 检查订单状态
            if (!"COMPLETED".equals(order.getStatus())) {
                return Result.error("订单未完成，无法分账");
            }
            
            // 执行分账
            Map<String, Object> result = alipayService.executeProfitSharing(order);
            
            return Result.success(result);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("执行商家分账失败 - orderNo: {}", orderNo, e);
            return Result.error("分账失败：" + e.getMessage());
        }
    }

    /**
     * 发货
     */
    @ApiOperation("发货")
    @PostMapping("/ship/{orderNo}")
    public Result<Void> shipOrder(HttpServletRequest request, @PathVariable String orderNo, @RequestBody(required = false) java.util.Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        String trackingNumber = params != null ? params.get("trackingNumber") : null;
        orderService.shipOrder(order.getId(), userId, trackingNumber);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @ApiOperation("确认收货")
    @PostMapping("/receive/{orderNo}")
    public Result<Void> receiveOrder(HttpServletRequest request, @PathVariable String orderNo) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        orderService.receiveOrder(order.getId(), userId);
        return Result.success();
    }

    /**
     * 卖家完成当面交易
     */
    @ApiOperation("卖家完成当面交易")
    @PostMapping("/completeFaceToFace/{orderNo}")
    public Result<Void> completeFaceToFace(HttpServletRequest request, @PathVariable String orderNo) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        orderService.completeFaceToFace(order.getId(), userId);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @ApiOperation("取消订单")
    @PostMapping("/cancel/{orderNo}")
    public Result<Void> cancelOrder(HttpServletRequest request, @PathVariable String orderNo) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        orderService.cancelOrder(order.getId(), userId);
        return Result.success();
    }

    /**
     * 获取订单详情
     */
    @ApiOperation("获取订单详情")
    @GetMapping("/detail/{orderNo}")
    public Result<Order> getOrderDetail(HttpServletRequest request, @PathVariable String orderNo) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        Order orderDetail = orderService.getOrderDetail(order.getId(), userId);
        return Result.success(orderDetail);
    }

    /**
     * 获取我的订单列表
     */
    @ApiOperation("获取我的订单列表")
    @GetMapping("/myOrders")
    public Result<IPage<Order>> getMyOrders(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Order> orders = orderService.getMyOrders(userId, status, page, pageSize);
        return Result.success(orders);
    }

    /**
     * 补充历史已完成订单的完成时间（管理员功能）
     */
    @ApiOperation("补充历史已完成订单的完成时间")
    @PostMapping("/fixCompletedOrders")
    public Result<Void> fixCompletedOrders() {
        orderService.fixCompletedOrdersFinishTime();
        return Result.success();
    }

    /**
     * 发起纠纷
     */
    @ApiOperation("发起纠纷")
    @PostMapping("/initiateDispute/{orderNo}")
    public Result<Void> initiateDispute(HttpServletRequest request, @PathVariable String orderNo, @RequestBody java.util.Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        String reason = params.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("纠纷原因不能为空");
        }
        orderService.initiateDispute(order.getId(), userId, reason);
        return Result.success();
    }

    /**
     * 管理员处理纠纷
     */
    @ApiOperation("管理员处理纠纷")
    @PostMapping("/handleDispute/{orderNo}")
    public Result<String> handleDispute(HttpServletRequest request, @PathVariable String orderNo, @RequestBody java.util.Map<String, String> params) {
        Long adminId = (Long) request.getAttribute("userId");
        // 根据订单编号查询订单
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        String result = params.get("result");
        String remark = params.get("remark");
        if (result == null || result.trim().isEmpty()) {
            throw new BusinessException("处理结果不能为空");
        }
        
        // 管理员同意退款（退款给买家）
        if ("BUYER_REFUND".equals(result)) {
            log.info("管理员同意退款 - orderNo: {}, adminId: {}", orderNo, adminId);
            
            // 检查支付方式是否为支付宝
            if ("ALIPAY".equals(order.getPaymentMethod())) {
                // 直接从订单的 tradeNo 字段获取支付宝交易号
                String tradeNo = order.getTradeNo();
                
                // 如果没有交易号，退款无法进行
                if (tradeNo == null || tradeNo.isEmpty()) {
                    log.warn("订单没有支付宝交易号，无法退款 - orderNo: {}", orderNo);
                    throw new BusinessException("订单没有支付宝交易号，无法退款。请检查订单是否已成功支付。");
                }
                
                // 调用支付宝退款
                String refundAmount = order.getTotalAmount().toString();
                String refundReason = "管理员处理纠纷退款：" + (remark != null ? remark : "无备注");
                
                log.info("开始调用支付宝退款 - tradeNo: {}, amount: {}, reason: {}", tradeNo, refundAmount, refundReason);
                
                Map<String, Object> refundResult = alipayService.refund(tradeNo, refundAmount, refundReason);
                
                if (Boolean.TRUE.equals(refundResult.get("success"))) {
                    log.info("支付宝退款成功 - orderNo: {}, 退款金额: {}", orderNo, refundResult.get("refund_fee"));
                    orderService.handleDispute(order.getId(), adminId, result, remark);
                    return Result.success("退款成功，订单已处理");
                } else {
                    String errorMsg = (String) refundResult.get("sub_msg");
                    log.warn("支付宝退款失败 - orderNo: {}, 错误: {}", orderNo, errorMsg);
                    throw new BusinessException("支付宝退款失败：" + (errorMsg != null ? errorMsg : "请检查支付宝配置或交易状态"));
                }
            } else {
                // 非支付宝支付，直接更新订单状态
                log.info("非支付宝订单，直接处理纠纷 - orderNo: {}, paymentMethod: {}", orderNo, order.getPaymentMethod());
                orderService.handleDispute(order.getId(), adminId, result, remark);
                return Result.success("订单已处理（非支付宝支付）");
            }
        } else {
            // 拒绝退款
            orderService.handleDispute(order.getId(), adminId, result, remark);
            return Result.success("纠纷已处理");
        }
    }

    /**
     * 获取纠纷订单列表（管理员功能）
     */
    @ApiOperation("获取纠纷订单列表")
    @GetMapping("/disputeOrders")
    public Result<IPage<Order>> getDisputeOrders(@RequestParam(required = false) String disputeStatus, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Order> orders = orderService.getDisputeOrders(disputeStatus, page, pageSize);
        return Result.success(orders);
    }
}
