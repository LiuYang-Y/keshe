package com.example.xupt.controller;

import com.example.xupt.pojo.Notice;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.NoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 通知管理控制器
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {
    private static final Logger LOGGER = LoggerFactory.getLogger(NoticeController.class);

    @Autowired
    private NoticeService noticeService;

    /**
     * 获取所有通知
     * @return 通知列表
     */
    @GetMapping("/list")
    public Result<List<Notice>> getAllNotices() {
        LOGGER.info("获取所有通知列表");
        return noticeService.getAllNotices();
    }

    /**
     * 获取启用的通知列表（为了与前端API一致，实际上返回全部通知）
     * @return 通知列表
     */
    @GetMapping("/enabled")
    public Result<List<Notice>> getEnabledNotices() {
        LOGGER.info("获取启用的通知列表");
        return noticeService.getAllNotices();
    }

    /**
     * 根据ID获取通知
     * @param id 通知ID
     * @return 通知信息
     */
    @GetMapping("/{id}")
    public Result<Notice> getNoticeById(@PathVariable Integer id) {
        LOGGER.info("获取通知，id={}", id);
        return noticeService.getNoticeById(id);
    }

    /**
     * 添加通知
     * @param notice 通知信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addNotice(@RequestBody Notice notice) {
        LOGGER.info("添加通知: {}", notice);
        return noticeService.addNotice(notice);
    }

    /**
     * 更新通知
     * @param notice 通知信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateNotice(@RequestBody Notice notice) {
        LOGGER.info("更新通知: {}", notice);
        return noticeService.updateNotice(notice);
    }

    /**
     * 删除通知
     * @param id 通知ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteNotice(@PathVariable Integer id) {
        LOGGER.info("删除通知，id={}", id);
        return noticeService.deleteNotice(id);
    }

    /**
     * 批量删除通知
     * @param params 包含ids字段的参数
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    public Result<?> batchDeleteNotices(@RequestBody Map<String, List<Integer>> params) {
        List<Integer> ids = params.get("ids");
        LOGGER.info("批量删除通知，ids={}", ids);
        return noticeService.batchDeleteNotices(ids);
    }

    /**
     * 根据标题搜索通知
     * @param title 标题关键字
     * @return 通知列表
     */
    @GetMapping("/search/title")
    public Result<List<Notice>> searchNoticesByTitle(@RequestParam String title) {
        LOGGER.info("根据标题搜索通知，title={}", title);
        return noticeService.getNoticesByTitle(title);
    }

    /**
     * 根据标签搜索通知
     * @param tag 标签
     * @return 通知列表
     */
    @GetMapping("/search/tag")
    public Result<List<Notice>> searchNoticesByTag(@RequestParam String tag) {
        LOGGER.info("根据标签搜索通知，tag={}", tag);
        return noticeService.getNoticesByTag(tag);
    }
} 