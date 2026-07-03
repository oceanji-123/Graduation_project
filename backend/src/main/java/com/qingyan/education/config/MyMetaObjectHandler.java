package com.qingyan.education.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.qingyan.education.common.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", Date.class, new Date());
        String userId = UserContext.getUserId();
        if (userId != null) {
            this.strictInsertFill(metaObject, "createTeacherId", Long.class, Long.parseLong(userId));
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
    }
}