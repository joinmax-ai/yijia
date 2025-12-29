package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.admin.SysConfigDao;
import com.yijia.shopping.entity.admin.mysql.SysConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysConfigService extends ServiceImpl<SysConfigDao, SysConfig> {

    public String getConfigValue(String configKey) {
        SysConfig config = lambdaQuery().eq(SysConfig::getConfigKey, configKey).one();
        return config != null ? config.getConfigValue() : "";
    }

    public SysConfig getByConfigKey(String configKey) {
        return lambdaQuery().eq(SysConfig::getConfigKey, configKey).one();
    }

    /**
     * 根据配置Key更新配置值
     */
    public boolean updateConfigValue(String configKey, String configValue) {
        SysConfig config = getByConfigKey(configKey);
        if (config != null) {
            config.setConfigValue(configValue);
            return updateById(config);
        } else {
            // 配置不存在则新建
            SysConfig newConfig = new SysConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setConfigName(configKey); // 默认名称
            newConfig.setConfigType(1); // 系统内置
            return save(newConfig);
        }
    }
}
