package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.admin.SysConfigDao;
import com.yijia.shopping.entity.admin.SysConfig;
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
}
