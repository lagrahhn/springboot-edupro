package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.dto.UserDto;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.repository.UserRepository;
import cn.srw.springbootedupro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public User registerUser(String username, String password, String email, String phone) {
        // 检查用户名、邮箱、手机号是否已存在
        if (isUsernameExists(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        if (isEmailExists(email)) {
            throw new IllegalArgumentException("邮箱已存在");
        }
        
        if (isPhoneExists(phone)) {
            throw new IllegalArgumentException("手机号已存在");
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setPhone(phone);
        
        return userRepository.save(user);
    }
    
    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("用户不存在，ID: " + id));
    }
    
    @Override
    public User getUserByUsername(String username) {
        if ("anonymousUser".equals(username)) {
            // 对于匿名用户，返回一个虚拟的游客用户
            User guestUser = new User();
            guestUser.setId(0L);
            guestUser.setUsername("guest");
            guestUser.setEmail("guest@example.com");
            return guestUser;
        }
        
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("用户不存在: " + username));
    }
    
    @Override
    public User updateUser(Long id, UserDto userDto) {
        User user = getUserById(id);
        
        // 如果要更新用户名，先检查是否已存在
        if (userDto.getUsername() != null && !user.getUsername().equals(userDto.getUsername())) {
            if (isUsernameExists(userDto.getUsername())) {
                throw new IllegalArgumentException("用户名已存在");
            }
            user.setUsername(userDto.getUsername());
        }
        
        // 如果要更新邮箱，先检查是否已存在
        if (userDto.getEmail() != null && !user.getEmail().equals(userDto.getEmail())) {
            if (isEmailExists(userDto.getEmail())) {
                throw new IllegalArgumentException("邮箱已存在");
            }
            user.setEmail(userDto.getEmail());
        }
        
        // 如果要更新手机号，先检查是否已存在
        if (userDto.getPhone() != null && !user.getPhone().equals(userDto.getPhone())) {
            if (isPhoneExists(userDto.getPhone())) {
                throw new IllegalArgumentException("手机号已存在");
            }
            user.setPhone(userDto.getPhone());
        }
        
        return userRepository.save(user);
    }
    
    @Override
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Override
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    @Override
    public boolean isPhoneExists(String phone) {
        return userRepository.existsByPhone(phone);
    }
} 