package com.mallmember.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * MyBatis-Plus 字段自动填充处理器
 * 使用北京时间（Asia/Shanghai）
 */
@Component
public class MetaObjectHandlerConfig implements MetaObjectHandler {

    private static final ZoneId BEIJING_ZONE = ZoneId.of("Asia/Shanghai");

    @Override
    public void insertFill(MetaObject metaObject) {
        // 插入时自动填充创建时间和更新时间（使用北京时间）
        LocalDateTime now = LocalDateTime.now(BEIJING_ZONE);
        
        // 支持 createTime/updateTime 命名
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        
        // 支持 createdAt/updatedAt 命名（会员卡交易记录使用）
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时自动填充更新时间（使用北京时间）
        LocalDateTime now = LocalDateTime.now(BEIJING_ZONE);
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, now);
    }
}
