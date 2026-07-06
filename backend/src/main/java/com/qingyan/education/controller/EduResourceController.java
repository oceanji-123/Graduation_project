package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.EduResource;
import com.qingyan.education.service.EduResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resource")
public class EduResourceController {

    @Autowired
    private EduResourceService eduResourceService;

    @PostMapping("/add")
    public Result<Map<String, Object>> addResource(@RequestBody EduResource resource) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可操作");
        }
        boolean success = eduResourceService.addResource(resource);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "资源新增成功");
            return Result.success(result);
        } else {
            return Result.error("资源新增失败");
        }
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> updateResource(@RequestBody EduResource resource) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可操作");
        }
        boolean success = eduResourceService.updateResource(resource);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "资源修改成功");
            return Result.success(result);
        } else {
            return Result.error("资源修改失败");
        }
    }

    @PostMapping("/delete")
    public Result<Map<String, Object>> deleteResource(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可操作");
        }
        Long id = ((Number) params.get("id")).longValue();
        boolean success = eduResourceService.deleteResource(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "资源删除成功");
            return Result.success(result);
        } else {
            return Result.error("资源删除失败");
        }
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> getResourceList(
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可查看");
        }
        IPage<EduResource> page = eduResourceService.getResourceList(type, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @GetMapping("/video/list")
    public Result<List<EduResource>> getVideoList() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }
        List<EduResource> list = eduResourceService.getPublishedVideos();
        return Result.success(list);
    }

    @GetMapping("/published/list")
    public Result<List<EduResource>> getPublishedProducts() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }
        List<EduResource> list = eduResourceService.getPublishedProducts();
        return Result.success(list);
    }

    @GetMapping("/detail/{id}")
    public Result<EduResource> getResourceDetail(@PathVariable Long id) {
        EduResource resource = eduResourceService.getById(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        return Result.success(resource);
    }
}
