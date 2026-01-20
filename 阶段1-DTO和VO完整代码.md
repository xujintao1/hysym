# 阶段1 - DTO和VO完整代码

## 已创建的DTO ✅
- NavigationDTO ✅
- SortDTO ✅
- PointsRuleDTO ✅

## 待创建的DTO

### 1. AdjustPointsDTO.java
```java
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
```

### 2. AdjustBalanceDTO.java
```java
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
```

### 3. GrantCouponDTO.java
```java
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
```

### 4. BatchGrantDTO.java
```java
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
```

### 5. DeliverDTO.java
```java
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
```

### 6. BatchDeliverDTO.java
```java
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
```

### 7. AuditRefundDTO.java
```java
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
```

### 8. ProcessRefundDTO.java
```java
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
```

---

## 待创建的VO

### 1. IconVO.java
```java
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
```

### 2. UserDetailVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户详情 VO
 */
@Data
public class UserDetailVO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer gender;
    private String birthday;
    private Long levelId;
    private String levelName;
    private Integer points;
    private BigDecimal balance;
    private Integer status;
    private LocalDateTime createTime;
    
    // 统计信息
    private Integer orderCount;
    private BigDecimal totalAmount;
    private Integer couponCount;
}
```

### 3. UserStatsVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户统计 VO
 */
@Data
public class UserStatsVO {
    private Integer orderCount;        // 订单数
    private BigDecimal totalAmount;    // 消费总额
    private Integer points;            // 当前积分
    private Integer couponCount;       // 优惠券数量
    private Integer favoriteCount;     // 收藏数量
    private Integer addressCount;      // 地址数量
}
```

### 4. OrderDetailVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情 VO
 */
@Data
public class OrderDetailVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private String userPhone;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer status;
    private String statusText;
    private Integer paymentMethod;
    private String paymentMethodText;
    private LocalDateTime payTime;
    private LocalDateTime deliverTime;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    
    // 收货地址
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    
    // 商品列表
    private List<OrderItemVO> items;
    
    // 物流信息
    private LogisticsVO logistics;
}
```

### 5. OrderItemVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品 VO
 */
@Data
public class OrderItemVO {
    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private String skuName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
}
```

### 6. OrderStatsVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单统计 VO
 */
@Data
public class OrderStatsVO {
    private Integer totalCount;        // 总订单数
    private Integer pendingCount;      // 待支付
    private Integer paidCount;         // 已支付
    private Integer deliveredCount;    // 已发货
    private Integer completedCount;    // 已完成
    private Integer cancelledCount;    // 已取消
    private BigDecimal totalAmount;    // 总金额
}
```

### 7. LogisticsVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流信息 VO
 */
@Data
public class LogisticsVO {
    private String orderNo;
    private String logisticsCompany;
    private String logisticsCode;
    private String trackingNumber;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    private String status;
    private List<LogisticsTrackVO> tracks;
}
```

### 8. LogisticsTrackVO.java
```java
package com.mallmember.vo;

import lombok.Data;

/**
 * 物流轨迹 VO
 */
@Data
public class LogisticsTrackVO {
    private String time;
    private String status;
    private String description;
}
```

### 9. RefundDetailVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款详情 VO
 */
@Data
public class RefundDetailVO {
    private Long id;
    private String refundNo;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userName;
    private BigDecimal amount;
    private String reason;
    private List<String> images;
    private Integer status;
    private String statusText;
    private Integer refundMethod;
    private String refundMethodText;
    private String auditRemark;
    private LocalDateTime auditTime;
    private LocalDateTime refundTime;
    private LocalDateTime createTime;
}
```

### 10. RefundStatsVO.java
```java
package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款统计 VO
 */
@Data
public class RefundStatsVO {
    private Integer totalCount;        // 总数
    private Integer pendingCount;      // 待审核
    private Integer agreedCount;       // 已同意
    private Integer refusedCount;      // 已拒绝
    private Integer completedCount;    // 已退款
    private BigDecimal totalAmount;    // 总金额
}
```

### 11. PointsStatsVO.java
```java
package com.mallmember.vo;

import lombok.Data;

/**
 * 积分统计 VO
 */
@Data
public class PointsStatsVO {
    private Integer todayGrant;        // 今日发放
    private Integer todayConsume;      // 今日消耗
    private Integer totalPoints;       // 总积分
    private Integer userCount;         // 用户数
}
```

---

## 快速创建说明

将以上代码复制粘贴到对应路径创建文件即可：

**DTO路径**: `backend/src/main/java/com/mallmember/dto/`  
**VO路径**: `backend/src/main/java/com/mallmember/vo/`

所有类都：
- 使用@Data注解（Lombok）
- 使用Jakarta Validation进行参数校验
- 符合项目代码规范

---

**下一步：创建Mapper接口**
