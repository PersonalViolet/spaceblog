package com.anon.spaceblogserver.modules.user.mapper;

import com.anon.spaceblogserver.modules.user.POJO.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMessageMapper extends BaseMapper<Message> {

}
