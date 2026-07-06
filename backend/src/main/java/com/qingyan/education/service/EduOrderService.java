package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.EduOrder;

import java.util.List;

public interface EduOrderService {

    EduOrder createOrder(Long userId, Long resourceId);

    boolean payOrder(Long orderId);

    IPage<EduOrder> getOrderList(int pageNum, int pageSize);

    List<EduOrder> getUserOrders(Long userId);

    EduOrder getById(Long id);

    boolean checkPurchased(Long userId, Long resourceId);

    List<Long> getPurchasedResourceIds(Long userId);
}
