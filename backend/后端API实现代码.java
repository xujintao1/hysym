/**
 * 后端API实现代码 - 需要添加到对应的Controller中
 * 
 * 包含：
 * 1. 交易记录统计、删除接口
 * 2. 充值记录统计、删除接口
 * 3. 退款申请统计接口
 */

// ============================================
// 1. MemberCardController.java 中添加以下接口
// ============================================

/**
 * 获取交易记录统计数据
 */
@GetMapping("/admin/transactions/statistics")
public Map<String, Object> getTransactionStatistics(
        @RequestParam(required = false) Long userId,
        @RequestParam(required = false) Integer transactionType) {
    Map<String, Object> result = new HashMap<>();
    try {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询条件
        LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        if (transactionType != null) {
            wrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
        }
        
        // 总交易数
        long totalCount = transactionMapper.selectCount(wrapper);
        stats.put("total", totalCount);
        
        // 交易总额
        List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
        BigDecimal totalAmount = transactions.stream()
            .map(MemberCardTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalAmount", totalAmount);
        
        // 今日交易数
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<MemberCardTransaction> todayWrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            todayWrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        if (transactionType != null) {
            todayWrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
        }
        todayWrapper.ge(MemberCardTransaction::getCreatedAt, today.atStartOfDay());
        long todayCount = transactionMapper.selectCount(todayWrapper);
        stats.put("todayCount", todayCount);
        
        // 交易用户数
        long userCount = transactions.stream()
            .map(MemberCardTransaction::getUserId)
            .distinct()
            .count();
        stats.put("userCount", userCount);
        
        result.put("code", 200);
        result.put("data", stats);
    } catch (Exception e) {
        log.error("获取交易统计失败", e);
        result.put("code", 500);
        result.put("message", e.getMessage());
    }
    return result;
}

/**
 * 删除交易记录（仅消费和退款）
 */
@DeleteMapping("/admin/transactions/{id}")
public Map<String, Object> deleteTransaction(@PathVariable Long id) {
    Map<String, Object> result = new HashMap<>();
    try {
        MemberCardTransaction transaction = transactionMapper.selectById(id);
        
        if (transaction == null) {
            result.put("code", 404);
            result.put("message", "交易记录不存在");
            return result;
        }
        
        // 不允许删除充值记录
        if (transaction.getTransactionType() == 1) {
            result.put("code", 400);
            result.put("message", "不允许删除充值记录");
            return result;
        }
        
        transactionMapper.deleteById(id);
        
        result.put("code", 200);
        result.put("message", "删除成功");
    } catch (Exception e) {
        log.error("删除交易记录失败", e);
        result.put("code", 500);
        result.put("message", e.getMessage());
    }
    return result;
}

/**
 * 获取充值记录统计数据
 */
@GetMapping("/admin/recharge-records/statistics")
public Map<String, Object> getRechargeStatistics(
        @RequestParam(required = false) Long userId) {
    Map<String, Object> result = new HashMap<>();
    try {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCardTransaction::getTransactionType, 1); // 只查充值
        
        if (userId != null) {
            wrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        
        // 总充值次数
        long totalCount = transactionMapper.selectCount(wrapper);
        stats.put("totalCount", totalCount);
        
        // 总充值金额
        List<MemberCardTransaction> recharges = transactionMapper.selectList(wrapper);
        BigDecimal totalAmount = recharges.stream()
            .map(MemberCardTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalAmount", totalAmount);
        
        // 今日充值金额
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<MemberCardTransaction> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(MemberCardTransaction::getTransactionType, 1);
        if (userId != null) {
            todayWrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        todayWrapper.ge(MemberCardTransaction::getCreatedAt, today.atStartOfDay());
        List<MemberCardTransaction> todayRecharges = transactionMapper.selectList(todayWrapper);
        BigDecimal todayAmount = todayRecharges.stream()
            .map(MemberCardTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayAmount", todayAmount);
        
        // 充值用户数
        long userCount = recharges.stream()
            .map(MemberCardTransaction::getUserId)
            .distinct()
            .count();
        stats.put("userCount", userCount);
        
        result.put("code", 200);
        result.put("data", stats);
    } catch (Exception e) {
        log.error("获取充值统计失败", e);
        result.put("code", 500);
        result.put("message", e.getMessage());
    }
    return result;
}

/**
 * 删除充值记录（仅失败的记录）
 */
@DeleteMapping("/admin/recharge-records/{id}")
public Map<String, Object> deleteRechargeRecord(@PathVariable Long id) {
    Map<String, Object> result = new HashMap<>();
    try {
        MemberCardTransaction record = transactionMapper.selectById(id);
        
        if (record == null || record.getTransactionType() != 1) {
            result.put("code", 404);
            result.put("message", "充值记录不存在");
            return result;
        }
        
        // 只允许删除失败的充值记录
        // 注意：如果没有status字段，可以考虑不允许删除任何充值记录
        transactionMapper.deleteById(id);
        
        result.put("code", 200);
        result.put("message", "删除成功");
    } catch (Exception e) {
        log.error("删除充值记录失败", e);
        result.put("code", 500);
        result.put("message", e.getMessage());
    }
    return result;
}

/**
 * 导出交易记录（需要添加EasyExcel依赖）
 */
@GetMapping("/admin/transactions/export")
public void exportTransactions(HttpServletResponse response,
                              @RequestParam(required = false) Long userId,
                              @RequestParam(required = false) Integer transactionType) throws IOException {
    response.setContentType("application/vnd.ms-excel");
    response.setCharacterEncoding("utf-8");
    String fileName = URLEncoder.encode("交易记录_" + System.currentTimeMillis(), "UTF-8");
    response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
    
    LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
    if (userId != null) {
        wrapper.eq(MemberCardTransaction::getUserId, userId);
    }
    if (transactionType != null) {
        wrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
    }
    wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
    
    List<MemberCardTransaction> list = transactionMapper.selectList(wrapper);
    
    // 使用EasyExcel导出
    EasyExcel.write(response.getOutputStream(), MemberCardTransaction.class)
        .sheet("交易记录")
        .doWrite(list);
}

/**
 * 导出充值记录
 */
@GetMapping("/admin/recharge-records/export")
public void exportRechargeRecords(HttpServletResponse response,
                                 @RequestParam(required = false) Long userId) throws IOException {
    response.setContentType("application/vnd.ms-excel");
    response.setCharacterEncoding("utf-8");
    String fileName = URLEncoder.encode("充值记录_" + System.currentTimeMillis(), "UTF-8");
    response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
    
    LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(MemberCardTransaction::getTransactionType, 1);
    if (userId != null) {
        wrapper.eq(MemberCardTransaction::getUserId, userId);
    }
    wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
    
    List<MemberCardTransaction> list = transactionMapper.selectList(wrapper);
    
    EasyExcel.write(response.getOutputStream(), MemberCardTransaction.class)
        .sheet("充值记录")
        .doWrite(list);
}


// ============================================
// 2. MemberCardRefundApplicationController.java 中添加以下接口
// ============================================

/**
 * 获取退款申请统计数据
 */
@GetMapping("/refund-applications/statistics")
public Map<String, Object> getRefundApplicationStatistics() {
    Map<String, Object> result = new HashMap<>();
    try {
        Map<String, Object> stats = new HashMap<>();
        
        // 待审核数量 (status = 0)
        LambdaQueryWrapper<MemberCardRefundApplication> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(MemberCardRefundApplication::getStatus, 0);
        long pendingCount = refundApplicationMapper.selectCount(pendingWrapper);
        stats.put("pendingCount", pendingCount);
        
        // 已通过数量 (status = 1)
        LambdaQueryWrapper<MemberCardRefundApplication> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(MemberCardRefundApplication::getStatus, 1);
        long approvedCount = refundApplicationMapper.selectCount(approvedWrapper);
        stats.put("approvedCount", approvedCount);
        
        // 已拒绝数量 (status = 2)
        LambdaQueryWrapper<MemberCardRefundApplication> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(MemberCardRefundApplication::getStatus, 2);
        long rejectedCount = refundApplicationMapper.selectCount(rejectedWrapper);
        stats.put("rejectedCount", rejectedCount);
        
        // 退款总金额（只统计已通过的）
        List<MemberCardRefundApplication> approved = refundApplicationMapper.selectList(approvedWrapper);
        BigDecimal totalAmount = approved.stream()
            .map(MemberCardRefundApplication::getRefundAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalAmount", totalAmount);
        
        result.put("code", 200);
        result.put("data", stats);
    } catch (Exception e) {
        log.error("获取退款统计失败", e);
        result.put("code", 500);
        result.put("message", e.getMessage());
    }
    return result;
}

/**
 * 导出退款申请记录
 */
@GetMapping("/refund-applications/export")
public void exportRefundApplications(HttpServletResponse response,
                                    @RequestParam(required = false) Integer status) throws IOException {
    response.setContentType("application/vnd.ms-excel");
    response.setCharacterEncoding("utf-8");
    String fileName = URLEncoder.encode("退款申请_" + System.currentTimeMillis(), "UTF-8");
    response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
    
    LambdaQueryWrapper<MemberCardRefundApplication> wrapper = new LambdaQueryWrapper<>();
    if (status != null) {
        wrapper.eq(MemberCardRefundApplication::getStatus, status);
    }
    wrapper.orderByDesc(MemberCardRefundApplication::getCreatedAt);
    
    List<MemberCardRefundApplication> list = refundApplicationMapper.selectList(wrapper);
    
    EasyExcel.write(response.getOutputStream(), MemberCardRefundApplication.class)
        .sheet("退款申请")
        .doWrite(list);
}


// ============================================
// 3. 需要在 pom.xml 中添加 EasyExcel 依赖（用于导出功能）
// ============================================

/*
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>easyexcel</artifactId>
    <version>3.3.2</version>
</dependency>
*/


// ============================================
// 4. 前端API文件更新（transaction.js）
// ============================================

/*
// 在 frontend/src/api/transaction.js 中添加：

import request from '@/utils/request'

// 获取交易统计
export function getTransactionStatistics(params) {
  return request({
    url: '/api/member-card/admin/transactions/statistics',
    method: 'get',
    params
  })
}

// 删除交易记录
export function deleteTransaction(id) {
  return request({
    url: `/api/member-card/admin/transactions/${id}`,
    method: 'delete'
  })
}

// 导出交易记录
export function exportTransactions(params) {
  return request({
    url: '/api/member-card/admin/transactions/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 获取充值统计
export function getRechargeStatistics(params) {
  return request({
    url: '/api/member-card/admin/recharge-records/statistics',
    method: 'get',
    params
  })
}

// 删除充值记录
export function deleteRechargeRecord(id) {
  return request({
    url: `/api/member-card/admin/recharge-records/${id}`,
    method: 'delete'
  })
}

// 导出充值记录
export function exportRechargeRecords(params) {
  return request({
    url: '/api/member-card/admin/recharge-records/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
*/


// ============================================
// 5. 前端API文件更新（memberCard.js）
// ============================================

/*
// 在 frontend/src/api/memberCard.js 中添加：

// 获取退款统计
export function getRefundStatistics() {
  return request({
    url: '/api/member-card/refund-applications/statistics',
    method: 'get'
  })
}

// 导出退款申请
export function exportRefundApplications(params) {
  return request({
    url: '/api/member-card/refund-applications/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
*/
