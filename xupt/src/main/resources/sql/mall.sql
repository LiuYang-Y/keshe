create table article
(
    id          bigint auto_increment
        primary key,
    title       varchar(200)                        not null comment '资讯标题',
    content     longtext                            not null comment '资讯内容',
    summary     varchar(500)                        null comment '资讯摘要',
    cover_image varchar(255)                        null comment '封面图片URL',
    view_count  int       default 0                 null comment '浏览量',
    status      tinyint   default 1                 not null comment '状态(0下架,1上架)',
    created_at  timestamp default CURRENT_TIMESTAMP null,
    updated_at  timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
)
    row_format = DYNAMIC;

create table category
(
    id          bigint auto_increment comment '分类ID'
        primary key,
    name        varchar(50)                         not null comment '分类名称',
    description text                                null comment '分类描述',
    created_at  timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at  timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '商品分类表' row_format = DYNAMIC;

create table notice
(
    id      int auto_increment
        primary key,
    title   varchar(255)                       not null,
    content text                               not null,
    time    datetime default CURRENT_TIMESTAMP not null,
    tags    varchar(255)                       null comment '公告标签'
)
    row_format = DYNAMIC;

create table product
(
    id              bigint auto_increment comment '商品ID'
        primary key,
    name            varchar(100)                        not null comment '商品名称',
    description     longtext                            null comment '商品描述',
    price           decimal(10, 2)                      not null comment '商品价格',
    stock           int       default 0                 not null comment '库存数量',
    category_id     bigint                              not null comment '分类ID',
    image_url       varchar(255)                        null comment '商品图片URL',
    sales_count     int       default 0                 not null comment '销量',
    status          tinyint   default 1                 not null comment '商品状态:0下架,1上架',
    created_at      timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at      timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    predicted_price decimal(10, 2)                      null comment '预测价格',
    constraint fk_product_category
        foreign key (category_id) references category (id)
            on update cascade
)
    comment '商品信息表' row_format = DYNAMIC;

create table carousel_item
(
    id          bigint auto_increment
        primary key,
    image_url   varchar(255)         not null comment '轮播图片URL',
    tag         varchar(50)          null comment '标签文本',
    title       varchar(100)         not null comment '标题',
    description text                 null comment '描述文本',
    product_id  bigint     default 0 not null comment '商品id',
    sort_order  int        default 0 null comment '排序顺序',
    status      tinyint(1) default 1 null comment '状态：0-禁用，1-启用',
    constraint fk_carousel_product
        foreign key (product_id) references product (id)
            on update cascade
)
    comment '首页轮播图表' row_format = DYNAMIC;

create index idx_product_name
    on product (name)
    comment '商品名称索引';

create table user
(
    id         bigint auto_increment comment '用户ID'
        primary key,
    username   varchar(50)                         not null comment '用户名',
    password   varchar(100)                        not null comment '密码',
    name       varchar(50)                         not null comment '真实姓名',
    role       varchar(30)                         not null comment '用户角色',
    email      varchar(50)                         not null comment '电子邮箱',
    status     tinyint   default 1                 not null comment '账号状态(0禁用,1启用)',
    created_at timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    avatar     varchar(255)                        null comment '用户头像URL',
    constraint username
        unique (username)
)
    comment '用户表';

create table address
(
    id         bigint auto_increment comment '地址ID'
        primary key,
    user_id    bigint                              not null comment '用户ID',
    phone      varchar(20)                         not null comment '联系电话',
    address    varchar(255)                        not null comment '详细地址',
    created_at timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    receiver   varchar(255)                        null comment '收货人姓名',
    constraint address_ibfk_1
        foreign key (user_id) references user (id)
)
    comment '收货地址表' row_format = DYNAMIC;

create index user_id
    on address (user_id);

create table cart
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

create index product_id
    on cart (product_id);

create index user_id
    on cart (user_id);

create table favorite
(
    id         bigint auto_increment comment '收藏ID'
        primary key,
    user_id    bigint                              not null comment '用户ID',
    product_id bigint                              not null comment '商品ID',
    status     tinyint   default 1                 not null comment '收藏状态:0取消,1收藏',
    created_at timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint favorite_ibfk_1
        foreign key (user_id) references user (id),
    constraint favorite_ibfk_2
        foreign key (product_id) references product (id)
)
    comment '商品收藏表' row_format = DYNAMIC;

create index product_id
    on favorite (product_id);

create index user_id
    on favorite (user_id);

create table `order`
(
    id            bigint auto_increment comment '订单ID'
        primary key,
    order_no      varchar(64)                         not null comment '订单号(唯一标识)',
    user_id       bigint                              not null comment '用户ID',
    total_price   decimal(10, 2)                      not null comment '订单总价',
    status        tinyint   default 0                 not null comment '订单状态:0待支付,1已支付,2已发货,3已完成,4已取消,5退款中,6已退款,7退款失败',
    last_status   tinyint   default 0                 not null comment '上一个订单状态',
    remark        varchar(255)                        null comment '订单备注',
    refund_time   timestamp                           null comment '退款时间',
    refund_status tinyint   default 0                 null comment '退款状态:0无退款,1申请退款,2退款中,3已退款,4退款失败',
    refund_reason varchar(255)                        null comment '退款原因',
    product_id    bigint                              not null comment '商品ID',
    quantity      int                                 not null comment '购买数量',
    price         decimal(10, 2)                      not null comment '商品单价',
    created_at    timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at    timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    recv_address  text                                null comment '地址信息',
    recv_phone    varchar(255)                        null comment '联系方式',
    constraint idx_order_no
        unique (order_no) comment '订单号唯一索引',
    constraint order_ibfk_1
        foreign key (user_id) references user (id),
    constraint order_ibfk_2
        foreign key (product_id) references product (id)
)
    comment '订单表' row_format = DYNAMIC;

create index idx_order_user
    on `order` (user_id)
    comment '订单用户索引';

create index product_id
    on `order` (product_id);

create table review
(
    id         bigint auto_increment comment '评价ID'
        primary key,
    user_id    bigint                              not null comment '用户ID',
    product_id bigint                              not null comment '商品ID',
    order_id   bigint                              null comment '订单ID',
    rating     tinyint                             not null comment '评分(1-5星)',
    content    text                                null comment '评价内容',
    status     tinyint   default 0                 not null comment '评价状态:0待审核,1已通过,2已拒绝',
    created_at timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    constraint review_ibfk_1
        foreign key (user_id) references user (id),
    constraint review_ibfk_2
        foreign key (product_id) references product (id),
    constraint review_order_fk
        foreign key (order_id) references `order` (id),
    check (`rating` between 1 and 5)
)
    comment '商品评价表' row_format = DYNAMIC;

create index idx_review_order
    on review (order_id)
    comment '评价订单索引';

create index idx_review_product
    on review (product_id)
    comment '评价商品索引';

create index user_id
    on review (user_id);

create index idx_user_username
    on user (username)
    comment '用户名索引';

