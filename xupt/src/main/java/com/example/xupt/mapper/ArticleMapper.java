package com.example.xupt.mapper;

import com.example.xupt.pojo.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 文章数据库操作接口
 */
@Mapper
public interface ArticleMapper {
    
    /**
     * 获取所有文章
     * @return 文章列表
     */
    List<Article> selectAllArticles();
    
    /**
     * 根据ID获取文章
     * @param id 文章ID
     * @return 文章信息
     */
    Article selectArticleById(@Param("id") Long id);
    
    /**
     * 添加文章
     * @param article 文章信息
     * @return 影响行数
     */
    int insertArticle(Article article);
    
    /**
     * 更新文章
     * @param article 文章信息
     * @return 影响行数
     */
    int updateArticle(Article article);
    
    /**
     * 删除文章
     * @param id 文章ID
     * @return 影响行数
     */
    int deleteArticle(@Param("id") Long id);
    
    /**
     * 更新文章状态
     * @param id 文章ID
     * @param status 状态值
     * @return 影响行数
     */
    int updateArticleStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 增加文章浏览量
     * @param id 文章ID
     * @return 影响行数
     */
    int incrementViewCount(@Param("id") Long id);
    
    /**
     * 根据条件查询文章列表
     * @param params 查询参数
     * @return 文章列表
     */
    List<Article> selectArticlesByParams(Map<String, Object> params);
    
    /**
     * 统计文章总数
     * @return 文章总数
     */
    int countArticles();
    
    /**
     * 统计已发布文章数
     * @return 已发布文章数
     */
    int countPublishedArticles();
} 