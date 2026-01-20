# 批量创建DTO和VO文件
# 使用方法: .\create-dto-vo.ps1

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  批量创建DTO和VO文件" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

$DTO_DIR = "backend\src\main\java\com\mallmember\dto"
$VO_DIR = "backend\src\main\java\com\mallmember\vo"

# 创建VO目录（如果不存在）
if (-not (Test-Path $VO_DIR)) {
    New-Item -ItemType Directory -Path $VO_DIR | Out-Null
    Write-Host "✅ 创建VO目录" -ForegroundColor Green
}

Write-Host "开始创建文件..." -ForegroundColor Yellow
Write-Host ""

# 定义所有需要创建的DTO文件
$dtoFiles = @{
    "AdjustPointsDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 调整积分 DTO
 */
@Data
public class AdjustPointsDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "积分不能为空")
    private Integer points;
    
    @NotNull(message = "类型不能为空")
    private Integer type; // 1增加 2减少
    
    @NotNull(message = "原因不能为空")
    private String reason;
    
    private String remark;
}
"@
    
    "AdjustBalanceDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 调整余额 DTO
 */
@Data
public class AdjustBalanceDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;
    
    @NotNull(message = "类型不能为空")
    private Integer type; // 1增加 2减少
    
    @NotNull(message = "原因不能为空")
    private String reason;
    
    private String remark;
}
"@
    
    "GrantCouponDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发放优惠券 DTO
 */
@Data
public class GrantCouponDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;
    
    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
"@
    
    "BatchGrantDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量发券 DTO
 */
@Data
public class BatchGrantDTO {
    
    @NotEmpty(message = "用户ID列表不能为空")
    private List<Long> userIds;
    
    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;
    
    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
"@
    
    "DeliverDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 订单发货 DTO
 */
@Data
public class DeliverDTO {
    
    @NotBlank(message = "物流公司不能为空")
    private String logisticsCompany;
    
    @NotBlank(message = "物流公司代码不能为空")
    private String logisticsCode;
    
    @NotBlank(message = "物流单号不能为空")
    private String trackingNumber;
}
"@
    
    "BatchDeliverDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 批量发货 DTO
 */
@Data
public class BatchDeliverDTO {
    
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    private String logisticsCompany;
    
    private String logisticsCode;
    
    private String trackingNumber;
}
"@
    
    "AuditRefundDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核退款 DTO
 */
@Data
public class AuditRefundDTO {
    
    @NotNull(message = "状态不能为空")
    private Integer status; // 2同意 3拒绝
    
    private String remark;
}
"@
    
    "ProcessRefundDTO.java" = @"
package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 处理退款 DTO
 */
@Data
public class ProcessRefundDTO {
    
    @NotNull(message = "退款方式不能为空")
    private Integer refundMethod; // 1原路 2余额
    
    private String remark;
}
"@
}

# 定义所有需要创建的VO文件  
$voFiles = @{
    "IconVO.java" = @"
package com.mallmember.vo;

import lombok.Data;

/**
 * 图标 VO
 */
@Data
public class IconVO {
    private String name;
    private String url;
    private String category;
}
"@
    
    "UserStatsVO.java" = @"
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户统计 VO
 */
@Data
public class UserStatsVO {
    private Integer orderCount;
    private BigDecimal totalAmount;
    private Integer points;
    private Integer couponCount;
    private Integer favoriteCount;
    private Integer addressCount;
}
"@
    
    "OrderStatsVO.java" = @"
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单统计 VO
 */
@Data
public class OrderStatsVO {
    private Integer totalCount;
    private Integer pendingCount;
    private Integer paidCount;
    private Integer deliveredCount;
    private Integer completedCount;
    private Integer cancelledCount;
    private BigDecimal totalAmount;
}
"@
    
    "RefundStatsVO.java" = @"
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款统计 VO
 */
@Data
public class RefundStatsVO {
    private Integer totalCount;
    private Integer pendingCount;
    private Integer agreedCount;
    private Integer refusedCount;
    private Integer completedCount;
    private BigDecimal totalAmount;
}
"@
    
    "PointsStatsVO.java" = @"
package com.mallmember.vo;

import lombok.Data;

/**
 * 积分统计 VO
 */
@Data
public class PointsStatsVO {
    private Integer todayGrant;
    private Integer todayConsume;
    private Integer totalPoints;
    private Integer userCount;
}
"@
}

# 创建DTO文件
Write-Host "创建DTO文件..." -ForegroundColor Cyan
$dtoCount = 0
foreach ($file in $dtoFiles.Keys) {
    $filePath = Join-Path $DTO_DIR $file
    if (Test-Path $filePath) {
        Write-Host "  ⚠ $file 已存在，跳过" -ForegroundColor Yellow
    } else {
        Set-Content -Path $filePath -Value $dtoFiles[$file] -Encoding UTF8
        Write-Host "  ✅ $file" -ForegroundColor Green
        $dtoCount++
    }
}

Write-Host ""

# 创建VO文件
Write-Host "创建VO文件..." -ForegroundColor Cyan
$voCount = 0
foreach ($file in $voFiles.Keys) {
    $filePath = Join-Path $VO_DIR $file
    if (Test-Path $filePath) {
        Write-Host "  ⚠ $file 已存在，跳过" -ForegroundColor Yellow
    } else {
        Set-Content -Path $filePath -Value $voFiles[$file] -Encoding UTF8
        Write-Host "  ✅ $file" -ForegroundColor Green
        $voCount++
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "创建完成！" -ForegroundColor Green
Write-Host "  DTO文件: $dtoCount 个" -ForegroundColor White
Write-Host "  VO文件: $voCount 个" -ForegroundColor White
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步: 创建Mapper接口" -ForegroundColor Yellow
