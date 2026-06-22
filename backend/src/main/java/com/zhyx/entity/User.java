package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user")
public class User {
    @TableId
    private String userId;
    private String account;
    private String password;
    private String role;
    private String boxId;
    private String status;
}
