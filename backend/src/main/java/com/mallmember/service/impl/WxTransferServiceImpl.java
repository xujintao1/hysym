package com.mallmember.service.impl;

import com.mallmember.service.WxTransferService;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.transferbatch.TransferBatchService;
import com.wechat.pay.java.service.transferbatch.model.InitiateBatchTransferRequest;
import com.wechat.pay.java.service.transferbatch.model.InitiateBatchTransferResponse;
import com.wechat.pay.java.service.transferbatch.model.TransferDetailInput;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

/**
 * 微信商家转账服务实现
 * 
 * 使用官方 wechatpay-java SDK
 * 接口文档：https://pay.weixin.qq.com/docs/merchant/apis/batch-transfer-to-balance/transfer-batch/initiate-batch-transfer.html
 */
@Slf4j
@Service
public class WxTransferServiceImpl implements WxTransferService {
    
    @Value("${wx.pay.transfer.enabled:false}")
    private boolean transferEnabled;
    
    @Value("${wx.pay.appId:}")
    private String appId;
    
    @Value("${wx.pay.mchId:}")
    private String mchId;
    
    @Value("${wx.pay.api-v3-key:}")
    private String apiV3Key;
    
    @Value("${wx.pay.private-key-path:}")
    private String privateKeyPath;  // 私钥文件路径，如 classpath:cert/apiclient_key.pem
    
    @Value("${wx.pay.merchant-serial-number:}")
    private String merchantSerialNumber;  // 商户API证书序列号
    
    private TransferBatchService transferBatchService;
    
    @PostConstruct
    public void init() {
        if (transferEnabled && !mchId.isEmpty() && !apiV3Key.isEmpty()) {
            try {
                // 构建微信支付V3配置（自动获取平台证书）
                Config config = new RSAAutoCertificateConfig.Builder()
                        .merchantId(mchId)
                        .privateKeyFromPath(privateKeyPath)
                        .merchantSerialNumber(merchantSerialNumber)
                        .apiV3Key(apiV3Key)
                        .build();
                
                // 初始化转账服务
                transferBatchService = new TransferBatchService.Builder().config(config).build();
                log.info("✅ 微信商家转账服务初始化成功");
            } catch (Exception e) {
                log.error("❌ 微信商家转账服务初始化失败: {}", e.getMessage());
                transferBatchService = null;
            }
        }
    }
    
    @Override
    public String transferToBalance(String outDetailNo, String openid, BigDecimal amount, String remark) {
        log.info("发起微信转账: outDetailNo={}, openid={}, amount={}, remark={}", 
                outDetailNo, openid, amount, remark);
        
        // 测试模式：模拟转账成功
        if (!transferEnabled) {
            String mockTransferNo = "MOCK_" + System.currentTimeMillis();
            log.info("📝 [测试模式] 模拟转账成功: transferNo={}, amount={}元", mockTransferNo, amount);
            return mockTransferNo;
        }
        
        // 参数校验
        if (openid == null || openid.isEmpty()) {
            throw new RuntimeException("收款人openid不能为空");
        }
        if (amount.compareTo(new BigDecimal("0.3")) < 0) {
            throw new RuntimeException("单笔转账金额最低0.3元");
        }
        if (amount.compareTo(new BigDecimal("20000")) > 0) {
            throw new RuntimeException("单笔转账金额最高20000元");
        }
        
        // 检查服务是否初始化
        if (transferBatchService == null) {
            log.error("❌ 转账服务未初始化，请检查配置");
            throw new RuntimeException("转账服务未初始化，请检查微信支付配置");
        }
        
        try {
            // 生成批次号
            String batchNo = generateBatchNo();
            // 金额转换为分
            long amountInFen = amount.multiply(new BigDecimal("100")).longValue();
            
            // 构建转账明细
            TransferDetailInput detail = new TransferDetailInput();
            detail.setOutDetailNo(outDetailNo);
            detail.setTransferAmount(amountInFen);
            detail.setTransferRemark(remark != null && remark.length() > 32 ? remark.substring(0, 32) : remark);
            detail.setOpenid(openid);
            
            // 构建批量转账请求
            InitiateBatchTransferRequest request = new InitiateBatchTransferRequest();
            request.setAppid(appId);
            request.setOutBatchNo(batchNo);
            request.setBatchName("店内消费结算");
            request.setBatchRemark("商贸城会员系统-店内消费收入");
            request.setTotalAmount(amountInFen);
            request.setTotalNum(1);
            request.setTransferDetailList(Collections.singletonList(detail));
            
            // 调用微信商家转账API
            InitiateBatchTransferResponse response = transferBatchService.initiateBatchTransfer(request);
            
            log.info("✅ 微信转账成功: batchNo={}, batchId={}, openid={}, amount={}元", 
                    batchNo, response.getBatchId(), openid, amount);
            
            return response.getBatchId();
            
        } catch (Exception e) {
            log.error("❌ 微信转账失败: {}", e.getMessage(), e);
            throw new RuntimeException("转账失败: " + e.getMessage());
        }
    }
    
    @Override
    public String queryTransferStatus(String outDetailNo) {
        log.info("查询转账状态: outDetailNo={}", outDetailNo);
        
        if (!transferEnabled) {
            return "SUCCESS";  // 模拟成功
        }
        
        // TODO: 调用微信支付查询接口
        // GET https://api.mch.weixin.qq.com/v3/transfer/batches/out-batch-no/{out_batch_no}/details/out-detail-no/{out_detail_no}
        
        return "SUCCESS";
    }
    
    /**
     * 生成批次号（商户系统唯一）
     */
    private String generateBatchNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        int random = (int) (Math.random() * 10000);
        return "TF" + timestamp + String.format("%04d", random);
    }
}
