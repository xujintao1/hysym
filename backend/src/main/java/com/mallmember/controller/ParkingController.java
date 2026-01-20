package com.mallmember.controller;

import com.mallmember.entity.*;
import com.mallmember.service.ParkingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车管理控制器
 */
@Tag(name = "停车管理", description = "停车缴费相关接口")
@RestController
@RequestMapping("/api/parking")
@CrossOrigin
public class ParkingController {
    
    @Autowired
    private ParkingService parkingService;
    
    /**
     * 获取停车场列表（小程序端，只返回开放状态的）
     */
    @Operation(summary = "获取停车场列表")
    @GetMapping("/lots")
    public ResponseEntity<Map<String, Object>> getParkingLots() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ParkingLot> lots = parkingService.getParkingLots();
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", lots);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取所有停车场列表（后台管理端，包括已关闭的）
     */
    @Operation(summary = "获取所有停车场列表（后台管理）")
    @GetMapping("/admin/lots")
    public ResponseEntity<Map<String, Object>> getAllParkingLotsForAdmin() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ParkingLot> lots = parkingService.getAllParkingLotsForAdmin();
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", lots);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 创建停车场
     */
    @Operation(summary = "创建停车场")
    @PostMapping("/lots")
    public ResponseEntity<Map<String, Object>> createParkingLot(@RequestBody ParkingLot parkingLot) {
        Map<String, Object> response = new HashMap<>();
        try {
            ParkingLot created = parkingService.createParkingLot(parkingLot);
            response.put("code", 200);
            response.put("message", "创建成功");
            response.put("data", created);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "创建失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 更新停车场
     */
    @Operation(summary = "更新停车场")
    @PutMapping("/lots/{id}")
    public ResponseEntity<Map<String, Object>> updateParkingLot(
            @PathVariable Long id, 
            @RequestBody ParkingLot parkingLot) {
        Map<String, Object> response = new HashMap<>();
        try {
            parkingLot.setId(id);
            ParkingLot updated = parkingService.updateParkingLot(parkingLot);
            response.put("code", 200);
            response.put("message", "更新成功");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 删除停车场
     */
    @Operation(summary = "删除停车场")
    @DeleteMapping("/lots/{id}")
    public ResponseEntity<Map<String, Object>> deleteParkingLot(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            parkingService.deleteParkingLot(id);
            response.put("code", 200);
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取用户车牌列表
     */
    @Operation(summary = "获取用户车牌列表")
    @GetMapping("/car-plates")
    public ResponseEntity<Map<String, Object>> getUserCarPlates(@RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserCarPlate> plates = parkingService.getUserCarPlates(userId);
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", plates);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 绑定车牌
     */
    @Operation(summary = "绑定车牌")
    @PostMapping("/car-plates")
    public ResponseEntity<Map<String, Object>> bindCarPlate(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String plateNumber = request.get("plateNumber").toString();
            Boolean isDefault = request.containsKey("isDefault") ? 
                (Boolean) request.get("isDefault") : false;
            
            UserCarPlate carPlate = parkingService.bindCarPlate(userId, plateNumber, isDefault);
            response.put("code", 200);
            response.put("message", "绑定成功");
            response.put("data", carPlate);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "绑定失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 查询停车费用
     */
    @Operation(summary = "查询停车费用")
    @GetMapping("/query-fee")
    public ResponseEntity<Map<String, Object>> queryParkingFee(
            @RequestParam Long userId,
            @RequestParam String plateNumber,
            @RequestParam Long parkingLotId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> feeInfo = parkingService.queryParkingFee(userId, plateNumber, parkingLotId);
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", feeInfo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 创建停车记录
     */
    @Operation(summary = "创建停车记录")
    @PostMapping("/records")
    public ResponseEntity<Map<String, Object>> createParkingRecord(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String plateNumber = request.get("plateNumber").toString();
            Long parkingLotId = Long.valueOf(request.get("parkingLotId").toString());
            
            ParkingRecord record = parkingService.createParkingRecord(userId, plateNumber, parkingLotId);
            response.put("code", 200);
            response.put("message", "创建成功");
            response.put("data", record);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "创建失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 支付停车费
     */
    @Operation(summary = "支付停车费")
    @PostMapping("/pay")
    public ResponseEntity<Map<String, Object>> payParkingFee(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long recordId = Long.valueOf(request.get("recordId").toString());
            String paymentMethod = request.get("paymentMethod").toString();
            
            Map<String, Object> result = parkingService.payParkingFee(recordId, paymentMethod);
            response.put("code", 200);
            response.put("message", result.get("message"));
            response.put("data", result.get("record"));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "支付失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取停车记录（管理端）- userId可选，用于筛选
     */
    @Operation(summary = "获取停车记录")
    @GetMapping("/records")
    public ResponseEntity<Map<String, Object>> getUserParkingRecords(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ParkingRecord> records;
            if (userId != null) {
                // 按用户ID查询
                records = parkingService.getUserParkingRecords(userId, status);
            } else {
                // 查询所有记录（管理端）
                records = parkingService.getAllParkingRecords(plateNumber, status);
            }
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取停车记录详情
     */
    @Operation(summary = "获取停车记录详情")
    @GetMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> getParkingRecordDetail(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            ParkingRecord record = parkingService.getParkingRecordById(id);
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", record);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 更新停车记录
     */
    @Operation(summary = "更新停车记录")
    @PutMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> updateParkingRecord(
            @PathVariable Long id,
            @RequestBody ParkingRecord record) {
        Map<String, Object> response = new HashMap<>();
        try {
            record.setId(id);
            ParkingRecord updated = parkingService.updateParkingRecord(record);
            response.put("code", 200);
            response.put("message", "更新成功");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 删除停车记录
     */
    @Operation(summary = "删除停车记录")
    @DeleteMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> deleteParkingRecord(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            parkingService.deleteParkingRecord(id);
            response.put("code", 200);
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取用户停车优惠券
     */
    @Operation(summary = "获取用户停车优惠券")
    @GetMapping("/coupons")
    public ResponseEntity<Map<String, Object>> getUserParkingCoupons(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<UserParkingCoupon> coupons = parkingService.getUserParkingCoupons(userId, status);
            response.put("code", 200);
            response.put("message", "获取成功");
            response.put("data", coupons);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 申请开具发票
     */
    @Operation(summary = "申请开具发票")
    @PostMapping("/invoice")
    public ResponseEntity<Map<String, Object>> requestInvoice(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long recordId = Long.valueOf(request.get("recordId").toString());
            Integer invoiceType = Integer.valueOf(request.get("invoiceType").toString());
            String invoiceHeader = request.get("invoiceHeader").toString();
            String taxNumber = request.containsKey("taxNumber") ? 
                request.get("taxNumber").toString() : null;
            
            ParkingInvoice invoice = parkingService.requestInvoice(
                userId, recordId, invoiceType, invoiceHeader, taxNumber);
            response.put("code", 200);
            response.put("message", "申请成功");
            response.put("data", invoice);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "申请失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 扫描会员卡出场
     */
    @Operation(summary = "扫描会员卡出场")
    @PostMapping("/exit-with-member-card")
    public ResponseEntity<Map<String, Object>> exitWithMemberCard(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long cardId = Long.valueOf(request.get("cardId").toString());
            String plateNumber = request.get("plateNumber").toString();
            Long parkingLotId = Long.valueOf(request.get("parkingLotId").toString());
            
            Map<String, Object> result = parkingService.exitWithMemberCard(
                userId, cardId, plateNumber, parkingLotId);
            response.put("code", 200);
            response.put("message", "处理成功");
            response.put("data", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
