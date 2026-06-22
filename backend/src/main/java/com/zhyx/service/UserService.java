package com.zhyx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhyx.entity.User;

public interface UserService extends IService<User> {
    User login(String account, String password, String role);
}
