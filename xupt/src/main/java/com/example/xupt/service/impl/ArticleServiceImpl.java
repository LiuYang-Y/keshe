package com.example.xupt.service.impl;

import com.example.xupt.mapper.ArticleMapper;
import com.example.xupt.pojo.Article;
import com.example.xupt.pojo.Result;
import com.example.xupt.service.ArticleService;
import com.example.xupt.utils.FileUploadUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文章服务实现类
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private FileUploadUtil fileUploadUtil;

    @Override
    public PageInfo<Article> getArticleList(Map<String, Object> params) {
        Integer pageNum = (Integer) params.getOrDefault("pageNum", 1);
        Integer pageSize = (Integer) params.getOrDefault("pageSize", 10);
        
        PageHelper.startPage(pageNum, pageSize);
        List<Article> articles = articleMapper.selectArticlesByParams(params);
        return new PageInfo<>(articles);
    }

    @Override
    public Article getArticleById(Long id) {
        return articleMapper.selectArticleById(id);
    }

    @Override
    @Transactional
    public Result<?> addArticle(Article article) {
        if (article.getViewCount() == null) {
            article.setViewCount(0);
        }
        
        int rows = articleMapper.insertArticle(article);
        if (rows > 0) {
            return Result.success(article.getId(), "文章添加成功");
        } else {
            return Result.error("文章添加失败");
        }
    }

    @Override
    @Transactional
    public Result<?> updateArticle(Article article) {
        int rows = articleMapper.updateArticle(article);
        if (rows > 0) {
            return Result.success(null, "文章更新成功");
        } else {
            return Result.error("文章更新失败或文章不存在");
        }
    }

    @Override
    @Transactional
    public Result<?> deleteArticle(Long id) {
        int rows = articleMapper.deleteArticle(id);
        if (rows > 0) {
            return Result.success(null, "文章删除成功");
        } else {
            return Result.error("文章删除失败或文章不存在");
        }
    }

    @Override
    @Transactional
    public Result<?> updateArticleStatus(Long id, Integer status) {
        int rows = articleMapper.updateArticleStatus(id, status);
        if (rows > 0) {
            return Result.success(null, status == 1 ? "文章已上架" : "文章已下架");
        } else {
            return Result.error("状态更新失败或文章不存在");
        }
    }

    @Override
    @Transactional
    public Result<?> incrementViewCount(Long id) {
        int rows = articleMapper.incrementViewCount(id);
        if (rows > 0) {
            return Result.success();
        } else {
            return Result.error("更新浏览量失败或文章不存在");
        }
    }

    @Override
    public Result<String> uploadArticleCover(MultipartFile file) {
        try {
            String fileUrl = fileUploadUtil.uploadFile(file, "article/cover");
            return Result.success(fileUrl, "上传成功");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Integer> getArticleStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", articleMapper.countArticles());
        stats.put("published", articleMapper.countPublishedArticles());
        stats.put("draft", stats.get("total") - stats.get("published"));
        return stats;
    }

    @Override
    public Result<String> uploadArticleImage(MultipartFile file) {
        try {
            // 指定上传到不同的目录，以区分封面和内容图片
            // 使用指定的articleinfopic目录而不是article/content
            String uploadDir = "D:/Code/ShoppingMall/articleinfopic";
            
            // 获取文件原始名称
            String originalFilename = file.getOriginalFilename();
            
            // 获取文件后缀
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            // 生成新的文件名
            String fileName = UUID.randomUUID().toString().replaceAll("-", "") + suffix;
            
            // 按日期生成目录
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String datePath = sdf.format(new Date());
            
            // 创建目录
            String targetDir = uploadDir + "/" + datePath;
            File dir = new File(targetDir);
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    throw new IOException("创建目录失败: " + targetDir);
                }
            }
            
            // 创建目标文件
            File targetFile = new File(targetDir + "/" + fileName);
            
            // 保存文件
            file.transferTo(targetFile);
            
            // 返回文件URL - 修改为绝对路径
            String fileUrl = "http://localhost:8080/articleinfopic/" + datePath + "/" + fileName;
            return Result.success(fileUrl, "上传成功");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }
} 