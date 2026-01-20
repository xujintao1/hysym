package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.dto.AuditRefundDTO;
import com.mallmember.dto.ProcessRefundDTO;
import com.mallmember.entity.Refund;
import com.mallmember.service.RefundManagementService;
import com.mallmember.vo.RefundStatsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 退款管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/refund")
@RequiredArgsConstructor
public class RefundManagementController {
    
    private final RefundManagementService refundService;
    
    /**
     * 获取退款列表
     */
    @GetMapping("/list")
    public Result<Page<Refund>> getRefundList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String refundNo,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        Page<Refund> page = refundService.getRefundList(current, size, refundNo, 
                                                         orderNo, status, startDate, endDate);
        return Result.success(page);
    }
    
    /**
     * 获取退款详情
     */
    @GetMapping("/{id}")
    public Result<Refund> getRefundDetail(@PathVariable Long id) {
        Refund refund = refundService.getById(id);
        return Result.success(refund);
    }
    
    /**
     * 审核退款
     */
    @PostMapping("/{id}/audit")
    public Result<String> auditRefund(
            @PathVariable Long id, 
            @RequestBody @Valid AuditRefundDTO dto
    ) {
        refundService.auditRefund(id, dto);
        return Result.success("审核成功");
    }
    
    /**
     * 处理退款
     */
    @PostMapping("/{id}/process")
    public Result<String> processRefund(
            @PathVariable Long id, 
            @RequestBody @Valid ProcessRefundDTO dto
    ) {
        refundService.processRefund(id, dto);
        return Result.success("退款处理成功");
    }
    
    /**
     * 用户申请退款
     */
    @PostMapping("/apply")
    public Result<Refund> applyRefund(@RequestBody java.util.Map<String, Object> params) {
        Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
        Long orderId = params.get("orderId") != null ? Long.valueOf(params.get("orderId").toString()) : null;
        String amountStr = params.get("amount") != null ? params.get("amount").toString() : null;
        String reason = params.get("reason") != null ? params.get("reason").toString() : "";
        String images = params.get("images") != null ? params.get("images").toString() : "";
        
        if (userId == null || orderId == null || amountStr == null) {
            return Result.error("参数不完整");
        }
        
        java.math.BigDecimal amount = new java.math.BigDecimal(amountStr);
        Refund refund = refundService.applyRefund(userId, orderId, amount, reason, images);
        return Result.success(refund);
    }
    
    /**
     * 获取用户退款列表
     */
    @GetMapping("/my/list")
    public Result<Page<Refund>> getUserRefundList(
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status
    ) {
        // 从拦截器设置的attribute中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        Page<Refund> page = refundService.getUserRefundList(userId, current, size, status);
        return Result.success(page);
    }
    
    /**
     * 根据订单号获取退款信息（推荐使用，避免ID重复）
     */
    @GetMapping("/order/no/{orderNo}")
    public Result<Refund> getRefundByOrderNo(@PathVariable String orderNo) {
        Refund refund = refundService.getRefundByOrderNo(orderNo);
        return Result.success(refund);
    }
    
    /**
     * 根据订单ID获取退款信息（已废弃，请使用orderNo查询）
     * @deprecated 使用getRefundByOrderNo代替
     */
    @Deprecated
    @GetMapping("/order/{orderId}")
    public Result<Refund> getRefundByOrderId(@PathVariable Long orderId) {
        // 先获取订单信息
        log.warn("⚠️ 使用orderId查询退款已废弃，请改用orderNo查询避免ID重复问题");
        Refund refund = refundService.getRefundByOrderId(orderId);
        return Result.success(refund);
    }
    
    /**
     * 获取退款统计
     */
    @GetMapping("/statistics")
    public Result<RefundStatsVO> getRefundStatistics() {
        RefundStatsVO stats = refundService.getRefundStatistics();
        return Result.success(stats);
    }
    
    /**
     * 手动创建退款（管理员专用，用于已完成订单的线下退货）
     * 注意：退款方式由系统根据订单支付方式自动原路返回
     */
    @PostMapping("/manual")
    public Result<String> createManualRefund(@RequestBody java.util.Map<String, Object> params) {
        String orderNo = params.get("orderNo") != null ? params.get("orderNo").toString() : null;
        Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
        String amountStr = params.get("amount") != null ? params.get("amount").toString() : null;
        String reason = params.get("reason") != null ? params.get("reason").toString() : null;
        String auditRemark = params.get("auditRemark") != null ? params.get("auditRemark").toString() : null;
        
        if (orderNo == null || userId == null || amountStr == null) {
            return Result.error("参数错误：订单号、用户ID、退款金额不能为空");
        }
        
        java.math.BigDecimal amount = new java.math.BigDecimal(amountStr);
        refundService.createManualRefund(orderNo, userId, amount, reason, auditRemark);
        return Result.success("退款创建成功并已完成（退款方式已自动原路返回）");
    }
    
    /**
     * 批量删除退款记录（物理删除）
     */
    @DeleteMapping("/batch-delete")
    public Result<String> batchDeleteRefunds(@RequestBody java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的退款记录");
        }
        
        try {
            refundService.batchDeleteRefunds(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    /**
     * 导出退款记录
     */
    @GetMapping("/export")
    public void exportRefunds(
            @RequestParam(required = false) String refundNo,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            jakarta.servlet.http.HttpServletResponse response
    ) {
        try {
            // 查询退款记录
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Refund> page = 
                refundService.getRefundList(1, 10000, refundNo, orderNo, status, startDate, endDate);
            java.util.List<Refund> refunds = page.getRecords();
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=refunds_" + 
                java.time.LocalDate.now().toString() + ".xlsx");
            
            // 创建Excel
            org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("退款记录");
            
            // 创建表头
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
            String[] headers = {"退款单号", "订单号", "用户ID", "退款金额", "退款原因", "状态", "申请时间", "审核时间", "退款时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            int rowNum = 1;
            for (Refund refund : refunds) {
                org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(refund.getRefundNo() != null ? refund.getRefundNo() : "");
                row.createCell(1).setCellValue(refund.getOrderNo() != null ? refund.getOrderNo() : "");
                row.createCell(2).setCellValue(refund.getUserId() != null ? refund.getUserId().toString() : "");
                row.createCell(3).setCellValue(refund.getAmount() != null ? refund.getAmount().toString() : "0");
                row.createCell(4).setCellValue(refund.getReason() != null ? refund.getReason() : "");
                row.createCell(5).setCellValue(getStatusName(refund.getStatus()));
                row.createCell(6).setCellValue(refund.getCreateTime() != null ? refund.getCreateTime().toString() : "");
                row.createCell(7).setCellValue(refund.getAuditTime() != null ? refund.getAuditTime().toString() : "");
                row.createCell(8).setCellValue(refund.getRefundTime() != null ? refund.getRefundTime().toString() : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 输出
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (Exception e) {
            log.error("导出退款记录失败", e);
            try {
                response.setContentType("application/json");
                response.getWriter().write("{\"code\":500,\"message\":\"导出失败\"}");
            } catch (java.io.IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }
    
    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "待审核";
            case 2: return "已同意";
            case 3: return "已拒绝";
            case 4: return "已退款";
            default: return "未知";
        }
    }
}
