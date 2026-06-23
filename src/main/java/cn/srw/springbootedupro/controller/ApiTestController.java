package cn.srw.springbootedupro.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api-test")
public class ApiTestController {
    
    /**
     * 显示API测试页面
     */
    @GetMapping
    public String showApiTestPage() {
        return "api-test";
    }
} 