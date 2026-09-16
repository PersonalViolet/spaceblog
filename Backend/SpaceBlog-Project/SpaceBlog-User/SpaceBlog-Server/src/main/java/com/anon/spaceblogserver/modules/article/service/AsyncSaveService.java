package com.anon.spaceblogserver.modules.article.service;

import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
import org.springframework.web.multipart.MultipartFile;

public interface AsyncSaveService {

    public void saveMarkdownArticle(ArticleMarkdownDraftDTO dto,
                                    MultipartFile coverImage,
                                    Long userId,
                                    String username);
}
