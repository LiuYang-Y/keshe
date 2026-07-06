package com.example.xupt.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 通知实体类
 */
@Data
public class Notice {
    /**
     * 主键ID
     */
    private Integer id;
    
    /**
     * 通知标题
     */
    private String title;
    
    /**
     * 通知内容
     */
    private String content;
    
    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;
    
    /**
     * 通知标签，多个标签用逗号分隔
     */
    private String tags;
} 