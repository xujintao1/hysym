package com.mallmember.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会员统计数据VO
 */
@Data
@Schema(description = "会员统计数据")
public class MemberStatisticsVO {

    @Schema(description = "会员总数")
    private Long totalCount;

    @Schema(description = "正常会员数")
    private Long normalCount;

    @Schema(description = "禁用会员数")
    private Long disabledCount;

    @Schema(description = "微信绑定数")
    private Long wechatCount;

    @Schema(description = "持卡会员数")
    private Long cardHolderCount;

    @Schema(description = "非会员数")
    private Long nonMemberCount;
}
