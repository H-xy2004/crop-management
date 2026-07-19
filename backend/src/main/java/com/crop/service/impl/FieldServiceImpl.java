package com.crop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crop.entity.Field;
import com.crop.mapper.FieldMapper;
import com.crop.service.FieldService;
import org.springframework.stereotype.Service;

@Service
public class FieldServiceImpl extends ServiceImpl<FieldMapper, Field> implements FieldService {
}
