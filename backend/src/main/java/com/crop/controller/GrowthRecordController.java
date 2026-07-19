package com.crop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crop.dto.Result;
import com.crop.entity.GrowthRecord;
import com.crop.service.GrowthRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/growth")
public class GrowthRecordController {

    private final GrowthRecordService growthRecordService;

    public GrowthRecordController(GrowthRecordService growthRecordService) {
        this.growthRecordService = growthRecordService;
    }

    @GetMapping("/list")
    public Result<List<GrowthRecord>> list(@RequestParam(required = false) Long fieldId) {
        LambdaQueryWrapper<GrowthRecord> wrapper = new LambdaQueryWrapper<>();
        if (fieldId != null) {
            wrapper.eq(GrowthRecord::getFieldId, fieldId);
        }
        wrapper.orderByDesc(GrowthRecord::getRecordDate);
        return Result.success(growthRecordService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result<GrowthRecord> getById(@PathVariable Long id) {
        return Result.success(growthRecordService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody GrowthRecord record) {
        growthRecordService.save(record);
        return Result.success(record);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody GrowthRecord record) {
        growthRecordService.updateById(record);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        growthRecordService.removeById(id);
        return Result.success();
    }
}
