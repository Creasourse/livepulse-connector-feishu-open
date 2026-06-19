package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.dto.FeishuFieldDto;
import com.cs.exception.CommonException;
import com.cs.param.FeishuFieldBatchSaveParam;
import com.cs.param.FeishuFieldPageParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuFieldService;
import com.cs.vo.FeishuFieldVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 飞书字段管理控制器
 *
 * @author livepulse
 * @since 2026-05-24
 */
@RestController
@RequestMapping("/feishu/feishuField")
@Tag(name = "飞书字段管理")
public class FeishuFieldController {

    @Autowired
    private FeishuFieldService feishuFieldService;

    @PostMapping("/pageList")
    @Operation(summary = "分页查询字段列表")
    public RespResult<IPage<FeishuFieldVO>> pageList(@RequestBody FeishuFieldPageParam param) throws CommonException {
        return RespResult.success(feishuFieldService.pageList(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询字段详情")
    public RespResult<FeishuFieldVO> detail(
            @Parameter(description = "字段ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuFieldService.getDetailById(id));
    }

    @GetMapping("/fetchFromFeishu")
    @Operation(summary = "从飞书API实时查询字段列表")
    public RespResult<List<FeishuFieldDto>> fetchFromFeishu(
            @Parameter(description = "飞书数据表ID (table_id)") @RequestParam("tableId") String tableId) throws CommonException {
        return RespResult.success(feishuFieldService.fetchFieldsFromFeishu(tableId));
    }

    @PostMapping("/batchSave")
    @Operation(summary = "批量保存字段信息")
    public RespResult<Integer> batchSave(@RequestBody FeishuFieldBatchSaveParam param) throws CommonException {
        return RespResult.success(feishuFieldService.batchSave(param));
    }
}
