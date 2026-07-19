package com.crop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crop.entity.GrowthRecord;
import com.crop.mapper.GrowthRecordMapper;
import com.crop.service.GrowthRecordService;
import org.springframework.stereotype.Service;

@Service
public class GrowthRecordServiceImpl extends ServiceImpl<GrowthRecordMapper, GrowthRecord> implements GrowthRecordService {
}
