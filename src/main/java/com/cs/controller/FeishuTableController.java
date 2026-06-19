package com.cs.controller;

import com.cs.exception.CommonException;
import com.cs.resp.RespResult;
import com.cs.service.FeishuTableService;
import com.cs.vo.FeishuDataTableVO;
import com.cs.vo.FeishuFieldVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 飞书数据表管理控制器
 *
 * @author livepulse
 * @since 2026-05-22
 */
@RestController
@RequestMapping("/feishu/table")
@Tag(name = "飞书数据表管理")
public class FeishuTableController {

    @Autowired
    private FeishuTableService feishuTableService;

    @PostMapping("/syncTables/{bitableId}")
    @Operation(summary = "同步数据表列表")
    public RespResult<Integer> syncTableList(
            @Parameter(description = "多维表格配置ID") @PathVariable("bitableId") Long bitableId)
            throws CommonException {
        return RespResult.success(feishuTableService.syncTableList(bitableId));
    }

    @PostMapping("/syncFields/{tableId}")
    @Operation(summary = "同步字段列表")
    public RespResult<Integer> syncFieldList(
            @Parameter(description = "数据表ID") @PathVariable("tableId") Long tableId)
            throws CommonException {
        return RespResult.success(feishuTableService.syncFieldList(tableId));
    }

    @GetMapping("/list/{bitableId}")
    @Operation(summary = "查询数据表列表")
    public RespResult<List<FeishuDataTableVO>> listTables(
            @Parameter(description = "多维表格配置ID") @PathVariable("bitableId") Long bitableId)
            throws CommonException {
        return RespResult.success(feishuTableService.listByBitableId(bitableId));
    }

    @GetMapping("/fields/{tableId}")
    @Operation(summary = "查询字段列表")
    public RespResult<List<FeishuFieldVO>> listFields(
            @Parameter(description = "数据表ID") @PathVariable("tableId") Long tableId)
            throws CommonException {
        return RespResult.success(feishuTableService.listFields(tableId));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询数据表详情")
    public RespResult<FeishuDataTableVO> getDetail(
            @Parameter(description = "数据表ID") @PathVariable("id") Long id)
            throws CommonException {
        return RespResult.success(feishuTableService.getDetailById(id));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除数据表")
    public RespResult<Boolean> deleteTable(
            @Parameter(description = "数据表ID") @PathVariable("id") Long id)
            throws CommonException {
        return RespResult.success(feishuTableService.deleteTable(id));
    }
}
