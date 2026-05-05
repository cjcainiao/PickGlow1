-- user
create table user
(
    id            bigint auto_increment primary key comment 'id',
    user_account  varchar(256)                           not null comment '账号',
    user_password varchar(512)                           not null comment '密码',
    user_name     varchar(256)                           null comment '用户昵称',
    user_avatar   varchar(1024)                          null comment '用户头像',
    user_profile  varchar(512)                           null comment '用户简介',
    user_role     varchar(256) default 'user'            not null comment '用户角色: user/admin',
    user_phone    varchar(50)                            null,
    user_email    varchar(128)                           null comment '用户邮箱',
    birthday      date                                   null comment '用户生日',
    edit_time     datetime     default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete     tinyint      default 0                 not null comment '是否删除'
) comment '用户';
create index idx_user_name on user (user_name);
create unique index uk_user_account on user (user_account);

-- picture
create table picture
(
    id             bigint auto_increment primary key comment 'id',
    url            varchar(512)                       not null comment '图片 url',
    name           varchar(128)                       not null comment '图片名称',
    introduction   varchar(512)                       null comment '简介',
    category       varchar(64)                        null comment '分类',
    tags           varchar(512)                       null comment '标签(JSON 数组)',
    pic_size       bigint                             null comment '图片体积',
    pic_width      int                                null comment '图片宽度',
    pic_height     int                                null comment '图片高度',
    pic_scale      double                             null comment '图片宽高比例',
    pic_format     varchar(32)                        null comment '图片格式',
    user_id        bigint                             not null comment '创建图片的用户 id',
    review_status  int      default 0                 not null comment '审核状态: 0-待审核, 1-通过, 2-拒绝',
    review_message varchar(512)                       null comment '审核信息',
    reviewer_id    bigint                             null comment '审核人 id',
    review_time    datetime                           null comment '审核时间',
    thumbnail_url  varchar(512)                       null comment '缩略图Url',
    space_id       bigint                             null comment '所属的空间 id(为空表示公共空间)',
    pic_color      varchar(16)                        null comment '图片主色调(支持颜色搜索)',
    create_time    datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    edit_time      datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    update_time    datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete      tinyint  default 0                 not null comment '是否删除'

) comment '图片';
create index idx_category on picture (category);
create index idx_introduction on picture (introduction);
create index idx_name on picture (name);
create index idx_review_status on picture (review_status);
create index idx_space_id on picture (space_id);
create index idx_tags on picture (tags);
create index idx_user_id on picture (user_id);

-- space
create table if not exists space
(
    id          bigint auto_increment comment 'id' primary key,
    space_name  varchar(128)                       null comment '空间名称',
    space_level int      default 0                 null comment '空间级别: 0-普通版, 1-专业版, 2-旗舰版',
    space_type  int      default 0                 null comment '空间类型: 0-私有, 1-团队',
    max_size    bigint   default 0                 null comment '空间图片的最大总大小',
    max_count   bigint   default 0                 null comment '空间图片的最大数量',
    total_size  bigint   default 0                 null comment '当前空间的图片总大小',
    total_count bigint   default 0                 null comment '当前空间的图片数量',
    user_id     bigint                             not null comment '创建用户 id',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    edit_time   datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete   tinyint  default 0                 not null comment '是否删除'
) comment '空间';
create index idx_user_id on space (user_id);
create index idx_space_name on space (space_name);
create index idx_space_level on space (space_level);
create index idx_space_type on space (space_type);

-- space_user
create table if not exists space_user
(
    id          bigint auto_increment comment 'id' primary key,
    space_id    bigint                                 not null comment '空间 id',
    user_id     bigint                                 not null comment '用户 id',
    space_role  varchar(128) default 'viewer'          null comment '用户在该空间的角色: viewer/editor/admin',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '空间用户关联表' collate = utf8mb4_unicode_ci;
create unique index uk_space_id_user_id on space_user (space_id, user_id);
create index idx_space_id on space_user (space_id);
create index idx_user_id on space_user (user_id);