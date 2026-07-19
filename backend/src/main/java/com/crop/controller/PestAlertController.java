package com.crop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crop.dto.Result;
import com.crop.entity.PestAlert;
import com.crop.service.PestAlertService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pest")
public class PestAlertController {

    private final PestAlertService pestAlertService;

    public PestAlertController(PestAlertService pestAlertService) {
        this.pestAlertService = pestAlertService;
    }

    @GetMapping("/list")
    public Result<List<PestAlert>> list(@RequestParam(required = false) String status,
                                         @RequestParam(required = false) String severity) {
        LambdaQueryWrapper<PestAlert> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(PestAlert::getStatus, status);
        }
        if (severity != null && !severity.isEmpty()) {
            wrapper.eq(PestAlert::getSeverity, severity);
        }
        wrapper.orderByDesc(PestAlert::getReportDate);
        return Result.success(pestAlertService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result<PestAlert> getById(@PathVariable Long id) {
        return Result.success(pestAlertService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody PestAlert alert, HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        alert.setReporter(username);
        pestAlertService.save(alert);
        return Result.success(alert);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody PestAlert alert) {
        pestAlertService.updateById(alert);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        pestAlertService.removeById(id);
        return Result.success();
    }
}
