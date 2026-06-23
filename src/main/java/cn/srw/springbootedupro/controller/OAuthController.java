package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.service.OAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.Map;

// OAuthController.java
@RestController
@RequestMapping("/api/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oauthService;

    // 获取微信登录URL
    @GetMapping("/wechat/auth-url")
    public ResponseEntity<?> getWechatAuthUrl() {
        String url = oauthService.getWechatAuthUrl();
        return ResponseEntity.ok(Collections.singletonMap("url", url));
    }

    // 微信登录回调
    @GetMapping("/wechat/callback")
    public ResponseEntity<?> wechatCallback(@RequestParam String code) {
        Map<String, Object> result = oauthService.handleWechatCallback(code);
        return ResponseEntity.ok(result);
    }

    // 获取QQ登录URL
    @GetMapping("/qq/auth-url")
    public ResponseEntity<?> getQQAuthUrl() {
        String url = oauthService.getQQAuthUrl();
        return ResponseEntity.ok(Collections.singletonMap("url", url));
    }

    // QQ登录回调
    @GetMapping("/qq/callback")
    public ResponseEntity<?> qqCallback(@RequestParam String code) {
        Map<String, Object> result = oauthService.handleQQCallback(code);
        return ResponseEntity.ok(result);
    }

    // 小程序微信登录
    @PostMapping("/wechat/mini-program")
    public ResponseEntity<?> wechatMiniProgramLogin(@RequestBody Map<String, String> params) {
        String code = params.get("code");
        Map<String, Object> result = oauthService.handleWechatMiniProgramLogin(code);
        return ResponseEntity.ok(result);
    }

    // 绑定第三方账号
    @PostMapping("/bind/{provider}")
    public ResponseEntity<?> bindOAuthAccount(
            @PathVariable String provider, 
            @RequestBody Map<String, String> params,
            @RequestHeader("Authorization") String token) {
        String code = params.get("code");
        oauthService.bindOAuthAccount(provider, code, token);
        return ResponseEntity.ok().build();
    }

    // 解绑第三方账号
    @DeleteMapping("/unbind/{provider}")
    public ResponseEntity<?> unbindOAuthAccount(
            @PathVariable String provider,
            @RequestHeader("Authorization") String token) {
        oauthService.unbindOAuthAccount(provider, token);
        return ResponseEntity.ok().build();
    }
}
