package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuDataTablePageParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuDataTableService;
import com.cs.vo.FeishuDataTableVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 飞书数据表管理控制器
 *
 * @author livepulse
 * @since 2026-05-24
 */
@RestController
@RequestMapping("/feishu/feishuDataTable")
@Tag(name = "飞书数据表管理")
public class FeishuDataTableController {

    @Autowired
    private FeishuDataTableService feishuDataTableService;

    @PostMapping("/pageList")
    @Operation(summary = "分页查询数据表列表")
    public RespResult<IPage<FeishuDataTableVO>> pageList(@RequestBody FeishuDataTablePageParam param) throws CommonException {
        return RespResult.success(feishuDataTableService.pageList(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询数据表详情")
    public RespResult<FeishuDataTableVO> detail(
            @Parameter(description = "数据表ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataTableService.getDetailById(id));
    }

    @PostMapping("/syncInfo/{id}")
    @Operation(summary = "同步数据表信息")
    public RespResult<FeishuDataTableVO> syncInfo(
            @Parameter(description = "数据表ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataTableService.syncTableInfo(id));
    }

    @PostMapping("/syncTableInfo/{id}")
    @Operation(summary = "同步数据表信息（备用路径）")
    public RespResult<FeishuDataTableVO> syncTableInfo(
            @Parameter(description = "数据表ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuDataTableService.syncTableInfo(id));
    }
}
