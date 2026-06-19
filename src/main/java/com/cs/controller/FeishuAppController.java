package com.cs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuAppPageParam;
import com.cs.param.FeishuAppParam;
import com.cs.resp.RespResult;
import com.cs.service.FeishuAppService;
import com.cs.vo.FeishuAppVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 飞书应用管理控制器
 *
 * @author livepulse
 * @since 2026-05-22
 */
@RestController
@RequestMapping("/feishu/app")
@Tag(name = "飞书应用管理")
public class FeishuAppController {

    @Autowired
    private FeishuAppService feishuAppService;

    @PostMapping("/pageList")
    @Operation(summary = "分页查询飞书应用列表")
    public RespResult<IPage<FeishuAppVO>> pageList(@RequestBody FeishuAppPageParam param) throws CommonException {
        return RespResult.success(feishuAppService.pageList(param));
    }

    @PostMapping("/saveOrUpdate")
    @Operation(summary = "保存或更新飞书应用")
    public RespResult<Boolean> saveOrUpdate(@RequestBody FeishuAppParam param) throws CommonException {
        return RespResult.success(feishuAppService.saveOrUpdate(param));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "根据ID查询飞书应用详情")
    public RespResult<FeishuAppVO> detail(
            @Parameter(description = "应用ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuAppService.getDetailById(id));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除飞书应用")
    public RespResult<Boolean> delete(
            @Parameter(description = "应用ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuAppService.deleteById(id));
    }

    @PostMapping("/test")
    @Operation(summary = "测试飞书应用配置")
    public RespResult<Boolean> testConnection(@RequestBody FeishuAppParam param) throws CommonException {
        return RespResult.success(feishuAppService.testConnection(param));
    }

    @PostMapping("/refreshToken/{id}")
    @Operation(summary = "刷新访问令牌")
    public RespResult<String> refreshToken(
            @Parameter(description = "应用ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuAppService.refreshAccessToken(id));
    }

    @GetMapping("/getToken/{id}")
    @Operation(summary = "获取访问令牌")
    public RespResult<String> getToken(
            @Parameter(description = "应用ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuAppService.getAccessToken(id));
    }

    @PostMapping("/toggleEnabled/{id}")
    @Operation(summary = "切换启用状态")
    public RespResult<Boolean> toggleEnabled(
            @Parameter(description = "应用ID") @PathVariable("id") Long id) throws CommonException {
        return RespResult.success(feishuAppService.toggleEnabled(id));
    }
}
