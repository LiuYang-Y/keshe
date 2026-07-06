package com.example.xupt.service.impl;

import com.example.xupt.mapper.NoticeMapper;
import com.example.xupt.pojo.Notice;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.NoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 通知服务实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {
    private static final Logger LOGGER = LoggerFactory.getLogger(NoticeServiceImpl.class);

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public Result<List<Notice>> getAllNotices() {
        try {
            List<Notice> noticeList = noticeMapper.selectAllNotices();
            return Result.success(noticeList);
        } catch (Exception e) {
            LOGGER.error("获取通知列表失败", e);
            return Result.error("获取通知列表失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Notice> getNoticeById(Integer id) {
        try {
            if (id == null) {
                return Result.error("通知ID不能为空");
            }
            
            Notice notice = noticeMapper.selectNoticeById(id);
            if (notice == null) {
                return Result.error("通知不存在");
            }
            
            return Result.success(notice);
        } catch (Exception e) {
            LOGGER.error("获取通知详情失败", e);
            return Result.error("获取通知详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<?> addNotice(Notice notice) {
        try {
            if (notice == null) {
                return Result.error("通知信息不能为空");
            }
            
            if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
                return Result.error("通知标题不能为空");
            }
            
            if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
                return Result.error("通知内容不能为空");
            }
            
            int result = noticeMapper.insertNotice(notice);
            if (result > 0) {
                return Result.success(notice.getId(), "添加通知成功");
            } else {
                return Result.error("添加通知失败");
            }
        } catch (Exception e) {
            LOGGER.error("添加通知失败", e);
            return Result.error("添加通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<?> updateNotice(Notice notice) {
        try {
            if (notice == null) {
                return Result.error("通知信息不能为空");
            }
            
            if (notice.getId() == null) {
                return Result.error("通知ID不能为空");
            }
            
            if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
                return Result.error("通知标题不能为空");
            }
            
            if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
                return Result.error("通知内容不能为空");
            }
            
            // 检查通知是否存在
            Notice existNotice = noticeMapper.selectNoticeById(notice.getId());
            if (existNotice == null) {
                return Result.error("要更新的通知不存在");
            }
            
            int result = noticeMapper.updateNotice(notice);
            if (result > 0) {
                return Result.success(null, "更新通知成功");
            } else {
                return Result.error("更新通知失败");
            }
        } catch (Exception e) {
            LOGGER.error("更新通知失败", e);
            return Result.error("更新通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<?> deleteNotice(Integer id) {
        try {
            if (id == null) {
                return Result.error("通知ID不能为空");
            }
            
            // 检查通知是否存在
            Notice existNotice = noticeMapper.selectNoticeById(id);
            if (existNotice == null) {
                return Result.error("要删除的通知不存在");
            }
            
            int result = noticeMapper.deleteNotice(id);
            if (result > 0) {
                return Result.success(null, "删除通知成功");
            } else {
                return Result.error("删除通知失败");
            }
        } catch (Exception e) {
            LOGGER.error("删除通知失败", e);
            return Result.error("删除通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<?> batchDeleteNotices(List<Integer> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("通知ID列表不能为空");
            }
            
            int result = noticeMapper.batchDeleteNotices(ids);
            if (result > 0) {
                return Result.success(null, "批量删除通知成功，共删除" + result + "条记录");
            } else {
                return Result.error("批量删除通知失败");
            }
        } catch (Exception e) {
            LOGGER.error("批量删除通知失败", e);
            return Result.error("批量删除通知失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Notice>> getNoticesByTitle(String title) {
        try {
            if (title == null || title.trim().isEmpty()) {
                return getAllNotices();
            }
            
            List<Notice> noticeList = noticeMapper.selectNoticesByTitle(title);
            return Result.success(noticeList);
        } catch (Exception e) {
            LOGGER.error("根据标题查询通知失败", e);
            return Result.error("根据标题查询通知失败：" + e.getMessage());
        }
    }

    @Override
    public Result<List<Notice>> getNoticesByTag(String tag) {
        try {
            if (tag == null || tag.trim().isEmpty()) {
                return getAllNotices();
            }
            
            List<Notice> noticeList = noticeMapper.selectNoticesByTag(tag);
            return Result.success(noticeList);
        } catch (Exception e) {
            LOGGER.error("根据标签查询通知失败", e);
            return Result.error("根据标签查询通知失败：" + e.getMessage());
        }
    }
} 