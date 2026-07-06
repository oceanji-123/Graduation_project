package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.entity.EduResource;
import com.qingyan.education.mapper.EduResourceMapper;
import com.qingyan.education.service.EduResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EduResourceServiceImpl implements EduResourceService {

    @Autowired
    private EduResourceMapper eduResourceMapper;

    @Override
    public boolean addResource(EduResource resource) {
        if (resource.getStatus() == null) {
            resource.setStatus(1);
        }
        return eduResourceMapper.insert(resource) > 0;
    }

    @Override
    public boolean updateResource(EduResource resource) {
        return eduResourceMapper.updateById(resource) > 0;
    }

    @Override
    public boolean deleteResource(Long id) {
        return eduResourceMapper.deleteById(id) > 0;
    }

    @Override
    public EduResource getById(Long id) {
        return eduResourceMapper.selectById(id);
    }

    @Override
    public IPage<EduResource> getResourceList(Integer type, int pageNum, int pageSize) {
        Page<EduResource> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EduResource> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(EduResource::getType, type);
        }
        wrapper.orderByDesc(EduResource::getCreateTime);
        return eduResourceMapper.selectPage(page, wrapper);
    }

    @Override
    public List<EduResource> getPublishedVideos() {
        LambdaQueryWrapper<EduResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduResource::getType, 1);
        wrapper.eq(EduResource::getStatus, 1);
        wrapper.orderByDesc(EduResource::getCreateTime);
        return eduResourceMapper.selectList(wrapper);
    }

    @Override
    public List<EduResource> getPublishedProducts() {
        LambdaQueryWrapper<EduResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EduResource::getStatus, 1);
        wrapper.in(EduResource::getType, 0, 1); // 真题包 + 视频课程
        wrapper.orderByDesc(EduResource::getCreateTime);
        return eduResourceMapper.selectList(wrapper);
    }
}
