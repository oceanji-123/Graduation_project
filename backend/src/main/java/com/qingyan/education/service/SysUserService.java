package com.qingyan.education.service;

import com.qingyan.education.dto.LoginDTO;
import com.qingyan.education.dto.RegisterDTO;
import com.qingyan.education.entity.SysUser;

import java.util.Map;

public interface SysUserService {

    boolean register(RegisterDTO registerDTO);

    Map<String, Object> login(LoginDTO loginDTO);

    SysUser getUserById(Long id);

    SysUser getUserByUsername(String username);
}