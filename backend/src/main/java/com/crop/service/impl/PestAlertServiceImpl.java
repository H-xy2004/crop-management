package com.crop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crop.entity.PestAlert;
import com.crop.mapper.PestAlertMapper;
import com.crop.service.PestAlertService;
import org.springframework.stereotype.Service;

@Service
public class PestAlertServiceImpl extends ServiceImpl<PestAlertMapper, PestAlert> implements PestAlertService {
}
