package com.crop.controller;

import com.crop.dto.Result;
import com.crop.entity.Field;
import com.crop.entity.GrowthRecord;
import com.crop.entity.PestAlert;
import com.crop.service.FieldService;
import com.crop.service.GrowthRecordService;
import com.crop.service.PestAlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final FieldService fieldService;
    private final GrowthRecordService growthRecordService;
    private final PestAlertService pestAlertService;

    public DashboardController(FieldService fieldService, GrowthRecordService growthRecordService, PestAlertService pestAlertService) {
        this.fieldService = fieldService;
        this.growthRecordService = growthRecordService;
        this.pestAlertService = pestAlertService;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("fieldCount", fieldService.count());
        stats.put("recordCount", growthRecordService.count());
        stats.put("pestCount", pestAlertService.count());
        stats.put("pendingPestCount", pestAlertService.lambdaQuery().eq(PestAlert::getStatus, "待处理").count());

        // 各阶段作物分布
        List<Field> fields = fieldService.list();
        Map<String, Long> stageDistribution = new HashMap<>();
        for (Field f : fields) {
            String stage = f.getStage() == null ? "未知" : f.getStage();
            stageDistribution.merge(stage, 1L, Long::sum);
        }
        stats.put("stageDistribution", stageDistribution);

        // 最近7条生长记录
        List<GrowthRecord> recentRecords = growthRecordService.lambdaQuery()
                .orderByDesc(GrowthRecord::getRecordDate).last("LIMIT 7").list();
        stats.put("recentRecords", recentRecords);

        return Result.success(stats);
    }
}
