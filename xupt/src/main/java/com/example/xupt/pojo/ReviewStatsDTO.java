package com.example.xupt.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评价统计数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewStatsDTO {
    /**
     * 总评价数
     */
    private Integer totalReviews = 0;
    
    /**
     * 待审核评价数
     */
    private Integer pendingReviews = 0;
    
    /**
     * 已通过评价数
     */
    private Integer approvedReviews = 0;
    
    /**
     * 已拒绝评价数
     */
    private Integer rejectedReviews = 0;
    
    /**
     * 平均评分
     */
    private Double avgRating = 0.0;
} 