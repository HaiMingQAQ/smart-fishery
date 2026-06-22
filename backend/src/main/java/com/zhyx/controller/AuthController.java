package com.zhyx.controller;

import com.zhyx.common.Result;
import com.zhyx.entity.User;
import com.zhyx.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String account = loginForm.get("account");
        String password = loginForm.get("password");
        String role = loginForm.get("role");

        User user = userService.login(account, password, role);
        if (user != null) {
            if ("禁用".equals(user.getStatus())) {
                return Result.error("账号已禁用");
            }
            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            data.put("token", "mock-jwt-token-" + user.getUserId()); // 简化处理，实际应生成JWT
            return Result.success(data);
        }
        return Result.error("账号或密码错误");
    }
}
