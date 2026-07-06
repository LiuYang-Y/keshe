package com.example.xupt.service;

import com.example.xupt.pojo.Notice;
import com.example.xupt.pojo.Result;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NoticeService {
    
    /**
     * 获取所有通知
     * @return 通知列表
     */
    Result<List<Notice>> getAllNotices();
    
    /**
     * 根据ID获取通知
     * @param id 通知ID
     * @return 通知信息
     */
    Result<Notice> getNoticeById(Integer id);
    
    /**
     * 添加通知
     * @param notice 通知信息
     * @return 添加结果
     */
    Result<?> addNotice(Notice notice);
    
    /**
     * 更新通知
     * @param notice 通知信息
     * @return 更新结果
     */
    Result<?> updateNotice(Notice notice);
    
    /**
     * 删除通知
     * @param id 通知ID
     * @return 删除结果
     */
    Result<?> deleteNotice(Integer id);
    
    /**
     * 批量删除通知
     * @param ids 通知ID列表
     * @return 删除结果
     */
    Result<?> batchDeleteNotices(List<Integer> ids);
    
    /**
     * 根据标题模糊查询通知
     * @param title 标题关键字
     * @return 通知列表
     */
    Result<List<Notice>> getNoticesByTitle(String title);
    
    /**
     * 根据标签查询通知
     * @param tag 标签
     * @return 通知列表
     */
    Result<List<Notice>> getNoticesByTag(String tag);
} 