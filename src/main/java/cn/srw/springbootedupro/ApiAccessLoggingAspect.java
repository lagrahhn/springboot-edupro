package cn.srw.springbootedupro;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.extern.slf4j.Slf4j;
import java.lang.reflect.Method;

@Aspect
@Component
@Slf4j
public class ApiAccessLoggingAspect {

    @Pointcut("execution(* cn.srw.springbootedupro.controller.*.*(..))")
    public void controllerMethods() {}

    @Before("controllerMethods()")
    public void logApiAccess(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取控制器类
        Class<?> controllerClass = signature.getDeclaringType();
        
        // 获取RequestMapping注解信息
        RequestMapping classMapping = controllerClass.getAnnotation(RequestMapping.class);
        String classPath = classMapping != null ? String.join("", classMapping.value()) : "";
        
        // 获取方法上的各种Mapping注解
        String methodPath = "";
        String httpMethod = "ALL";
        
        if (method.isAnnotationPresent(GetMapping.class)) {
            GetMapping mapping = method.getAnnotation(GetMapping.class);
            methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            httpMethod = "GET";
        } else if (method.isAnnotationPresent(PostMapping.class)) {
            PostMapping mapping = method.getAnnotation(PostMapping.class);
            methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            httpMethod = "POST";
        } else if (method.isAnnotationPresent(PutMapping.class)) {
            PutMapping mapping = method.getAnnotation(PutMapping.class);
            methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            httpMethod = "PUT";
        } else if (method.isAnnotationPresent(DeleteMapping.class)) {
            DeleteMapping mapping = method.getAnnotation(DeleteMapping.class);
            methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            httpMethod = "DELETE";
        } else if (method.isAnnotationPresent(RequestMapping.class)) {
            RequestMapping mapping = method.getAnnotation(RequestMapping.class);
            methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            httpMethod = mapping.method().length > 0 ? mapping.method()[0].name() : "ALL";
        }
        
        // 构建完整API路径
        String fullApiPath = classPath + methodPath;
        
        // 获取方法描述（可以从自定义注解或方法名中提取）
        String methodDescription = method.getName();
        
        // 记录日志
        log.info("API访问: {} [{}] - 功能: {}", fullApiPath, httpMethod, methodDescription);
    }
}
