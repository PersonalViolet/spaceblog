package com.anon.spaceblogserver.modules.search.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "article")
public class ArticleDocument {

    /**
     * 文章 ID（主键）
     */
    @Id
    private Long id;

    /**
     * 标题
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String title;

    /**
     * 概要
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String summary;

    /**
     * 封面url
     */
    @Field(type = FieldType.Keyword)
    private String coverAssetUrl;

    /**
     * 封面图引用 assets.id
     */
    @Field(type = FieldType.Long)
    private Long coverAssetId;

    /**
     * 点赞数
     */
    @Field(type = FieldType.Long)
    private Long likes;

    /**
     * 收藏数
     */
    @Field(type = FieldType.Long)
    private Long stars;

    /**
     * 浏览量
     */
    @Field(type = FieldType.Long)
    private Long views;

    /**
     * 是否显示：0=否，1=是
     */
    @Field(type = FieldType.Integer)
    private Integer isShow;

    /**
     * 状态：0=draft,1=published,2=archived
     */
    @Field(type = FieldType.Integer)
    private Integer status;

    /**
     * 内容格式 blocks / json
     */
    @Field(type = FieldType.Keyword)
    private String contentFormat;

    /**
     * 发表时间
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_fraction)
    private Instant publishedAt;

    /**
     * 创建时间
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_fraction)
    private Instant createTime;

    /**
     * 更新时间
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_fraction)
    private Instant updateTime;

    /**
     * 作者 ID
     */
    @Field(type = FieldType.Long)
    private Long authorId;

    /**
     * 作者名
     */
    @Field(type = FieldType.Keyword)
    private String author;
}
