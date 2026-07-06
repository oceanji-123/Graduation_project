package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.EduResource;

import java.util.List;

public interface EduResourceService {

    boolean addResource(EduResource resource);

    boolean updateResource(EduResource resource);

    boolean deleteResource(Long id);

    EduResource getById(Long id);

    IPage<EduResource> getResourceList(Integer type, int pageNum, int pageSize);

    List<EduResource> getPublishedVideos();

    List<EduResource> getPublishedProducts();
}
