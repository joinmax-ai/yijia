package com.yijia.shopping.common.aspect;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.security.StpAdminUtil;
import com.alibaba.fastjson2.JSON;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.util.IpUtils;
import com.yijia.shopping.common.util.MongoUtils;
import com.yijia.shopping.common.util.UserAgentUtils;
import com.yijia.shopping.entity.admin.mongo.SysAccessLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogAspect {

    private final MongoUtils mongoUtils;

    /** 用于记录请求开始时间 */
    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    /** 用于存储当前日志对象 */
    private static final ThreadLocal<SysAccessLog> ACCESS_LOG = new ThreadLocal<>();

    /**
     * 切入点：款带有@Log注解的方法
     */
    @Pointcut("@annotation(com.yijia.shopping.common.annotation.Log)")
    public void logPointcut() {
    }

    /**
     * 前置通知
     */
    @Before("logPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        START_TIME.set(System.currentTimeMillis());

        // 创建日志对象
        SysAccessLog accessLog = new SysAccessLog();
        accessLog.setOperateTime(LocalDateTime.now());

        try {
            // 获取请求信息
            HttpServletRequest request = getRequest();
            if (request != null) {
                accessLog.setRequestUrl(request.getRequestURI());
                accessLog.setRequestMethod(request.getMethod());
                accessLog.setRequestIp(IpUtils.getIpAddr(request));
                accessLog.setBrowserName(UserAgentUtils.getBrowserName(request));
                accessLog.setOsName(UserAgentUtils.getOsName(request));
                accessLog.setDeviceName(UserAgentUtils.getDeviceName(request));
                accessLog.setIsMobile(UserAgentUtils.isMobile(request));
            }

            // 获取注解信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Log logAnnotation = method.getAnnotation(Log.class);

            if (logAnnotation != null) {
                accessLog.setTitle(logAnnotation.title());
                accessLog.setLogType(logAnnotation.type().getCode());

                // 保存请求参数
                if (logAnnotation.saveParams()) {
                    accessLog.setRequestParams(getParams(joinPoint));
                }
            }

            // 获取类和方法名
            accessLog.setClassName(joinPoint.getTarget().getClass().getName());
            accessLog.setMethodName(method.getName());

            // 获取当前用户
            try {
                // 先尝试获取Admin信息
                if (StpAdminUtil.isLogin()) {
                    accessLog.setUserId(StpAdminUtil.getLoginIdAsLong());
                    Object loginInfo = StpAdminUtil.getTokenSession().get("userInfo");
                    if (loginInfo != null) {
                       String username = JSON.parseObject(JSON.toJSONString(loginInfo)).getString("username");
                       accessLog.setUsername(username);
                    }
                } 
                // 再尝试获取Member信息
                else if (StpMemberUtil.isLogin()) {
                    accessLog.setUserId(StpMemberUtil.getLoginIdAsLong());
                    // Member通常没有userInfo session，或者结构不同，这里简单处理
                    accessLog.setUsername("Member-" + StpMemberUtil.getLoginId());
                }
            } catch (Exception e) {
                // 忽略未登录异常
            }

            ACCESS_LOG.set(accessLog);
        } catch (Exception e) {
            log.error("日志切面前置处理异常", e);
        }
    }

    /**
     * 返回后通知
     */
    @AfterReturning(pointcut = "logPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            SysAccessLog accessLog = ACCESS_LOG.get();
            if (accessLog == null) {
                return;
            }

            // 计算耗时
            Long startTime = START_TIME.get();
            if (startTime != null) {
                accessLog.setCostTime(System.currentTimeMillis() - startTime);
            }

            // 设置状态为成功
            accessLog.setStatus(1);

            // 保存响应结果
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Log logAnnotation = method.getAnnotation(Log.class);
            if (logAnnotation != null && logAnnotation.saveResult() && result != null) {
                String resultStr = JSON.toJSONString(result);
                // 限制长度
                if (resultStr.length() > 2000) {
                    resultStr = resultStr.substring(0, 2000) + "...";
                }
                accessLog.setResponseResult(resultStr);
            }

            // 异步保存日志
            saveLog(accessLog);
        } finally {
            cleanup();
        }
    }

    /**
     * 异常通知
     */
    @AfterThrowing(pointcut = "logPointcut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Throwable e) {
        try {
            SysAccessLog accessLog = ACCESS_LOG.get();
            if (accessLog == null) {
                return;
            }

            // 计算耗时
            Long startTime = START_TIME.get();
            if (startTime != null) {
                accessLog.setCostTime(System.currentTimeMillis() - startTime);
            }

            // 设置状态为失败
            accessLog.setStatus(0);

            // 记录错误信息
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500) + "...";
            }
            accessLog.setErrorMsg(errorMsg);

            // 异步保存日志
            saveLog(accessLog);
        } finally {
            cleanup();
        }
    }

    /**
     * 异步保存日志
     */
    @Async
    public void saveLog(SysAccessLog accessLog) {
        try {
            // 生成自增ID
            Long seqId = mongoUtils.getNextSequence("sys_access_log");
            accessLog.setSeqId(seqId);

            // 保存到MongoDB
            mongoUtils.save(accessLog);
            log.debug("保存访问日志成功: {}", accessLog.getTitle());
        } catch (Exception e) {
            log.error("保存访问日志失败", e);
        }
    }

    /**
     * 获取请求参数
     */
    private String getParams(JoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();

            if (paramNames == null || args == null || paramNames.length == 0) {
                return null;
            }

            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < paramNames.length; i++) {
                Object arg = args[i];
                // 跳过不可序列化的对象
                if (arg != null && !isIgnoredType(arg)) {
                    params.put(paramNames[i], arg);
                }
            }

            String paramsStr = JSON.toJSONString(params);
            // 限制长度
            if (paramsStr.length() > 2000) {
                paramsStr = paramsStr.substring(0, 2000) + "...";
            }
            return paramsStr;
        } catch (Exception e) {
            log.debug("获取请求参数失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 判断是否是需要忽略的类型
     */
    private boolean isIgnoredType(Object obj) {
        String className = obj.getClass().getName();
        return className.contains("HttpServletRequest")
                || className.contains("HttpServletResponse")
                || className.contains("MultipartFile")
                || className.contains("BindingResult");
    }

    /**
     * 获取当前请求
     */
    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
                    .getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 清理ThreadLocal
     */
    private void cleanup() {
        START_TIME.remove();
        ACCESS_LOG.remove();
    }
}
