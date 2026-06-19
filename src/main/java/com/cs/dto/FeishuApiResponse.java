package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书API响应
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书API响应")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeishuApiResponse<T> {

    @Schema(description = "响应码，0表示成功")
    private Integer code;

    @Schema(description = "响应消息")
    private String msg;

    @Schema(description = "响应数据")
    private T data;
}
