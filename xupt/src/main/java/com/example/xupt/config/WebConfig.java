package com.example.xupt.config;

import com.example.xupt.interceptors.AdminInterceptor;
import com.example.xupt.interceptors.LoginInterceptor;
import jakarta.annotation.Resource;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Resource
    LoginInterceptor loginInterceptor;
    
    @Resource
    AdminInterceptor adminInterceptor;

    @Value("${user.avatar.upload.path:D:/Code/ShoppingMall/avatar}")
    private String avatarUploadPath;

    @Value("${upload.path.product:D:/Code/ShoppingMall/productpic}")
    private String productUploadPath;

    @Value("${upload.path.description:D:/Code/ShoppingMall/productInfopic}")
    private String descriptionUploadPath;

    @Value("${upload.temp:D:/Code/ShoppingMall/temp}")
    private String tempUploadPath;
    
    @Value("${upload.path.carousel:D:/Code/ShoppingMall/lunbopic}")
    private String carouselUploadPath;

    @Value("${file.upload.path:D:/Code/ShoppingMall/upload}")
    private String fileUploadPath;
    
    // 添加文章内容图片路径
    private String articleImagePath = "D:/Code/ShoppingMall/articleinfopic";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置轮播图资源访问路径
        registry.addResourceHandler("/lunbopic/**")
                .addResourceLocations("file:" + carouselUploadPath + "/")
                .setCachePeriod(3600) // 缓存一小时
                .resourceChain(true);
        
        // 配置商品图片访问路径
        registry.addResourceHandler("/productpic/**")
                .addResourceLocations("file:" + productUploadPath + "/")
                .setCachePeriod(3600) // 缓存一小时
                .resourceChain(true);
                
        // 配置商品描述图片访问路径
        registry.addResourceHandler("/productinfopic/**")
                .addResourceLocations("file:" + descriptionUploadPath + "/")
                .setCachePeriod(3600) // 缓存一小时
                .resourceChain(true);
                
        // 配置临时文件访问路径
        registry.addResourceHandler("/temp/**")
                .addResourceLocations("file:" + tempUploadPath + "/")
                .setCachePeriod(0) // 不缓存临时文件
                .resourceChain(true);

        // 配置头像访问路径
        registry.addResourceHandler("/avatar/**")
                .addResourceLocations("file:" + avatarUploadPath + "/")
                .setCachePeriod(3600); // 缓存一小时
                
        // 配置文章上传文件访问路径
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + fileUploadPath + "/")
                .setCachePeriod(3600); // 缓存一小时
                
        // 配置文章内容图片访问路径
        registry.addResourceHandler("/articleinfopic/**")
                .addResourceLocations("file:" + articleImagePath + "/")
                .setCachePeriod(3600); // 缓存一小时
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录拦截器 - 所有需要登录的接口都要经过此拦截器
        registry.addInterceptor(loginInterceptor)
                .excludePathPatterns(
                        "/auth/register",
                        "/auth/admin/register",
                        "/auth/login",
                        "/auth/sendCode",
                        "/auth/login/code",
                        "/auth/forget/sendCode",
                        "/auth/forget/reset",
                        "/productpic/**",     // 允许匿名访问商品图片
                        "/productinfopic/**", // 允许匿名访问商品描述图片
                        "/temp/**",           // 允许匿名访问临时文件
                        "/avatar/**",         // 允许匿名访问头像图片
                        "/lunbopic/**",       // 允许匿名访问轮播图图片
                        "/articleinfopic/**", // 允许匿名访问文章内容图片
                        "/upload/**",         // 允许匿名访问上传文件
                        "/upload/article/cover/**", // 允许匿名访问文章封面图片
                        "/carousel/upload",   // 允许匿名访问轮播图上传接口
                        "/pay-success",       // 允许匿名访问支付成功回调
                        "/pay-fail",          // 允许匿名访问支付失败回调
                        "/orders-list",       // 允许匿名访问订单列表重定向
                        "/api/pay/notify/**", // 允许匿名访问支付异步通知
                        "/api/pay/return",    // 允许匿名访问支付同步通知
                        "/product/pic/**",     // 允许匿名访问商品图片API
                        "/api/spark/**"        // 允许匿名访问星火大模型API
                );
        
        // 管理员拦截器 - 所有管理员接口都要经过此拦截器
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/auth/admin/**",       // 管理员API路径
                        "/admin/**"             // 其他管理员路径
                )
                .excludePathPatterns(
                        "/auth/admin/login",    // 管理员登录接口不需要拦截
                        "/auth/admin/register", // 管理员注册接口不需要拦截
                        "/productpic/**",       // 允许匿名访问商品图片
                        "/productinfopic/**",   // 允许匿名访问商品描述图片
                        "/temp/**",             // 允许匿名访问临时文件
                        "/avatar/**",           // 允许匿名访问头像图片
                        "/lunbopic/**",         // 允许匿名访问轮播图图片
                        "/articleinfopic/**",   // 允许匿名访问文章内容图片
                        "/upload/**",           // 允许匿名访问上传文件
                        "/upload/article/cover/**", // 允许匿名访问文章封面图片
                        "/carousel/upload",     // 允许匿名访问轮播图上传接口
                        "/pay-success",         // 允许匿名访问支付成功回调
                        "/pay-fail",            // 允许匿名访问支付失败回调
                        "/orders-list",         // 允许匿名访问订单列表重定向
                        "/api/pay/notify/**",   // 允许匿名访问支付异步通知
                        "/api/pay/return",      // 允许匿名访问支付同步通知
                        "/product/pic/**",       // 允许匿名访问商品图片API
                        "/api/spark/**"          // 允许匿名访问星火大模型API
                );
    }
    
    /**
     * 配置消息转换器，确保支持 application/json;charset=UTF-8 内容类型
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        // 支持多种媒体类型，包含charset的json
        converter.setSupportedMediaTypes(Arrays.asList(
                MediaType.APPLICATION_JSON,
                MediaType.valueOf("application/json;charset=UTF-8"),
                MediaType.valueOf("application/json;charset=utf-8")
        ));
        converters.add(0, converter); // 优先使用我们配置的转换器
    }

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.defaultContentType(MediaType.APPLICATION_JSON);
    }
    
    /**
     * 配置文件上传解析器
     */
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
    
    /**
     * 配置上传文件大小限制
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        // 单个文件大小限制
        factory.setMaxFileSize(DataSize.ofMegabytes(10));
        // 总上传数据大小限制
        factory.setMaxRequestSize(DataSize.ofMegabytes(30));
        return factory.createMultipartConfig();
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173") // 前端开发服务器地址
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // 1小时内不需要再预检（发OPTIONS请求）
    }
}