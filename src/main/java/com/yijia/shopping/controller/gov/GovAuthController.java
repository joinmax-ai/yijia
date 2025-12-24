package com.yijia.shopping.controller.gov;

import com.yijia.shopping.common.model.GovResult;
import com.yijia.shopping.service.gov.GovTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 政府电子卖场授权接口 (7.2.1)
 * 提供给政府电子卖场获取访问令牌
 */
@RestController
@RequestMapping("/gov/api/auth")
@RequiredArgsConstructor
@Tag(name = "政府对接-授权接口", description = "7.2.1 授权访问令牌")
public class GovAuthController {

    private final GovTokenService govTokenService;

    /**
     * 7.2.1 授权访问令牌
     * 电子卖场获取电商平台的访问令牌
     */
    @PostMapping("/token")
    @Operation(summary = "7.2.1 授权访问令牌")
    public GovResult<Map<String, Object>> getToken(
            @RequestParam String appKey,
            @RequestParam String appSecret,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        // 验证appKey和appSecret
        if (!govTokenService.validateCredentials(appKey, appSecret)) {
            return GovResult.fail(5101, "appKey或appSecret错误");
        }

        // 生成访问令牌
        String accessToken = govTokenService.generateGovToken(appKey);

        Map<String, Object> result = new HashMap<>();
        result.put("access_token", accessToken);
        result.put("expires_in", govTokenService.getExpiresIn());

        return GovResult.success(result);
    }
}
