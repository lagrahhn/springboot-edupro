### HikariCP 连接池经验总结

1. **基本配置**：
   - **数据源配置**：确保正确配置数据源，包括数据库 URL、用户名和密码。
   - **连接池大小**：
     - `maximum-pool-size`：设置连接池的最大连接数，通常根据应用的并发需求进行调整。
     - `minimum-idle`：设置连接池中最小的空闲连接数，以确保在高负载时能够快速响应。

2. **连接超时设置**：
   - **`connection-timeout`**：设置获取连接的超时时间，避免长时间等待。
   - **`max-lifetime`**：设置连接的最大生命周期，建议设置为比数据库的连接超时值稍短，以避免连接在使用前被关闭。

3. **连接验证**：
   - **启用连接测试**：
     - `test-connection-on-borrow`：在从连接池获取连接时验证其有效性。
     - `validation-timeout`：设置连接验证的超时时间，确保快速反馈。
   - **`test-connection-on-idle`**：在空闲时验证连接，确保连接在使用前是有效的。

4. **性能优化**：
   - **监控连接池状态**：定期监控连接池的状态，包括活动连接数、空闲连接数和等待连接数，以便及时调整配置。
   - **使用连接池的日志**：启用 HikariCP 的日志记录，帮助识别连接问题和性能瓶颈。

5. **常见问题及解决方案**：
   - **连接验证失败**：如果出现“连接已关闭”或“无法验证连接”的警告，考虑缩短 `max-lifetime` 和增加 `connectionTimeout`。
   - **连接超时**：如果出现连接超时错误，检查数据库的连接超时设置，并确保网络连接稳定。
   - **Socket 超时**：如果出现 `SocketTimeoutException`，可能是由于网络问题或数据库响应缓慢，需检查网络和数据库性能。

我的常用配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost/test?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      connection-timeout: 30000 # 连接超时时间 30秒
      maximum-pool-size: 10 # 最大连接数
      minimum-idle: 5 # 最小空闲连接数
      max-lifetime: 1800000 # 连接最大存活时间
      pool-name: springHikariCP # 连接池名称
      auto-commit: true # 自动提交
      connection-test-query: SELECT 1 # 连接测试语句
      validation-timeout: 5000 # 连接验证超时时间
      test-connection-on-borrow: true # 连接测试
      test-connection-on-idle: true # 空闲连接测试
      idle-timeout: 600000 # 空闲连接超时时间
```
