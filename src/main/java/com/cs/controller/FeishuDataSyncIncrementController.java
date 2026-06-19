package com.cs.controller;

import com.cs.dto.FeishuDataSyncIncrementDto;
import com.cs.exception.CommonException;
import com.cs.service.FeishuDataSyncIncrementService;
import com.cs.vo.FeishuDataSyncIncrementVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 飞书数据同步增量字段控制器
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Slf4j
@RestController
@RequestMapping("/feishu/feishuDataSyncIncrement")
@Tag(name = "飞书数据同步增量字段管理", description = "飞书数据同步增量字段管理接口")
public class FeishuDataSyncIncrementController {

    @Autowired
    private FeishuDataSyncIncrementService feishuDataSyncIncrementService;

    @GetMapping("/list/{feishuDataSyncId}")
    @Operation(summary = "获取增量字段列表", description = "根据同步任务ID获取增量字段列表")
    public List<FeishuDataSyncIncrementVO> getListBySyncId(
            @Parameter(description = "同步任务ID") @PathVariable Long feishuDataSyncId) throws CommonException {
        return feishuDataSyncIncrementService.getListBySyncId(feishuDataSyncId);
    }

    @PostMapping("/save")
    @Operation(summary = "保存增量字段配置", description = "保存增量字段配置")
    public boolean saveIncrementFields(@RequestBody FeishuDataSyncIncrementDto dto) throws CommonException {
        return feishuDataSyncIncrementService.saveIncrementFields(dto);
    }

    @DeleteMapping("/delete/{feishuDataSyncId}")
    @Operation(summary = "删除增量字段配置", description = "删除同步任务的所有增量字段配置")
    public boolean deleteBySyncId(
            @Parameter(description = "同步任务ID") @PathVariable Long feishuDataSyncId) throws CommonException {
        return feishuDataSyncIncrementService.deleteBySyncId(feishuDataSyncId);
    }
}