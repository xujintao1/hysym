package com.mallmember.vo;

import com.mallmember.entity.Shop;
import com.mallmember.entity.ShopPendingChanges;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商户资料信息VO（包含当前信息和待审核变更）
 */
@Data
@Schema(description = "商户资料信息")
public class ShopInfoVO {

    @Schema(description = "当前生效的店铺信息")
    private Shop currentInfo;

    @Schema(description = "待审核的资料变更")
    private ShopPendingChanges pendingChanges;

    @Schema(description = "是否有待审核变更")
    private Boolean hasPendingChanges;
}
