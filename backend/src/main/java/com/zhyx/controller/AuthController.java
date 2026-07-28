package com.zhyx.controller;

import com.zhyx.common.Result;
import com.zhyx.entity.User;
import com.zhyx.security.JwtUtil;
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

    @Autowired
    private JwtUtil jwtUtil;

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
            String token = jwtUtil.generateToken(user.getUserId(), user.getAccount(), user.getRole(), user.getBoxId());
            Map<String, Object> data = new HashMap<>();
            // Hide password before returning
            user.setPassword("******");
            data.put("user", user);
            data.put("token", token);
            return Result.success(data);
        }
        return Result.error("账号或密码错误");
    }
}
