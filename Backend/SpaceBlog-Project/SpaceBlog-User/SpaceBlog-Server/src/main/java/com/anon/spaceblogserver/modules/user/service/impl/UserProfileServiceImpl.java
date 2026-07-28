package com.anon.spaceblogserver.modules.user.service.impl;

import com.anon.spaceblogserver.modules.search.POJO.DTO.UserSearchQueryDTO;
import com.anon.spaceblogserver.modules.search.POJO.VO.UserSearchResultVO;
import com.anon.spaceblogserver.modules.search.POJO.VO.UserSearchVO;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.POJO.VO.UserProfileVO;
import com.anon.spaceblogserver.modules.user.mapper.UserProfileMapper;
import com.anon.spaceblogserver.modules.user.service.UserProfileService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    public UserProfileVO getUserProfileByUserId(Long userId) {
        UserProfile userProfile = userProfileMapper.selectByUserId(userId);
        if (userProfile == null) {
            return null;
        }

        // 将UserProfile转换为UserProfileVO
        UserProfileVO vo = new UserProfileVO();
        BeanUtils.copyProperties(userProfile, vo);
        
        // 设置userId字段（BeanUtils不会自动复制userId，因为UserProfile中是userId，UserProfileVO中也是userId）
        vo.setUserId(userProfile.getUserId());
        
        return vo;
    }

    @Override
    public int updateUserProfile(UserProfile userProfile) {
        return userProfileMapper.updateByUserId(userProfile);
    }


    @Override
    public int createUserProfile(UserProfile userProfile) {
        return userProfileMapper.insertUserProfile(userProfile);
    }

    @Override
    public String getUserAvatarUrlByUserId(Long userId) {
        return userProfileMapper.selectAvatarUrlByUserId(userId);
    }

    @Override
    public String getUsernameByUserId(Long userId) {
        return userProfileMapper.selectUsernameByUserId(userId);
    }

    @Override
    public UserSearchResultVO searchUsers(UserSearchQueryDTO queryDTO) {
        String keyword = queryDTO.getKeyword();
        String searchType = queryDTO.getSearchType();
        Integer limit = queryDTO.getLimit() != null ? queryDTO.getLimit() : 10;
        Integer offset = queryDTO.getOffset() != null ? queryDTO.getOffset() : 0;

        // 关键词为空时返回空结果
        if (keyword == null || keyword.isBlank()) {
            return new UserSearchResultVO(0L, List.of(), 0, false);
        }

        // 纯数字搜索：先按 ID 精准匹配，再按用户名模糊，ID 匹配排第一位
        if ("id".equals(searchType)) {
            Long userId;
            try {
                userId = Long.parseLong(keyword.trim());
            } catch (NumberFormatException e) {
                return new UserSearchResultVO(0L, List.of(), 0, false);
            }
            return searchUsersByIdThenUsername(userId, keyword.trim(), limit, offset);
        }

        // 纯 username 模糊搜索
        Long total = userProfileMapper.countUsers(keyword.trim(), searchType);
        List<UserProfile> profiles = userProfileMapper.searchUsers(keyword.trim(), searchType, limit, offset);

        List<UserSearchVO> records = profiles.stream().map(this::toUserSearchVO).collect(Collectors.toList());

        int nextOffset = offset + records.size();
        boolean hasMore = (long) nextOffset < total && records.size() >= limit;

        return new UserSearchResultVO(total, records, nextOffset, hasMore);
    }

    /**
     * 纯数字搜索：先查 ID 精准匹配 → 再查 username 模糊（排除已命中的 ID）
     */
    private UserSearchResultVO searchUsersByIdThenUsername(Long exactUserId, String keyword, Integer limit, Integer offset) {
        UserProfile exactMatch = userProfileMapper.selectByUserId(exactUserId);
        boolean hasExact = exactMatch != null;
        Long fuzzyTotal = userProfileMapper.countUsersByUsernameExcludeId(keyword, exactUserId);

        long total = (hasExact ? 1L : 0L) + fuzzyTotal;

        List<UserSearchVO> records = new java.util.ArrayList<>();

        if (offset == 0) {
            // 首页：精准 ID 匹配排第一位
            if (hasExact) {
                records.add(toUserSearchVO(exactMatch));
            }
            int fuzzyLimit = hasExact ? Math.max(limit - 1, 0) : limit;
            if (fuzzyLimit > 0) {
                List<UserProfile> fuzzyProfiles = userProfileMapper.searchUsersByUsernameExcludeId(
                        keyword, exactUserId, fuzzyLimit, 0);
                records.addAll(fuzzyProfiles.stream().map(this::toUserSearchVO).toList());
            }
        } else {
            // 翻页：调整 offset
            int fuzzyOffset = hasExact ? Math.max(offset - 1, 0) : offset;
            List<UserProfile> fuzzyProfiles = userProfileMapper.searchUsersByUsernameExcludeId(
                    keyword, exactUserId, limit, fuzzyOffset);
            records.addAll(fuzzyProfiles.stream().map(this::toUserSearchVO).toList());
        }

        int nextOffset = offset + records.size();
        boolean hasMore = (long) nextOffset < total && records.size() >= limit;

        return new UserSearchResultVO(total, records, nextOffset, hasMore);
    }

    private UserSearchVO toUserSearchVO(UserProfile p) {
        UserSearchVO vo = new UserSearchVO();
        vo.setUserId(p.getUserId());
        vo.setUsername(p.getUsername());
        vo.setAvatarUrl(p.getAvatarUrl());
        return vo;
    }
}