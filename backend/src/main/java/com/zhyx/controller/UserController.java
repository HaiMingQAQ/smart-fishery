package com.zhyx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhyx.common.Result;
import com.zhyx.entity.User;
import com.zhyx.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<List<User>> list() {
        List<User> users = userService.list();
        // 隐藏密码
        users.forEach(u -> u.setPassword("******"));
        return Result.success(users);
    }

    @PostMapping
    public Result<String> create(@RequestBody User user) {
        if (user.getAccount() == null || user.getAccount().isEmpty())
            return Result.error("账号不能为空");
        long existed = userService.count(
            new LambdaQueryWrapper<User>().eq(User::getAccount, user.getAccount())
        );
        if (existed > 0) return Result.error("账号已存在");
        user.setUserId(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        if (user.getPassword() == null || user.getPassword().isEmpty())
            user.setPassword("123456");
        if (user.getStatus() == null) user.setStatus("正常");
        userService.save(user);
        return Result.success("用户创建成功");
    }

    @PutMapping("/{userId}")
    public Result<String> update(@PathVariable String userId, @RequestBody User user) {
        User existing = userService.getById(userId);
        if (existing == null) return Result.error("用户不存在");
        user.setUserId(userId);
        // 不更新密码（除非明确传入）
        if ("******".equals(user.getPassword()) || user.getPassword() == null)
            user.setPassword(existing.getPassword());
        userService.updateById(user);
        return Result.success("用户信息已更新");
    }

    @DeleteMapping("/{userId}")
    public Result<String> delete(@PathVariable String userId) {
        if (userService.getById(userId) == null) return Result.error("用户不存在");
        userService.removeById(userId);
        return Result.success("用户已删除");
    }

    @PutMapping("/{userId}/status")
    public Result<String> toggleStatus(@PathVariable String userId, @RequestBody java.util.Map<String, String> body) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        user.setStatus(body.getOrDefault("status", "正常"));
        userService.updateById(user);
        return Result.success("状态已更新");
    }
}
