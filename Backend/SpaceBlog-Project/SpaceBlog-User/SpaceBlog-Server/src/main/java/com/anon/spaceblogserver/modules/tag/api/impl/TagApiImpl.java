package com.anon.spaceblogserver.modules.tag.api.impl;

import com.anon.spaceblogserver.modules.tag.api.TagApi;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TagApiImpl implements TagApi {

    @Autowired
    private TagService tagService;

    @Override
    public Boolean saveTag(String targetType, Long targetId, String inputTagName) {
        return tagService.saveTag(targetType, targetId, inputTagName);
    }
}
