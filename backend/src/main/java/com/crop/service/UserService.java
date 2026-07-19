package com.crop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crop.entity.User;
import com.crop.dto.LoginDto;

public interface UserService extends IService<User> {
    User login(LoginDto loginDto);
    User register(LoginDto loginDto);
    User getByUsername(String username);
}
