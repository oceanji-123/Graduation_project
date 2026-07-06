package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qingyan.education.entity.SysConfig;
import com.qingyan.education.mapper.SysConfigMapper;
import com.qingyan.education.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Override
    public boolean saveOrUpdateConfig(SysConfig config) {
        if (config.getId() != null) {
            return sysConfigMapper.updateById(config) > 0;
        }
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, config.getConfigKey());
        SysConfig existing = sysConfigMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setConfigValue(config.getConfigValue());
            existing.setDescription(config.getDescription());
            return sysConfigMapper.updateById(existing) > 0;
        }
        return sysConfigMapper.insert(config) > 0;
    }

    @Override
    public boolean deleteConfig(Long id) {
        return sysConfigMapper.deleteById(id) > 0;
    }

    @Override
    public SysConfig getByKey(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        return sysConfigMapper.selectOne(wrapper);
    }

    @Override
    public List<SysConfig> getAllConfigs() {
        return sysConfigMapper.selectList(null);
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        SysConfig config = getByKey(configKey);
        return config != null && config.getConfigValue() != null ? config.getConfigValue() : defaultValue;
    }
}
