package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.entity.EduOrder;
import com.qingyan.education.entity.EduResource;
import com.qingyan.education.mapper.EduOrderMapper;
import com.qingyan.education.service.EduOrderService;
import com.qingyan.education.service.EduResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class EduOrderServiceImpl implements EduOrderService {

    @Autowired
    private EduOrderMapper eduOrderMapper;

    @Autowired
    private EduResourceService eduResourceService;

    @Override
    public EduOrder createOrder(Long userId, Long resourceId) {
        EduResource resource = eduResourceService.getById(resourceId);
        if (resource == null || resource.getStatus() != 1) {
            return null;
        }

        // 检查是否已有未支付订单
        LambdaQueryWrapper<EduOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduOrder::getUserId, userId);
        wrapper.eq(EduOrder::getResourceId, resourceId);
        wrapper.eq(EduOrder::getPayStatus, 0);
        EduOrder existing = eduOrderMapper.selectOne(wrapper);
        if (existing != null) {
            return existing;
        }

        EduOrder order = new EduOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setResourceId(resourceId);
        order.setAmount(resource.getPrice() != null ? resource.getPrice() : BigDecimal.ZERO);
        order.setPayStatus(0);
        eduOrderMapper.insert(order);
        return order;
    }

    @Override
    public boolean payOrder(Long orderId) {
        EduOrder order = eduOrderMapper.selectById(orderId);
        if (order == null || order.getPayStatus() != 0) {
            return false;
        }
        order.setPayStatus(1);
        order.setPayTime(new Date());
        return eduOrderMapper.updateById(order) > 0;
    }

    @Override
    public IPage<EduOrder> getOrderList(int pageNum, int pageSize) {
        Page<EduOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EduOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(EduOrder::getCreateTime);
        return eduOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public List<EduOrder> getUserOrders(Long userId) {
        LambdaQueryWrapper<EduOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduOrder::getUserId, userId);
        wrapper.orderByDesc(EduOrder::getCreateTime);
        return eduOrderMapper.selectList(wrapper);
    }

    @Override
    public EduOrder getById(Long id) {
        return eduOrderMapper.selectById(id);
    }

    @Override
    public boolean checkPurchased(Long userId, Long resourceId) {
        LambdaQueryWrapper<EduOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduOrder::getUserId, userId);
        wrapper.eq(EduOrder::getResourceId, resourceId);
        wrapper.eq(EduOrder::getPayStatus, 1);
        return eduOrderMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<Long> getPurchasedResourceIds(Long userId) {
        LambdaQueryWrapper<EduOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduOrder::getUserId, userId);
        wrapper.eq(EduOrder::getPayStatus, 1);
        wrapper.select(EduOrder::getResourceId);
        List<EduOrder> orders = eduOrderMapper.selectList(wrapper);
        return orders.stream().map(EduOrder::getResourceId).collect(java.util.stream.Collectors.toList());
    }

    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return "ORD" + sdf.format(new Date()) + (int)(Math.random() * 1000);
    }
}
