package com.example.xupt.controller;

import com.example.xupt.pojo.Article;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.ArticleService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文章管理控制器
 */
@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 获取文章列表
     * @param title 文章标题（可选）
     * @param status 状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 文章列表及分页信息
     */
    @GetMapping("/list")
    public Result<PageInfo<Article>> getArticleList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> params = new HashMap<>();
        params.put("title", title);
        params.put("status", status);
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        
        PageInfo<Article> pageInfo = articleService.getArticleList(params);
        return Result.success(pageInfo);
    }

    /**
     * 获取文章详情
     * @param id 文章ID
     * @return 文章详情
     */
    @GetMapping("/{id}")
    public Result<Article> getArticleById(@PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        if (article != null) {
            return Result.success(article);
        } else {
            return Result.error("文章不存在");
        }
    }

    /**
     * 添加文章
     * @param article 文章信息
     * @return 添加结果
     */
    @PostMapping
    public Result<?> addArticle(@RequestBody Article article) {
        return articleService.addArticle(article);
    }

    /**
     * 更新文章
     * @param id 文章ID
     * @param article 文章信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<?> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        article.setId(id);
        return articleService.updateArticle(article);
    }

    /**
     * 删除文章
     * @param id 文章ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteArticle(@PathVariable Long id) {
        return articleService.deleteArticle(id);
    }

    /**
     * 更新文章状态
     * @param id 文章ID
     * @param status 状态值
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<?> updateArticleStatus(@PathVariable Long id, @RequestParam Integer status) {
        return articleService.updateArticleStatus(id, status);
    }

    /**
     * 增加文章浏览量
     * @param id 文章ID
     * @return 更新结果
     */
    @PutMapping("/{id}/view")
    public Result<?> incrementViewCount(@PathVariable Long id) {
        return articleService.incrementViewCount(id);
    }

    /**
     * 上传文章封面图
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping("/upload/cover")
    public Result<String> uploadArticleCover(@RequestParam("file") MultipartFile file) {
        return articleService.uploadArticleCover(file);
    }

    /**
     * 上传文章内容图片
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping("/upload/image")
    public Result<String> uploadArticleImage(@RequestParam("file") MultipartFile file) {
        return articleService.uploadArticleImage(file);
    }

    /**
     * 获取文章统计数据
     * @return 统计结果
     */
    @GetMapping("/stats")
    public Result<Map<String, Integer>> getArticleStats() {
        Map<String, Integer> stats = articleService.getArticleStats();
        return Result.success(stats);
    }
} 