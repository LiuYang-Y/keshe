-- 创建购物车表
CREATE TABLE IF NOT EXISTS cart
(
    id         bigint auto_increment comment '购物车ID'
        primary key,
    user_id    bigint                              not null comment '用户ID',
    product_id bigint                              not null comment '商品ID',
    quantity   int       default 1                 not null comment '商品数量',
    created_at timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint cart_ibfk_1
        foreign key (user_id) references user (id),
    constraint cart_ibfk_2
        foreign key (product_id) references product (id)
)
    comment '购物车表' row_format = DYNAMIC;

-- 创建索引
CREATE INDEX IF NOT EXISTS product_id
    ON cart (product_id);

CREATE INDEX IF NOT EXISTS user_id
    ON cart (user_id); 