package com.qingyan.education.service;

import com.qingyan.education.entity.SysConfig;

import java.util.List;

public interface SysConfigService {

    boolean saveOrUpdateConfig(SysConfig config);

    boolean deleteConfig(Long id);

    SysConfig getByKey(String configKey);

    List<SysConfig> getAllConfigs();

    String getConfigValue(String configKey, String defaultValue);
}
