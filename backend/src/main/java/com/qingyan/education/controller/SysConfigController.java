package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.SysConfig;
import com.qingyan.education.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/config")
public class SysConfigController {

    @Autowired
    private SysConfigService sysConfigService;

    @PostMapping("/save")
    public Result<Map<String, Object>> saveConfig(@RequestBody SysConfig config) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可操作");
        }
        boolean success = sysConfigService.saveOrUpdateConfig(config);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "保存成功");
            return Result.success(result);
        } else {
            return Result.error("保存失败");
        }
    }

    @PostMapping("/delete")
    public Result<Map<String, Object>> deleteConfig(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可操作");
        }
        Long id = ((Number) params.get("id")).longValue();
        boolean success = sysConfigService.deleteConfig(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "删除成功");
            return Result.success(result);
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/list")
    public Result<List<SysConfig>> getConfigList() {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            return Result.error(403, "无权限访问，仅管理员可查看");
        }
        List<SysConfig> list = sysConfigService.getAllConfigs();
        return Result.success(list);
    }

    @GetMapping("/get")
    public Result<SysConfig> getConfigByKey(@RequestParam String key) {
        SysConfig config = sysConfigService.getByKey(key);
        return Result.success(config);
    }
}
