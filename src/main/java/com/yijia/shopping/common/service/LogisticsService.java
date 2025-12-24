package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * 快递100物流查询服务
 * 文档: https://api.kuaidi100.com/document/
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsService {

    @Value("${logistics.kuaidi100.key:}")
    private String key;

    @Value("${logistics.kuaidi100.customer:}")
    private String customer;

    @Value("${logistics.kuaidi100.url:https://poll.kuaidi100.com/poll/query.do}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 查询物流信息
     * 
     * @param expressCode 快递公司编码( shunfeng, yuantong, zhongtong)
     * @param expressNo   快递单号
     * @return 物流跟踪信息
     */
    public LogisticsResult query(String expressCode, String expressNo) {
        if (key == null || key.isEmpty() || customer == null || customer.isEmpty()) {
            // 返回模拟数据
            return getMockData(expressNo);
        }

        try {
            // 构建请求参数
            JSONObject param = new JSONObject();
            param.put("com", expressCode);
            param.put("num", expressNo);
            param.put("phone", ""); // 可选

            String paramStr = param.toJSONString();
            String sign = sign(paramStr + key + customer);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            String body = "customer=" + customer + "&sign=" + sign + "&param=" + paramStr;
            HttpEntity<String> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return parseResponse(response.getBody());
            }
        } catch (Exception e) {
            log.error("物流查询失败: {}", e.getMessage());
        }

        return getMockData(expressNo);
    }

    /**
     * 解析响应
     */
    private LogisticsResult parseResponse(String responseBody) {
        JSONObject json = JSON.parseObject(responseBody);
        LogisticsResult result = new LogisticsResult();
        result.setExpressNo(json.getString("nu"));
        result.setExpressCode(json.getString("com"));
        result.setStatus(json.getInteger("state"));

        JSONArray dataArray = json.getJSONArray("data");
        if (dataArray != null) {
            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                LogisticsTrace trace = new LogisticsTrace();
                trace.setTime(item.getString("time"));
                trace.setContext(item.getString("context"));
                result.getTraces().add(trace);
            }
        }

        return result;
    }

    /**
     * 获取模拟物流数据
     */
    private LogisticsResult getMockData(String expressNo) {
        LogisticsResult result = new LogisticsResult();
        result.setExpressNo(expressNo);
        result.setExpressCode("shunfeng");
        result.setStatus(3); // 已签收

        result.getTraces().add(new LogisticsTrace("2024-01-15 15:30:00", "已签收收，签收人：本人签收"));
        result.getTraces().add(new LogisticsTrace("2024-01-15 09:20:00", "快件正在派送中，请您准备签收"));
        result.getTraces().add(new LogisticsTrace("2024-01-15 06:15:00", "快件已到达北京朝阳分部"));
        result.getTraces().add(new LogisticsTrace("2024-01-14 18:00:00", "快件已发往【北京朝阳分部】"));
        result.getTraces().add(new LogisticsTrace("2024-01-14 12:30:00", "快件已到达上海转运中心"));
        result.getTraces().add(new LogisticsTrace("2024-01-14 08:00:00", "快件已发往【上海转运中心"));
        result.getTraces().add(new LogisticsTrace("2024-01-13 20:00:00", "【深圳已收件，揽件员：张三】"));

        return result;
    }

    /**
     * MD5签名
     */
    private String sign(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().toUpperCase();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 物流查询结果
     */
    @Data
    public static class LogisticsResult {
        private String expressNo;
        private String expressCode;
        private Integer status; // 0在途1揽收 2疑难 3签收 4款5派件中 6款
        private List<LogisticsTrace> traces = new ArrayList<>();
    }

    /**
     * 物流跟踪信息
     */
    @Data
    public static class LogisticsTrace {
        private String time;
        private String context;

        public LogisticsTrace() {
        }

        public LogisticsTrace(String time, String context) {
            this.time = time;
            this.context = context;
        }
    }
}
