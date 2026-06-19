package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuBitablePageParam;
import com.cs.param.FeishuBitableParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuBitableService;
import com.cs.vo.FeishuBitableVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 飞书多维表格管理控制器
 *
 * @author livepulse
 * @since 2026-05-22
 */
@RestController
@RequestMapping("/feishu/bitable")
@Tag(name = "飞书多维表格管理")
public class FeishuBitableController {

    @Autowired
    private FeishuBitableService feishuBitableService;

    @PostMapping("/saveOrUpdate")
    @Operation(summary = "保存或更新多维表格配置")
    public RespResult<Boolean> saveOrUpdate(@RequestBody FeishuBitableParam param) throws CommonException {
        return RespResult.success(feishuBitableService.saveOrUpdate(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询多维表格详情")
    public RespResult<FeishuBitableVO> detail(
            @Parameter(description = "多维表格ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuBitableService.getDetailById(id));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除多维表格配置")
    public RespResult<Boolean> delete(
            @Parameter(description = "多维表格ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuBitableService.deleteById(id));
    }

    @PostMapping("/pageList")
    @Operation(summary = "分页查询多维表格列表")
    public RespResult<IPage<FeishuBitableVO>> pageList(@RequestBody FeishuBitablePageParam param) throws CommonException {
        return RespResult.success(feishuBitableService.pageList(param));
    }

    @GetMapping("/listByFeishuAppId/{feishuAppId}")
    @Operation(summary = "根据飞书应用ID查询多维表格列表")
    public RespResult<List<FeishuBitableVO>> listByFeishuAppId(
            @Parameter(description = "飞书应用ID") @PathVariable("feishuAppId") Long feishuAppId) throws CommonException {
        return RespResult.success(feishuBitableService.listByFeishuAppId(feishuAppId));
    }

    @GetMapping("/getByAppToken")
    @Operation(summary = "根据app_token查询多维表格")
    public RespResult<FeishuBitableVO> getByAppToken(
            @Parameter(description = "飞书应用ID") @RequestParam("feishuAppId") Long feishuAppId,
            @Parameter(description = "多维表格app_token") @RequestParam("appToken") String appToken) throws CommonException {
        return RespResult.success(feishuBitableService.getByAppToken(feishuAppId, appToken));
    }

    @PostMapping("/sync/{id}")
    @Operation(summary = "同步多维表格数据")
    public RespResult<Boolean> sync(
            @Parameter(description = "多维表格ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuBitableService.syncData(id));
    }

    @PostMapping("/toggleEnabled/{id}")
    @Operation(summary = "切换多维表格启用状态")
    public RespResult<Boolean> toggleEnabled(
            @Parameter(description = "多维表格ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuBitableService.toggleEnabled(id));
    }
}
