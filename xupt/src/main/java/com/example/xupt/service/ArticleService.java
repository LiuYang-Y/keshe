package com.example.xupt.service;

import com.example.xupt.pojo.Article;
import com.example.xupt.pojo.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文章服务接口
 */
public interface ArticleService {
    
    /**
     * 获取文章列表（分页）
     * @param params 查询参数 (title, status, pageNum, pageSize)
     * @return 文章分页结果
     */
    PageInfo<Article> getArticleList(Map<String, Object> params);
    
    /**
     * 获取文章详情
     * @param id 文章ID
     * @return 文章详情
     */
    Article getArticleById(Long id);
    
    /**
     * 添加文章
     * @param article 文章信息
     * @return 添加结果
     */
    Result<?> addArticle(Article article);
    
    /**
     * 更新文章
     * @param article 文章信息
     * @return 更新结果
     */
    Result<?> updateArticle(Article article);
    
    /**
     * 删除文章
     * @param id 文章ID
     * @return 删除结果
     */
    Result<?> deleteArticle(Long id);
    
    /**
     * 更新文章状态
     * @param id 文章ID
     * @param status 状态(0下架,1上架)
     * @return 更新结果
     */
    Result<?> updateArticleStatus(Long id, Integer status);
    
    /**
     * 增加文章浏览量
     * @param id 文章ID
     * @return 更新结果
     */
    Result<?> incrementViewCount(Long id);
    
    /**
     * 上传文章封面图
     * @param file 图片文件
     * @return 上传结果，包含图片URL
     */
    Result<String> uploadArticleCover(MultipartFile file);
    
    /**
     * 上传文章内容图片
     * @param file 图片文件
     * @return 上传结果，包含图片URL
     */
    Result<String> uploadArticleImage(MultipartFile file);
    
    /**
     * 获取文章统计数据
     * @return 统计结果
     */
    Map<String, Integer> getArticleStats();
} 