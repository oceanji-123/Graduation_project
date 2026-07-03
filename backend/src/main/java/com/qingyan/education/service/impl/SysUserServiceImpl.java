package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qingyan.education.dto.LoginDTO;
import com.qingyan.education.dto.RegisterDTO;
import com.qingyan.education.entity.SysUser;
import com.qingyan.education.mapper.SysUserMapper;
import com.qingyan.education.service.SysUserService;
import com.qingyan.education.util.JwtUtil;
import cn.hutool.crypto.digest.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public boolean register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        SysUser existingUser = sysUserMapper.selectOne(wrapper);
        if (existingUser != null) {
            return false;
        }

        SysUser sysUser = new SysUser();
        sysUser.setUsername(registerDTO.getUsername());
        sysUser.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        sysUser.setRole(registerDTO.getRole());
        sysUser.setStatus(1);

        return sysUserMapper.insert(sysUser) > 0;
    }

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        SysUser sysUser = sysUserMapper.selectOne(wrapper);

        if (sysUser == null || !BCrypt.checkpw(loginDTO.getPassword(), sysUser.getPassword())) {
            return null;
        }

        String token = JwtUtil.generateToken(sysUser.getId().toString(), sysUser.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", sysUser.getId());
        result.put("username", sysUser.getUsername());
        result.put("role", sysUser.getRole());
        result.put("realName", sysUser.getRealName());

        return result;
    }

    @Override
    public SysUser getUserById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Override
    public SysUser getUserByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return sysUserMapper.selectOne(wrapper);
    }
}