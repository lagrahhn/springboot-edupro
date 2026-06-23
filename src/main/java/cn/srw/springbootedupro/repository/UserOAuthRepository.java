package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.UserOAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserOAuthRepository extends JpaRepository<UserOAuth, String> {
    
    // 根据提供商类型和提供商用户ID查找授权记录
    UserOAuth findByProviderTypeAndProviderUserId(String providerType, String providerUserId);
    
    // 根据用户ID和提供商类型查找授权记录
    UserOAuth findByUserIdAndProviderType(Long userId, String providerType);
    
    // 查找用户的所有第三方授权
    List<UserOAuth> findByUserId(Long userId);
    
    // 根据用户ID、提供商类型和提供商用户ID查找授权记录
    Optional<UserOAuth> findByUserIdAndProviderTypeAndProviderUserId(Long userId, String providerType, String providerUserId);
    
    // 删除用户的特定提供商授权
    void deleteByUserIdAndProviderType(Long userId, String providerType);
} 