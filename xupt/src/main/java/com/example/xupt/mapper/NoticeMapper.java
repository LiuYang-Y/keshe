package com.example.xupt.mapper;

import com.example.xupt.pojo.Notice;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 通知Mapper接口
 */
@Mapper
public interface NoticeMapper {
    
    /**
     * 获取所有通知
     * @return 通知列表
     */
    @Select("SELECT * FROM notice ORDER BY time DESC")
    List<Notice> selectAllNotices();
    
    /**
     * 根据ID获取通知
     * @param id 通知ID
     * @return 通知信息
     */
    @Select("SELECT * FROM notice WHERE id = #{id}")
    Notice selectNoticeById(Integer id);
    
    /**
     * 插入通知
     * @param notice 通知信息
     * @return 影响行数
     */
    @Insert("INSERT INTO notice(title, content, tags) VALUES(#{title}, #{content}, #{tags})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertNotice(Notice notice);
    
    /**
     * 更新通知
     * @param notice 通知信息
     * @return 影响行数
     */
    @Update("UPDATE notice SET title = #{title}, content = #{content}, tags = #{tags} WHERE id = #{id}")
    int updateNotice(Notice notice);
    
    /**
     * 删除通知
     * @param id 通知ID
     * @return 影响行数
     */
    @Delete("DELETE FROM notice WHERE id = #{id}")
    int deleteNotice(Integer id);
    
    /**
     * 批量删除通知
     * @param ids 通知ID列表
     * @return 影响行数
     */
    @Delete("<script>DELETE FROM notice WHERE id IN <foreach collection='list' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int batchDeleteNotices(List<Integer> ids);
    
    /**
     * 根据标题模糊查询通知
     * @param title 标题关键字
     * @return 通知列表
     */
    @Select("SELECT * FROM notice WHERE title LIKE CONCAT('%', #{title}, '%') ORDER BY time DESC")
    List<Notice> selectNoticesByTitle(String title);
    
    /**
     * 根据标签查询通知
     * @param tag 标签
     * @return 通知列表
     */
    @Select("SELECT * FROM notice WHERE tags LIKE CONCAT('%', #{tag}, '%') ORDER BY time DESC")
    List<Notice> selectNoticesByTag(String tag);
} 