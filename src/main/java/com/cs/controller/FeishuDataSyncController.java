package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.dto.FeishuDataSyncIncrementDto;
import com.cs.entity.FeishuDataSync;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuDataSyncMapper;
import com.cs.param.FeishuDataSyncPageParam;
import com.cs.param.FeishuDataSyncParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuDataSyncIncrementService;
import com.cs.service.FeishuDataSyncService;
import com.cs.vo.FeishuDataSyncVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 飞书数据同步任务管理控制器
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Slf4j
@RestController
@RequestMapping("/feishu/feishuDataSync")
@Tag(name = "飞书数据同步任务管理")
public class FeishuDataSyncController {

    @Autowired
    private FeishuDataSyncService feishuDataSyncService;

    @Autowired
    private FeishuDataSyncIncrementService feishuDataSyncIncrementService;

    @Autowired
    private FeishuDataSyncMapper feishuDataSyncMapper;

    @PostMapping("/pageList")
    @Operation(summary = "分页查询数据同步任务列表")
    public RespResult<IPage<FeishuDataSyncVO>> pageList(@RequestBody FeishuDataSyncPageParam param) throws CommonException {
        return RespResult.success(feishuDataSyncService.pageList(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询数据同步任务详情")
    public RespResult<FeishuDataSyncVO> detail(
            @Parameter(description = "任务ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataSyncService.getDetailById(id));
    }

    @PostMapping("/saveOrUpdate")
    @Operation(summary = "保存或更新数据同步任务")
    @Transactional(rollbackFor = Exception.class)
    public RespResult<Boolean> saveOrUpdate(@RequestBody FeishuDataSyncParam param) throws CommonException {
        try {
            // 1. 先保存或更新同步任务基本信息
            Boolean result = feishuDataSyncService.saveOrUpdate(param);
            if (!result) {
                return RespResult.failure("保存同步任务失败");
            }

            // 2. 获取同步任务ID（新增时从service返回，更新时使用param中的id）
            Long feishuDataSyncId;
            if (param.getId() != null) {
                // 更新模式，使用传入的ID
                feishuDataSyncId = param.getId();
            } else {
                // 新增模式，需要查询刚插入的记录获取ID
                // 这里假设syncName是唯一的，通过syncName查询获取ID
                FeishuDataSync insertedEntity = feishuDataSyncMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FeishuDataSync>()
                        .eq(FeishuDataSync::getSyncName, param.getSyncName())
                        .orderByDesc(FeishuDataSync::getCreateTime)
                        .last("LIMIT 1")
                );
                feishuDataSyncId = insertedEntity != null ? insertedEntity.getId() : null;
            }

            if (feishuDataSyncId == null) {
                log.warn("无法获取同步任务ID，跳过增量字段保存");
                return RespResult.success(result);
            }

            // 3. 保存增量字段配置
            if (param.getIncrementFields() != null && !param.getIncrementFields().isEmpty()) {
                // 构建增量字段DTO
                FeishuDataSyncIncrementDto incrementDto = new FeishuDataSyncIncrementDto();
                incrementDto.setFeishuDataSyncId(feishuDataSyncId);

                // 转换增量字段参数
                java.util.List<FeishuDataSyncIncrementDto.IncrementField> incrementFields = new java.util.ArrayList<>();
                for (FeishuDataSyncParam.IncrementFieldParam fieldParam : param.getIncrementFields()) {
                    FeishuDataSyncIncrementDto.IncrementField field = new FeishuDataSyncIncrementDto.IncrementField();
                    field.setFieldId(fieldParam.getIncreField());
                    field.setFieldName(fieldParam.getIncreFieldName());
                    incrementFields.add(field);
                }
                incrementDto.setIncrementFields(incrementFields);

                // 保存增量字段
                feishuDataSyncIncrementService.saveIncrementFields(incrementDto);
                log.info("成功保存增量字段配置，同步任务ID: {}, 字段数量: {}",
                    feishuDataSyncId, incrementFields.size());
            } else {
                // 如果增量字段列表为空，删除该任务的所有增量字段配置
                feishuDataSyncIncrementService.deleteBySyncId(feishuDataSyncId);
                log.info("增量字段列表为空，已清除同步任务的增量字段配置，任务ID: {}", feishuDataSyncId);
            }

            return RespResult.success(result);
        } catch (Exception e) {
            log.error("保存或更新数据同步任务失败", e);
            throw new CommonException("保存或更新数据同步任务失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除数据同步任务")
    public RespResult<Boolean> delete(
            @Parameter(description = "任务ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataSyncService.deleteById(id));
    }

    @PostMapping("/sync/{id}")
    @Operation(summary = "立即执行同步任务")
    public RespResult<Map<String, Object>> sync(
            @Parameter(description = "任务ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataSyncService.executeSync(id));
    }

    @PostMapping("/syncByTable")
    @Operation(summary = "根据数据表ID立即同步")
    public RespResult<Map<String, Object>> syncByTable(
            @Parameter(description = "数据表ID") @RequestParam("feishuDataTableId") Long feishuDataTableId) throws CommonException {
        return RespResult.success(feishuDataSyncService.executeSyncByTable(feishuDataTableId));
    }

    @PostMapping("/toggleEnabled/{id}")
    @Operation(summary = "切换任务启用状态")
    public RespResult<Boolean> toggleEnabled(
            @Parameter(description = "任务ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataSyncService.toggleEnabled(id));
    }
}
