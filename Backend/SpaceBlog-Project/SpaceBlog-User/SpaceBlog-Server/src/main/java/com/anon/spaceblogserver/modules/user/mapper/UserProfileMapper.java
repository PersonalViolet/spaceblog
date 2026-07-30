package com.anon.spaceblogserver.modules.user.mapper;

import com.anon.spaceblogserver.modules.article.POJO.DTO.UserLikeStarCountDTO;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserProfileMapper {

    /**
     * 根据用户ID查询用户资料
     * @param userId 用户ID
     * @return 用户资料
     */
    UserProfile selectByUserId(@Param("userId") Long userId);

    /**
     * 插入用户资料
     * @param userProfile 用户资料
     * @return 影响行数
     */
    int insertUserProfile(UserProfile userProfile);

    /**
     * 根据用户ID得到用户头像url
     * @param userId 用户ID
     * @return 用户头像url
     */
    @Select("SELECT avatar_url FROM x_user_profiles WHERE user_id = #{userId}")
    String selectAvatarUrlByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID更新用户头像url
     * @return 影响行数
     */
    int updateByUserId(UserProfile userProfile);


    @Select("SELECT username FROM x_user_profiles WHERE user_id = #{userId}")
    String selectUsernameByUserId(@Param("userId") Long userId);

    /**
     * 搜索用户：支持按 ID 精准查询或按用户名模糊查询
     * @param keyword  搜索关键词
     * @param searchType 搜索类型：id | username
     * @param limit    每页条数
     * @param offset   偏移量
     * @return 用户资料列表
     */
    List<UserProfile> searchUsers(@Param("keyword") String keyword,
                                  @Param("searchType") String searchType,
                                  @Param("limit") Integer limit,
                                  @Param("offset") Integer offset);

    /**
     * 统计搜索用户总数
     * @param keyword    搜索关键词
     * @param searchType 搜索类型：id | username
     * @return 匹配总数
     */
    Long countUsers(@Param("keyword") String keyword,
                    @Param("searchType") String searchType);

    /**
     * 按用户名模糊搜索用户，排除指定用户 ID（用于纯数字搜索时先出精准匹配再出模糊匹配）
     * @param keyword      搜索关键词
     * @param excludeUserId 要排除的用户 ID
     * @param limit        每页条数
     * @param offset       偏移量
     * @return 用户资料列表
     */
    List<UserProfile> searchUsersByUsernameExcludeId(@Param("keyword") String keyword,
                                                     @Param("excludeUserId") Long excludeUserId,
                                                     @Param("limit") Integer limit,
                                                     @Param("offset") Integer offset);

    /**
     * 统计按用户名模糊搜索的用户数（排除指定用户 ID）
     * @param keyword      搜索关键词
     * @param excludeUserId 要排除的用户 ID
     * @return 匹配总数
     */
    Long countUsersByUsernameExcludeId(@Param("keyword") String keyword,
                                       @Param("excludeUserId") Long excludeUserId);

    /**
     * 批量更新用户资料的点赞数和收藏数（绝对值覆盖）
     * @param list DTO 列表，包含 userId、likeCount、starCount
     * @return 影响行数
     */
    int batchUpdateLikeAndStarCount(@Param("list") List<UserLikeStarCountDTO> list);

    /**
     * 更新用户资料的文章数
     * @param userId 用户ID
     * @param i      文章数变化量
     * @return 影响行数
     */
    @Update("UPDATE x_user_profiles SET article_count = article_count + #{i} WHERE user_id = #{userId}")
    int updateArticleCount(@Param("userId") Long userId, @Param("i") int i);
}