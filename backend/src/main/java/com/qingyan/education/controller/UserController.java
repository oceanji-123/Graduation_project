package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.dto.LoginDTO;
import com.qingyan.education.dto.RegisterDTO;
import com.qingyan.education.entity.SysUser;
import com.qingyan.education.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterDTO registerDTO) {
        if (registerDTO.getRole() == null || registerDTO.getRole() < 0 || registerDTO.getRole() > 2) {
            return Result.error(400, "角色参数无效，只能为0(学生)/1(老师)/2(管理员)");
        }

        boolean success = sysUserService.register(registerDTO);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "注册成功");
            return Result.success(result);
        } else {
            return Result.error(400, "用户名已存在");
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Map<String, Object> result = sysUserService.login(loginDTO);
        if (result != null) {
            return Result.success(result);
        } else {
            return Result.error(400, "用户名或密码错误");
        }
    }

    @GetMapping("/user/info")
    public Result<Map<String, Object>> getUserInfo() {
        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }

        SysUser sysUser = sysUserService.getUserById(Long.parseLong(userId));
        if (sysUser == null) {
            return Result.error(404, "用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", sysUser.getId());
        result.put("username", sysUser.getUsername());
        result.put("role", sysUser.getRole());
        result.put("realName", sysUser.getRealName());

        return Result.success(result);
    }
}