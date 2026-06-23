package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.entity.UserOAuth;
import cn.srw.springbootedupro.repository.UserOAuthRepository;
import cn.srw.springbootedupro.repository.UserRepository;
import cn.srw.springbootedupro.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthService {
    
    private final UserRepository userRepository;
    private final UserOAuthRepository userOAuthRepository;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${oauth.wechat.app-id}")
    private String wechatAppId;
    
    @Value("${oauth.wechat.app-secret}")
    private String wechatAppSecret;
    
    @Value("${oauth.wechat.redirect-uri}")
    private String wechatRedirectUri;
    
    @Value("${oauth.qq.app-id}")
    private String qqAppId;
    
    @Value("${oauth.qq.app-secret}")
    private String qqAppSecret;
    
    @Value("${oauth.qq.redirect-uri}")
    private String qqRedirectUri;
    
    // 获取微信授权URL
    public String getWechatAuthUrl() {
        return "https://open.weixin.qq.com/connect/qrconnect" +
                "?appid=" + wechatAppId +
                "&redirect_uri=" + URLEncoder.encode(wechatRedirectUri, StandardCharsets.UTF_8) +
                "&response_type=code" +
                "&scope=snsapi_login" +
                "&state=" + UUID.randomUUID().toString();
    }
    
    // 处理微信回调
    @Transactional
    public Map<String, Object> handleWechatCallback(String code) {
        try {
            // 1. 获取访问令牌
            String tokenUrl = "https://api.weixin.qq.com/sns/oauth2/access_token" +
                    "?appid=" + wechatAppId +
                    "&secret=" + wechatAppSecret +
                    "&code=" + code +
                    "&grant_type=authorization_code";
            
            // 发送HTTP请求获取令牌
            JsonNode tokenResponse = sendHttpRequest(tokenUrl);
            
            String accessToken = tokenResponse.get("access_token").asText();
            String refreshToken = tokenResponse.get("refresh_token").asText();
            String openid = tokenResponse.get("openid").asText();
            long expiresIn = tokenResponse.get("expires_in").asLong();
            
            // 2. 获取用户信息
            String userInfoUrl = "https://api.weixin.qq.com/sns/userinfo" +
                    "?access_token=" + accessToken +
                    "&openid=" + openid;
            
            // 发送HTTP请求获取用户信息
            JsonNode userInfoResponse = sendHttpRequest(userInfoUrl);
            String nickname = userInfoResponse.get("nickname").asText();
            String headimgurl = userInfoResponse.has("headimgurl") ? userInfoResponse.get("headimgurl").asText() : "";
            
            // 3. 查找或创建用户
            UserOAuth userOAuth = userOAuthRepository.findByProviderTypeAndProviderUserId("wechat", openid);
            User user;
            
            if (userOAuth == null) {
                // 创建新用户
                user = new User();
                user.setUsername("wx_" + openid.substring(0, 8));
                user.setPassword(UUID.randomUUID().toString()); // 随机密码
                user.setEmail(openid + "@wechat.placeholder");
                user.setPhone(""); // 手机号可能需要后续完善
                userRepository.save(user);
                
                // 创建OAuth关联
                userOAuth = new UserOAuth();
                userOAuth.setId(UUID.randomUUID().toString());
                userOAuth.setUserId(user.getId());
                userOAuth.setProviderType("wechat");
                userOAuth.setProviderUserId(openid);
                userOAuth.setProviderUsername(nickname);
                userOAuth.setAccessToken(accessToken);
                userOAuth.setRefreshToken(refreshToken);
                userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
                userOAuth.setAvatar(headimgurl);
                userOAuthRepository.save(userOAuth);
            } else {
                // 更新现有OAuth信息
                userOAuth.setAccessToken(accessToken);
                userOAuth.setRefreshToken(refreshToken);
                userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
                userOAuth.setAvatar(headimgurl);
                userOAuth.setProviderUsername(nickname);
                userOAuthRepository.save(userOAuth);
                
                // 获取关联用户
                user = userRepository.findById(userOAuth.getUserId()).orElseThrow();
            }
            
            // 4. 生成JWT令牌
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            String jwtToken = jwtService.generateToken(userDetails);
            
            // 5. 返回用户信息和令牌
            Map<String, Object> result = new HashMap<>();
            result.put("token", jwtToken);
            result.put("user", user);
            return result;
        } catch (Exception e) {
            log.error("处理微信回调出错", e);
            throw new RuntimeException("处理微信授权失败: " + e.getMessage());
        }
    }
    
    // QQ登录相关方法
    public String getQQAuthUrl() {
        return "https://graph.qq.com/oauth2.0/authorize" +
                "?client_id=" + qqAppId +
                "&redirect_uri=" + URLEncoder.encode(qqRedirectUri, StandardCharsets.UTF_8) +
                "&response_type=code" +
                "&state=" + UUID.randomUUID().toString();
    }
    
    @Transactional
    public Map<String, Object> handleQQCallback(String code) {
        try {
            // 1. 获取访问令牌
            String tokenUrl = "https://graph.qq.com/oauth2.0/token" +
                    "?client_id=" + qqAppId +
                    "&client_secret=" + qqAppSecret +
                    "&code=" + code +
                    "&redirect_uri=" + URLEncoder.encode(qqRedirectUri, StandardCharsets.UTF_8) +
                    "&grant_type=authorization_code";
            
            // 发送HTTP请求获取令牌
            String tokenResponseStr = sendHttpRequestString(tokenUrl);
            
            // 解析访问令牌 (QQ返回格式: access_token=xxx&expires_in=xxx&refresh_token=xxx)
            Map<String, String> tokenMap = parseUrlParams(tokenResponseStr);
            String accessToken = tokenMap.get("access_token");
            String refreshToken = tokenMap.get("refresh_token");
            long expiresIn = Long.parseLong(tokenMap.get("expires_in"));
            
            // 2. 获取用户OpenID
            String openidUrl = "https://graph.qq.com/oauth2.0/me" +
                    "?access_token=" + accessToken;
            
            String openidResponseStr = sendHttpRequestString(openidUrl);
            // 解析JSON格式: callback( {"client_id":"xxx","openid":"xxx"} );
            String jsonStr = openidResponseStr.substring(openidResponseStr.indexOf("{"), openidResponseStr.lastIndexOf("}") + 1);
            JsonNode openidNode = objectMapper.readTree(jsonStr);
            String openid = openidNode.get("openid").asText();
            
            // 3. 获取用户信息
            String userInfoUrl = "https://graph.qq.com/user/get_user_info" +
                    "?access_token=" + accessToken +
                    "&oauth_consumer_key=" + qqAppId +
                    "&openid=" + openid;
            
            JsonNode userInfoNode = sendHttpRequest(userInfoUrl);
            String nickname = userInfoNode.get("nickname").asText();
            String figureurl = userInfoNode.has("figureurl_qq_1") ? userInfoNode.get("figureurl_qq_1").asText() : "";
            
            // 4. 查找或创建用户
            UserOAuth userOAuth = userOAuthRepository.findByProviderTypeAndProviderUserId("qq", openid);
            User user;
            
            if (userOAuth == null) {
                // 创建新用户
                user = new User();
                user.setUsername("qq_" + openid.substring(0, 8));
                user.setPassword(UUID.randomUUID().toString()); // 随机密码
                user.setEmail(openid + "@qq.placeholder");
                user.setPhone(""); // 手机号可能需要后续完善
                userRepository.save(user);
                
                // 创建OAuth关联
                userOAuth = new UserOAuth();
                userOAuth.setId(UUID.randomUUID().toString());
                userOAuth.setUserId(user.getId());
                userOAuth.setProviderType("qq");
                userOAuth.setProviderUserId(openid);
                userOAuth.setProviderUsername(nickname);
                userOAuth.setAccessToken(accessToken);
                userOAuth.setRefreshToken(refreshToken);
                userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
                userOAuth.setAvatar(figureurl);
                userOAuthRepository.save(userOAuth);
            } else {
                // 更新现有OAuth信息
                userOAuth.setAccessToken(accessToken);
                userOAuth.setRefreshToken(refreshToken);
                userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
                userOAuth.setAvatar(figureurl);
                userOAuthRepository.save(userOAuth);
                
                // 获取关联用户
                user = userRepository.findById(userOAuth.getUserId()).orElseThrow();
            }
            
            // 5. 生成JWT令牌
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            String jwtToken = jwtService.generateToken(userDetails);
            
            // 6. 返回用户信息和令牌
            Map<String, Object> result = new HashMap<>();
            result.put("token", jwtToken);
            result.put("user", user);
            return result;
        } catch (Exception e) {
            log.error("处理QQ回调出错", e);
            throw new RuntimeException("处理QQ授权失败: " + e.getMessage());
        }
    }
    
    // 小程序登录
    @Transactional
    public Map<String, Object> handleWechatMiniProgramLogin(String code) {
        try {
            // 1. 获取会话信息
            String url = "https://api.weixin.qq.com/sns/jscode2session" +
                    "?appid=" + wechatAppId +
                    "&secret=" + wechatAppSecret +
                    "&js_code=" + code +
                    "&grant_type=authorization_code";
            
            JsonNode response = sendHttpRequest(url);
            String openid = response.get("openid").asText();
            String sessionKey = response.get("session_key").asText();
            
            // 2. 查找或创建用户
            UserOAuth userOAuth = userOAuthRepository.findByProviderTypeAndProviderUserId("wechat_mini", openid);
            User user;
            
            if (userOAuth == null) {
                // 创建新用户
                user = new User();
                user.setUsername("wxmini_" + openid.substring(0, 8));
                user.setPassword(UUID.randomUUID().toString());
                user.setEmail(openid + "@wxmini.placeholder");
                user.setPhone(""); // 手机号可能需要后续完善
                userRepository.save(user);
                
                // 创建OAuth关联
                userOAuth = new UserOAuth();
                userOAuth.setId(UUID.randomUUID().toString());
                userOAuth.setUserId(user.getId());
                userOAuth.setProviderType("wechat_mini");
                userOAuth.setProviderUserId(openid);
                userOAuth.setAccessToken(sessionKey);
                userOAuth.setExpiresAt(LocalDateTime.now().plusDays(30)); // 会话有效期通常为30天
                userOAuthRepository.save(userOAuth);
            } else {
                // 更新会话密钥
                userOAuth.setAccessToken(sessionKey);
                userOAuth.setExpiresAt(LocalDateTime.now().plusDays(30));
                userOAuthRepository.save(userOAuth);
                
                // 获取关联用户
                user = userRepository.findById(userOAuth.getUserId()).orElseThrow();
            }
            
            // 3. 生成JWT令牌
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            String jwtToken = jwtService.generateToken(userDetails);
            
            // 4. 返回用户信息和令牌
            Map<String, Object> result = new HashMap<>();
            result.put("token", jwtToken);
            result.put("user", user);
            return result;
        } catch (Exception e) {
            log.error("处理微信小程序登录出错", e);
            throw new RuntimeException("微信小程序登录失败: " + e.getMessage());
        }
    }
    
    // 绑定第三方账号
    @Transactional
    public void bindOAuthAccount(String provider, String code, String token) {
        // 1. 从JWT令牌中提取用户名
        String username = jwtService.extractUsername(token.replace("Bearer ", ""));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 2. 根据提供商处理不同的OAuth流程
        switch (provider) {
            case "wechat":
                bindWechatAccount(user, code);
                break;
            case "qq":
                bindQQAccount(user, code);
                break;
            default:
                throw new RuntimeException("不支持的OAuth提供商: " + provider);
        }
    }
    
    // 解绑第三方账号
    @Transactional
    public void unbindOAuthAccount(String provider, String token) {
        // 1. 从JWT令牌中提取用户名
        String username = jwtService.extractUsername(token.replace("Bearer ", ""));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 2. 删除OAuth关联
        userOAuthRepository.deleteByUserIdAndProviderType(user.getId(), provider);
    }
    
    // 辅助方法：发送HTTP请求并解析JSON响应
    private JsonNode sendHttpRequest(String url) throws IOException, ParseException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                String content = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                return objectMapper.readTree(content);
            }
        }
    }
    
    // 辅助方法：发送HTTP请求并获取字符串响应
    private String sendHttpRequestString(String url) throws IOException, ParseException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            }
        }
    }
    
    // 辅助方法：解析URL参数
    private Map<String, String> parseUrlParams(String paramStr) {
        Map<String, String> result = new HashMap<>();
        String[] params = paramStr.split("&");
        for (String param : params) {
            String[] keyValue = param.split("=");
            if (keyValue.length == 2) {
                result.put(keyValue[0], keyValue[1]);
            }
        }
        return result;
    }
    
    // 辅助方法：绑定微信账号
    private void bindWechatAccount(User user, String code) {
        try {
            // 获取访问令牌
            String tokenUrl = "https://api.weixin.qq.com/sns/oauth2/access_token" +
                    "?appid=" + wechatAppId +
                    "&secret=" + wechatAppSecret +
                    "&code=" + code +
                    "&grant_type=authorization_code";
            
            JsonNode tokenResponse = sendHttpRequest(tokenUrl);
            
            String accessToken = tokenResponse.get("access_token").asText();
            String refreshToken = tokenResponse.get("refresh_token").asText();
            String openid = tokenResponse.get("openid").asText();
            long expiresIn = tokenResponse.get("expires_in").asLong();
            
            // 获取用户信息
            String userInfoUrl = "https://api.weixin.qq.com/sns/userinfo" +
                    "?access_token=" + accessToken +
                    "&openid=" + openid;
            
            JsonNode userInfoResponse = sendHttpRequest(userInfoUrl);
            String nickname = userInfoResponse.get("nickname").asText();
            String headimgurl = userInfoResponse.has("headimgurl") ? userInfoResponse.get("headimgurl").asText() : "";
            
            // 检查该微信账号是否已绑定其他用户
            UserOAuth existingOAuth = userOAuthRepository.findByProviderTypeAndProviderUserId("wechat", openid);
            if (existingOAuth != null && !existingOAuth.getUserId().equals(user.getId())) {
                throw new RuntimeException("该微信账号已绑定其他用户");
            }
            
            // 检查用户是否已绑定微信账号
            UserOAuth userOAuth = userOAuthRepository.findByUserIdAndProviderType(user.getId(), "wechat");
            
            if (userOAuth == null) {
                // 创建新的OAuth关联
                userOAuth = new UserOAuth();
                userOAuth.setId(UUID.randomUUID().toString());
                userOAuth.setUserId(user.getId());
                userOAuth.setProviderType("wechat");
                userOAuth.setProviderUserId(openid);
            }
            
            userOAuth.setProviderUsername(nickname);
            userOAuth.setAccessToken(accessToken);
            userOAuth.setRefreshToken(refreshToken);
            userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
            userOAuth.setAvatar(headimgurl);
            
            userOAuthRepository.save(userOAuth);
        } catch (Exception e) {
            log.error("绑定微信账号出错", e);
            throw new RuntimeException("绑定微信账号失败: " + e.getMessage());
        }
    }
    
    // 辅助方法：绑定QQ账号
    private void bindQQAccount(User user, String code) {
        try {
            // 获取访问令牌
            String tokenUrl = "https://graph.qq.com/oauth2.0/token" +
                    "?client_id=" + qqAppId +
                    "&client_secret=" + qqAppSecret +
                    "&code=" + code +
                    "&redirect_uri=" + URLEncoder.encode(qqRedirectUri, StandardCharsets.UTF_8) +
                    "&grant_type=authorization_code";
            
            String tokenResponseStr = sendHttpRequestString(tokenUrl);
            
            // 解析访问令牌
            Map<String, String> tokenMap = parseUrlParams(tokenResponseStr);
            String accessToken = tokenMap.get("access_token");
            String refreshToken = tokenMap.get("refresh_token");
            long expiresIn = Long.parseLong(tokenMap.get("expires_in"));
            
            // 获取用户OpenID
            String openidUrl = "https://graph.qq.com/oauth2.0/me" +
                    "?access_token=" + accessToken;
            
            String openidResponseStr = sendHttpRequestString(openidUrl);
            // 解析JSON格式: callback( {"client_id":"xxx","openid":"xxx"} );
            String jsonStr = openidResponseStr.substring(openidResponseStr.indexOf("{"), openidResponseStr.lastIndexOf("}") + 1);
            JsonNode openidNode = objectMapper.readTree(jsonStr);
            String openid = openidNode.get("openid").asText();
            
            // 获取用户信息
            String userInfoUrl = "https://graph.qq.com/user/get_user_info" +
                    "?access_token=" + accessToken +
                    "&oauth_consumer_key=" + qqAppId +
                    "&openid=" + openid;
            
            JsonNode userInfoNode = sendHttpRequest(userInfoUrl);
            String nickname = userInfoNode.get("nickname").asText();
            String figureurl = userInfoNode.has("figureurl_qq_1") ? userInfoNode.get("figureurl_qq_1").asText() : "";
            
            // 检查该QQ账号是否已绑定其他用户
            UserOAuth existingOAuth = userOAuthRepository.findByProviderTypeAndProviderUserId("qq", openid);
            if (existingOAuth != null && !existingOAuth.getUserId().equals(user.getId())) {
                throw new RuntimeException("该QQ账号已绑定其他用户");
            }
            
            // 检查用户是否已绑定QQ账号
            UserOAuth userOAuth = userOAuthRepository.findByUserIdAndProviderType(user.getId(), "qq");
            
            if (userOAuth == null) {
                // 创建新的OAuth关联
                userOAuth = new UserOAuth();
                userOAuth.setId(UUID.randomUUID().toString());
                userOAuth.setUserId(user.getId());
                userOAuth.setProviderType("qq");
                userOAuth.setProviderUserId(openid);
            }
            
            userOAuth.setProviderUsername(nickname);
            userOAuth.setAccessToken(accessToken);
            userOAuth.setRefreshToken(refreshToken);
            userOAuth.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
            userOAuth.setAvatar(figureurl);
            
            userOAuthRepository.save(userOAuth);
        } catch (Exception e) {
            log.error("绑定QQ账号出错", e);
            throw new RuntimeException("绑定QQ账号失败: " + e.getMessage());
        }
    }
}
