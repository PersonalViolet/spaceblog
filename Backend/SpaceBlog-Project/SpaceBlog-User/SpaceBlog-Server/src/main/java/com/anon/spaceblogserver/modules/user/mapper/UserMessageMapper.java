package com.anon.spaceblogserver.modules.user.mapper;

import com.anon.spaceblogserver.modules.user.POJO.VO.MessageUnreadCountVO;
import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Mapper
public interface UserMessageMapper extends BaseMapper<Message> {

    /**
     * 按创建时间倒序游标分页查询某用户的消息
     *
     * @param userId         消息归属的用户ID
     * @param messageType    消息类型，传 null 表示不限制类型（查询全部消息类型）
     * @param lastCreateTime 上一页最后一条消息的创建时间，首页传 null
     * @param lastId         上一页最后一条消息的主键，首页传 null
     * @param limit          返回条数
     * @return 消息列表，按 create_time DESC, id DESC 排序
     */
    List<Message> selectCursorPage(@Param("userId") Long userId,
                                   @Param("messageType") String messageType,
                                   @Param("lastCreateTime") Instant lastCreateTime,
                                   @Param("lastId") Long lastId,
                                   @Param("limit") Integer limit);

    /**
     * 按消息类型分组统计某用户的未读消息数量
     * 只返回存在未读记录的消息类型，无未读记录的类型不会出现在结果中
     *
     * @param userId 消息归属的用户ID
     * @return 各消息类型的未读条数
     */
    List<MessageUnreadCountVO> countUnreadGroupByType(@Param("userId") Long userId);

    /**
     * 批量将归属于指定用户的未读消息置为已读
     * user_id 条件保证只能操作自己的消息，且已读的消息不会被重复更新
     *
     * @param userId     消息归属的用户ID
     * @param messageIds 消息ID列表，不能为空
     * @return 实际被置为已读的消息条数
     */
    int markAsRead(@Param("userId") Long userId,
                   @Param("messageIds") Collection<Long> messageIds);

    /**
     * 删除归属于指定用户的消息
     *
     * @param userId    消息归属的用户ID
     * @param messageId 消息ID
     * @return 删除的行数，0 表示消息不存在或不属于该用户
     */
    int deleteByIdAndUserId(@Param("userId") Long userId,
                            @Param("messageId") Long messageId);
}
