package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.dto.AuthRequest;
import cn.srw.springbootedupro.dto.AuthResponse;
import cn.srw.springbootedupro.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    
    AuthResponse authenticate(AuthRequest request);
} 