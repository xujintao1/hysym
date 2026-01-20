package com.mallmember.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码生成工具类
 * 使用Google ZXing库生成真实可扫描的二维码
 */
public class QRCodeUtil {
    
    /**
     * 生成二维码图片（PNG格式字节数组）
     * 
     * @param content 二维码内容
     * @param width 宽度（像素）
     * @param height 高度（像素）
     * @return PNG格式的字节数组
     */
    public static byte[] generateQRCodeImage(String content, int width, int height) throws WriterException, IOException {
        // 设置二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // 高容错率
        hints.put(EncodeHintType.MARGIN, 1); // 边距
        
        // 生成二维码矩阵
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        
        // 转换为BufferedImage
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        
        // 转换为字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "PNG", outputStream);
        
        return outputStream.toByteArray();
    }
    
    /**
     * 生成二维码图片（默认400x400像素）
     * 
     * @param content 二维码内容
     * @return PNG格式的字节数组
     */
    public static byte[] generateQRCodeImage(String content) throws WriterException, IOException {
        return generateQRCodeImage(content, 400, 400);
    }
}
