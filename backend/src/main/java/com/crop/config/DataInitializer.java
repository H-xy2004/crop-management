package com.crop.config;

import com.crop.entity.*;
import com.crop.service.*;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("h2")
public class DataInitializer {

    private final FieldService fieldService;
    private final GrowthRecordService growthRecordService;
    private final PestAlertService pestAlertService;
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(FieldService fieldService, GrowthRecordService growthRecordService,
                           PestAlertService pestAlertService, UserService userService,
                           BCryptPasswordEncoder passwordEncoder) {
        this.fieldService = fieldService;
        this.growthRecordService = growthRecordService;
        this.pestAlertService = pestAlertService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        if (userService.count() > 0) return;

        // Create admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("管理员");
        admin.setPhone("13800000000");
        admin.setRole("管理员");
        admin.setStatus("正常");
        userService.save(admin);

        // Create fields
        String[][] fieldData = {
            {"东区一号田", "广西南宁市武鸣区东区", "2.5", "壤土", "水稻", "生长期", "灌溉系统完善"},
            {"东区二号田", "广西南宁市武鸣区东区", "1.8", "砂壤土", "玉米", "苗期", "露天种植"},
            {"西区试验田", "广西南宁市武鸣区西区", "3.0", "黏土", "甘蔗", "生长期", "重点试验区"},
            {"南区果园", "广西南宁市武鸣区南区", "5.0", "砂土", "柑橘", "成熟期", "滴灌系统"},
            {"北区大棚A", "广西南宁市武鸣区北区", "0.8", "壤土", "番茄", "苗期", "温室大棚"},
            {"北区大棚B", "广西南宁市武鸣区北区", "1.2", "壤土", "黄瓜", "生长期", "温室大棚"},
        };
        for (String[] d : fieldData) {
            Field f = new Field();
            f.setUserId(1L);
            f.setName(d[0]); f.setLocation(d[1]);
            f.setArea(new BigDecimal(d[2])); f.setSoilType(d[3]);
            f.setCrop(d[4]); f.setStage(d[5]); f.setNote(d[6]);
            fieldService.save(f);
        }

        // Create growth records
        Object[][] recData = {
            {1L, "水稻", "生长期", 68, "深绿", 72, "复合肥15kg", "灌溉1次", "长势良好，叶色浓绿", "2026-06-25"},
            {1L, "水稻", "生长期", 55, "深绿", 68, "尿素10kg", "灌溉1次", "开始拔节", "2026-06-20"},
            {1L, "水稻", "苗期", 35, "嫩绿", 75, "复合肥8kg", "灌溉2次", "秧苗返青良好", "2026-06-15"},
            {2L, "玉米", "苗期", 22, "嫩绿", 65, "-", "灌溉1次", "三叶一心", "2026-06-10"},
            {3L, "甘蔗", "生长期", 120, "深绿", 60, "复合肥20kg", "灌溉1次", "蔗茎粗壮", "2026-06-05"},
            {4L, "柑橘", "成熟期", 180, "深绿", 55, "钾肥5kg", "滴灌1次", "果实开始着色", "2026-05-28"},
        };
        for (Object[] d : recData) {
            GrowthRecord r = new GrowthRecord();
            r.setFieldId((Long)d[0]); r.setCrop((String)d[1]); r.setStage((String)d[2]);
            r.setHeight(BigDecimal.valueOf((Integer)d[3])); r.setLeafColor((String)d[4]);
            r.setSoilHumidity((Integer)d[5]); r.setFertilizer((String)d[6]);
            r.setIrrigation((String)d[7]); r.setNote((String)d[8]);
            r.setRecordDate(LocalDate.parse((String)d[9]));
            growthRecordService.save(r);
        }

        // Create pest alerts
        Object[][] pestData = {
            {1L, "水稻", "部分叶片出现褐色斑点，叶尖发黄枯萎，疑似稻瘟病初期症状。受害面积约5%，集中在田块东南角。", "中度", "处理中", "管理员", "已喷洒三环唑", "2026-06-24"},
            {5L, "番茄", "幼苗茎基部出现水渍状病斑，部分苗株倒伏，疑似猝倒病。", "重度", "待处理", "管理员", "等待处置", "2026-06-23"},
            {2L, "玉米", "心叶出现排孔状食痕，叶片边缘有虫蛀痕迹，疑似玉米螟危害。", "轻度", "已解决", "管理员", "已施药处理", "2026-06-20"},
            {3L, "甘蔗", "叶片表面出现白色粉末物，部分叶片卷曲变形，疑似白粉病。", "中度", "处理中", "管理员", "已喷洒硫磺悬浮剂", "2026-06-22"},
        };
        for (Object[] d : pestData) {
            PestAlert p = new PestAlert();
            p.setFieldId((Long)d[0]); p.setCrop((String)d[1]); p.setSymptom((String)d[2]);
            p.setSeverity((String)d[3]); p.setStatus((String)d[4]); p.setReporter((String)d[5]);
            p.setProgress((String)d[6]); p.setReportDate(LocalDate.parse((String)d[7]));
            pestAlertService.save(p);
        }
    }
}
