package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.dto.StatisticsResponse;
import cn.srw.springbootedupro.entity.User;

import java.time.LocalDateTime;

public interface StatisticsService {
    StatisticsResponse getUserStatistics(User user);
    
    StatisticsResponse getUserStatisticsBetween(User user, LocalDateTime start, LocalDateTime end);
}