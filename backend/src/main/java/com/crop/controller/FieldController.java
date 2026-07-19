package com.crop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crop.dto.Result;
import com.crop.entity.Field;
import com.crop.service.FieldService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/field")
public class FieldController {

    private final FieldService fieldService;

    public FieldController(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    @GetMapping("/list")
    public Result<List<Field>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        List<Field> list;
        if ("管理员".equals(role)) {
            list = fieldService.list();
        } else {
            list = fieldService.list(new LambdaQueryWrapper<Field>().eq(Field::getUserId, userId));
        }
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Field> getById(@PathVariable Long id) {
        return Result.success(fieldService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Field field, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        field.setUserId(userId);
        fieldService.save(field);
        return Result.success(field);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Field field) {
        fieldService.updateById(field);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        fieldService.removeById(id);
        return Result.success();
    }
}
