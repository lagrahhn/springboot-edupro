package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.dto.UserDto;
import cn.srw.springbootedupro.entity.User;

public interface UserService {
    User registerUser(String username, String password, String email, String phone);
    
    User getUserById(Long id);
    
    User getUserByUsername(String username);
    
    User updateUser(Long id, UserDto userDto);
    
    boolean isUsernameExists(String username);
    
    boolean isEmailExists(String email);
    
    boolean isPhoneExists(String phone);
} 