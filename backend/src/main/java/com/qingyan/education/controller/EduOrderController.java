package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.EduOrder;
import com.qingyan.education.service.EduOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class EduOrderController {

    @Autowired
    private EduOrderService eduOrderService;

    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }
        Long userId = Long.valueOf(UserContext.getUserId());
        Long resourceId = ((Number) params.get("resourceId")).longValue();
        EduOrder order = eduOrderService.createOrder(userId, resourceId);
        if (order != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getId());
            result.put("orderNo", order.getOrderNo());
            result.put("amount", order.getAmount());
            return Result.success(result);
        } else {
            return Result.error("创建订单失败，商品不存在或已下架");
        }
    }

    @PostMapping("/pay")
    public Result<Map<String, Object>> payOrder(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }
        Long orderId = ((Number) params.get("orderId")).longValue();
        boolean success = eduOrderService.payOrder(orderId);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "支付成功");
            return Result.success(result);
        } else {
            return Result.error("支付失败，订单不存在或已支付");
        }
    }

    @GetMapping("/my/list")
    public Result<List<EduOrder>> getMyOrders() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }
        Long userId = Long.valueOf(UserContext.getUserId());
        List<EduOrder> list = eduOrderService.getUserOrders(userId);
        return Result.success(list);
    }

    @GetMapping("/check-purchased/{resourceId}")
    public Result<Map<String, Object>> checkPurchased(@PathVariable Long resourceId) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问");
        }
        Long userId = Long.valueOf(UserContext.getUserId());
        boolean purchased = eduOrderService.checkPurchased(userId, resourceId);
        Map<String, Object> result = new HashMap<>();
        result.put("purchased", purchased);
        return Result.success(result);
    }

    @GetMapping("/my/resource-ids")
    public Result<Map<String, Object>> getMyPurchasedResourceIds() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问");
        }
        Long userId = Long.valueOf(UserContext.getUserId());
        List<Long> ids = eduOrderService.getPurchasedResourceIds(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("resourceIds", ids);
        return Result.success(result);
    }

    @GetMapping("/admin/list")
    public Result<Map<String, Object>> getAdminOrderList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可查看");
        }
        IPage<EduOrder> page = eduOrderService.getOrderList(pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }
}
