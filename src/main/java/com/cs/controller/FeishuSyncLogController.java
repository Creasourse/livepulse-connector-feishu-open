package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuSyncLogPageParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuSyncLogService;
import com.cs.vo.FeishuSyncLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 飞书同步日志管理控制器
 *
 * @author livepulse
 * @since 2026-05-25
 */
@RestController
@RequestMapping("/feishu/feishuSyncLog")
@Tag(name = "飞书同步日志管理")
public class FeishuSyncLogController {

    @Autowired
    private FeishuSyncLogService feishuSyncLogService;

    @PostMapping("/pageList")
    @Operation(summary = "分页查询同步日志列表")
    public RespResult<IPage<FeishuSyncLogVO>> pageList(@RequestBody FeishuSyncLogPageParam param) throws CommonException {
        return RespResult.success(feishuSyncLogService.pageList(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询同步日志详情")
    public RespResult<FeishuSyncLogVO> detail(
            @Parameter(description = "日志ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuSyncLogService.getDetailById(id));
    }

    @PostMapping("/statistics")
    @Operation(summary = "获取同步统计数据")
    public RespResult<Map<String, Object>> statistics(@RequestBody FeishuSyncLogPageParam param) throws CommonException {
        return RespResult.success(feishuSyncLogService.getStatistics(param));
    }
}
