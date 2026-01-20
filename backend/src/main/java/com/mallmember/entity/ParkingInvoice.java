package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 停车发票实体类
 */
@Data
@TableName("parking_invoice")
public class ParkingInvoice {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long parkingRecordId;
    
    private Integer invoiceType;
    
    private String invoiceHeader;
    
    private String taxNumber;
    
    private BigDecimal amount;
    
    private Integer status;
    
    private LocalDateTime issuedAt;
    
    private String invoiceNumber;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
