package com.anon.spaceblogserver.modules.article.service.impl;

import com.anon.common.POJO.DTO.ArticleDraftDTO;
import com.anon.common.POJO.DTO.ArticleMarkdownDraftDTO;
// RabbitMQ 临时禁用（保留代码，以后可能启用）
// import com.anon.common.event.BaseEvent;
import com.anon.spaceblogserver.modules.article.POJO.Entity.Article;
import com.anon.spaceblogserver.modules.article.cache.ArticleBloomFilterService;
import com.anon.spaceblogserver.modules.article.cache.ArticleCacheService;
import com.anon.spaceblogserver.modules.article.cache.ArticleHotCacheData;
import com.anon.common.POJO.Entity.ArticleAsset;
import com.anon.common.POJO.Entity.ArticleBlock;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleContent;
import com.anon.common.POJO.Entity.User;
import com.anon.common.constant.FilePathConstants;
import com.anon.common.constant.HttpStatus;
import com.anon.common.constant.MySQLBatchSizeConstants;
import com.anon.common.constant.RedisLuaConstants;
import com.anon.common.core.domain.PageResult;
import com.anon.common.exception.ClientException;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.spaceblogserver.modules.article.POJO.DTO.*;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleComment;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleCommentVote;
import com.anon.spaceblogserver.modules.article.POJO.Entity.ArticleView;
import com.anon.spaceblogserver.modules.article.POJO.VO.*;
import com.anon.spaceblogserver.modules.article.constants.*;
import com.anon.spaceblogserver.modules.article.mapper.ArticleCommentMapper;
import com.anon.spaceblogserver.modules.article.mapper.ArticleCommentVoteMapper;
import com.anon.spaceblogserver.modules.article.mapper.ArticleMapper;
import com.anon.spaceblogserver.modules.article.mapper.ArticleLikesMapper;
import com.anon.spaceblogserver.modules.article.mapper.ArticleStarsMapper;
import com.anon.spaceblogserver.modules.article.mapper.ArticleViewsMapper;
import com.anon.common.POJO.Entity.ArticleLikes;
import com.anon.common.POJO.Entity.ArticleStars;
// RabbitMQ 临时禁用（保留代码，以后可能启用）
// import com.anon.spaceblogserver.modules.article.mq.message.ArticleCreateData;
import com.anon.spaceblogserver.modules.article.service.ArticleService;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.tag.POJO.VO.TagVO;
import com.anon.spaceblogserver.modules.tag.constants.TagTargetTypeConstant;
import com.anon.spaceblogserver.modules.tag.mapper.ArticleTagMapper;
import com.anon.spaceblogserver.modules.tag.service.TagService;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import com.anon.spaceblogserver.modules.user.mapper.UserProfileMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
// RabbitMQ 临时禁用（保留代码，以后可能启用）
// import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import org.springframework.beans.BeanUtils;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService {

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private final ArticleMapper articleMapper;
    private final ArticleCommentMapper articleCommentMapper;
    private final ArticleViewsMapper articleViewsMapper;
    private final ArticleCommentVoteMapper articleCommentVoteMapper;
    private final ArticleLikesMapper articleLikesMapper;
    private final ArticleStarsMapper articleStarsMapper;
    private final FileWriteApi fileWriteApi;
    private final UserReadApi userReadApi;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redisson;
    private final TransactionTemplate transactionTemplate;
    // RabbitMQ 临时禁用（保留代码，以后可能启用）
    // private final RabbitTemplate rabbitTemplate;
    private final TagService tagService;
    private final ArticleTagMapper articleTagMapper;
    private final UserProfileMapper userProfileMapper;
    private final ArticleCacheService articleCacheService;
    private final ArticleBloomFilterService articleBloomFilterService;

    public ArticleServiceImpl(ArticleMapper articleMapper,
                              ArticleCommentMapper articleCommentMapper,
                              ArticleViewsMapper articleViewsMapper,
                              ArticleCommentVoteMapper articleCommentVoteMapper,
                              ArticleLikesMapper articleLikesMapper,
                              ArticleStarsMapper articleStarsMapper,
                              FileWriteApi fileWriteApi,
                              UserReadApi userReadApi,
                              StringRedisTemplate stringRedisTemplate,
                              RedissonClient redisson,
                              PlatformTransactionManager transactionManager,
                              // RabbitMQ 临时禁用（保留代码，以后可能启用）
                              // RabbitTemplate rabbitTemplate,
                              TagService tagService,
                              ArticleTagMapper articleTagMapper,
                              UserProfileMapper userProfileMapper,
                              ArticleCacheService articleCacheService,
                              ArticleBloomFilterService articleBloomFilterService) {
        this.articleMapper = articleMapper;
        this.articleCommentMapper = articleCommentMapper;
        this.articleViewsMapper = articleViewsMapper;
        this.articleCommentVoteMapper = articleCommentVoteMapper;
        this.articleLikesMapper = articleLikesMapper;
        this.articleStarsMapper = articleStarsMapper;
        this.fileWriteApi = fileWriteApi;
        this.userReadApi = userReadApi;
        this.stringRedisTemplate = stringRedisTemplate;
        this.redisson = redisson;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        // RabbitMQ 临时禁用（保留代码，以后可能启用）
        // this.rabbitTemplate = rabbitTemplate;
        this.tagService = tagService;
        this.articleTagMapper = articleTagMapper;
        this.userProfileMapper = userProfileMapper;
        this.articleCacheService = articleCacheService;
        this.articleBloomFilterService = articleBloomFilterService;

    }


    private static final long EXPIRED_SECONDS = 7 * 60L; // 7分钟延迟
    private static final long DELAY_SECONDS = 5 * 60L; // 5分钟后执行

    private static final int MAX_TAG_COUNT = 10;
    private static final int MAX_TAG_NAME_LENGTH = 64;


    /**
     * 校验参数,验证是否合法
     * 还有一个重要的作用，返回的数据是将ClientId与真实传到后端的文件一一绑定的数据结构
     * @param dto
     * @param request
     * @return 返回绑定了ClientId的文件集合
     */
    public Map<String, MultipartFile> checkDraft(ArticleDraftDTO dto, MultipartHttpServletRequest request){
        // 基础校验：title、content_format、blocks
        if (dto == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求体不能为空");
        }
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "标题不能为空");
        }
        if (dto.getContentFormat() == null || dto.getContentFormat().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "内容格式不能为空");
        }
//        if (!ArticleContentFormatConstant.BLOCKS.equalsIgnoreCase(dto.getContentFormat())) {
//            //TODO 目前只支持 blocks，json 留待以后实现
//            throw new ClientException(HttpStatus.BAD_REQUEST, "当前仅支持 blocks 内容格式");
//        }
        List<ArticleDraftDTO.ArticleBlockDTO> blocks = dto.getArticleBlocks();
        if (blocks == null || blocks.isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容不能为空");
        }

        List<ArticleDraftDTO.ArticleBlockDTO> articleBlocks = dto.getArticleBlocks();
        Map<String, MultipartFile> multipartFileMap = new HashMap<>();
        //检查articleBlock中的文件ClientId，确保ClientId与真实传到后端的文件一一对应
        int totalClientIdCount = 0;
        int effectiveClientIdCount = 0;
        for (ArticleDraftDTO.ArticleBlockDTO articleBlock : articleBlocks) {
            String clientId = articleBlock.getClientId();
            if (clientId != null && !clientId.isEmpty() && clientId != ""){
                totalClientIdCount++;
                MultipartFile file = request.getFile(clientId);
                if (file != null && !file.isEmpty()){
                    multipartFileMap.put(clientId,file);
                    effectiveClientIdCount++;
                }
            }
        }
        if (totalClientIdCount != effectiveClientIdCount){
            throw new ClientException(HttpStatus.BAD_REQUEST,"ClientId未能百分百命中,中断");
        }
        return multipartFileMap;
    }

    @Override
    @Transactional
    public void saveArticle(ArticleDraftDTO dto, MultipartHttpServletRequest request) {
        // 校验合法性,返回绑定了ClientId的文件集合
        Map<String, MultipartFile> multipartFileMap = checkDraft(dto, request);
        // 从 SpringSecurity 中获取当前用户信息
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null){
            throw new ClientException(HttpStatus.UNAUTHORIZED, "用户未登录或登录信息异常");
        }
        String username = userReadApi.getUsernameByUserId(userId);

        // 处理article表，构建 Article 实体
        Article article = new Article();
        Boolean isPublished = dto.getIsPublished();
        if (isPublished == null || !dto.getIsPublished()){
            article.setStatus(ArticleStatusConstant.STATUS_DRAFT);
            article.setPublishedAt(null);
        }else {
            article.setStatus(ArticleStatusConstant.STATUS_PUBLISHED);
            article.setPublishedAt(Instant.now());
        }
        article.setTitle(dto.getTitle().trim());
        article.setSummary(dto.getSummary());
        article.setContentFormat(ArticleContentFormatConstant.BLOCKS);
        article.setVersion(1);
        article.setContentJson(null);
        article.setRemark(dto.getRemark());
        //TODO 默认封面逻辑未完成
        article.setCoverAssetId(null);

        // 基础字段：创建/更新人（用户端）
        article.setUserCreateBy(userId != null ? userId.toString() : null);
        article.setUserUpdateBy(userId != null ? userId.toString() : null);
        article.setCreateTime(Instant.now());
        article.setUpdateTime(Instant.now());

        int inserted = articleMapper.insertArticle(article);
        if (inserted <= 0 || article.getId() == null) {
            throw new ClientException(HttpStatus.ERROR, "保存文章失败");
        }
        //处理article_assets表，上传文件
        //拼接上传的相对路径
        Long articleId = article.getId();
        // 将新文章 ID 写入布隆过滤器，保证后续查询能命中（缓存穿透防护）
        articleBloomFilterService.add(articleId);
        String relativePath = FilePathConstants.USER + userId + ArticleUploadPathConstant.ARTICLE_UPLOAD_PATH + "/" + articleId;
        log.info("拼接的路径 -> {}",relativePath);
        //批量上传文件
        //key -> clientId , value -> assetId, 该Map存储了上传文件的clientId和assetId，使得在处理含有clientId属性的articleBlocks时，能找到对应的assetId
        Map<String, Long> clientIdToAssetIdMap = new HashMap<>();
        for (Map.Entry<String, MultipartFile> entry : multipartFileMap.entrySet()) {
            //上传单个文件
            log.info("上传文件 -> {}",entry.getKey());
            String clientId = entry.getKey();
            MultipartFile file = entry.getValue();
            String url = fileWriteApi.uploadImage(file, relativePath);

            //构建 ArticleAsset，插入到 article_asset 表中
            ArticleAsset articleAsset = new ArticleAsset();
            articleAsset.setUrl(url);
            articleAsset.setUserId(userId);
            articleAsset.setOwnerUser(username);
            articleAsset.setCreateTime(Instant.now());
            articleAsset.setUpdateTime(Instant.now());
            int r = articleMapper.insertArticleAsset(articleAsset);
            if (r <= 0 || articleAsset.getId() == null) {
                throw new ClientException(HttpStatus.ERROR, "保存文章失败");
            }
            //
            Long articleAssetId = articleAsset.getId();
            clientIdToAssetIdMap.put(clientId, articleAssetId);
        }

        // 处理article_blocks表，保存 blocks - 批量构建列表，减少数据库往返
        List<ArticleBlock> articleBlocks = new ArrayList<>();
        Integer preBlockSeq = 0;
        for (ArticleDraftDTO.ArticleBlockDTO blockDto : dto.getArticleBlocks()) {
            Integer seq = blockDto.getSeq();
            if (seq >= ArticleBlockConstant.BLOCK_SEQ_MAX){
                throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容块的序号不能大于指定值");
            }
            if (seq <= 0){
                throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容块的序号不能小于0");
            }
            if (seq - preBlockSeq < ArticleBlockConstant.BLOCK_SEQ_GAP){
                throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容块的序号不合法");
            }
            preBlockSeq = seq;
            ArticleBlock block = new ArticleBlock();
            block.setArticleId(articleId);
            block.setSeq(blockDto.getSeq());

            // 处理含有clientId属性的articleBlocks
            String clientId = blockDto.getClientId();
            if (clientId != null && !clientId.isEmpty() && clientId != ""){
                block.setArticleAssetId(clientIdToAssetIdMap.get(clientId));
            }

            //常规处理articleBlocks
            block.setBlockType(blockDto.getBlockType());
            block.setText(blockDto.getText());

            block.setCreateTime(Instant.now());
            block.setUpdateTime(Instant.now());

            articleBlocks.add(block);
        }

        if (!articleBlocks.isEmpty()) {
            int r = articleMapper.insertArticleBlocks(articleBlocks);
            if (r <= 0) {
                throw new ClientException(HttpStatus.ERROR, "保存文章内容块失败");
            } else {
                log.info("保存文章内容块成功");
                // 给文章添加标签
                Boolean isSaveTag = tagService.batchSaveTag(TagTargetTypeConstant.ARTICLE.getCode(), articleId, dto.getTags());
                if (!isSaveTag) {
                    throw new ClientException(HttpStatus.ERROR, "保存文章标签失败");
                }
                // 发送文章创建事件
                // publishArticleCreateEvent(articleId);
            }
        }
    }

    @Override
    public PageResult<ArticleWithUsernameVO> getArticlesByUserId(Long userId, Integer page, Integer pageSize, String orderBy) {
        // 验证参数
        if (userId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "用户ID不能为空");
        }
        // 从 SpringSecurity 中获取当前用户信息
        Long currentUserId = userReadApi.getCurrentUserId();

        // 设置默认值
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 5;
        }

        // 构建排序条件
        String orderClause = validateAndBuildOrderBy(orderBy);

        // 使用PageHelper进行分页查询
        PageHelper.startPage(page, pageSize, orderClause);
        List<Article> articles = new ArrayList<>();
        if (userId.equals(currentUserId)){
            articles = articleMapper.selectAllArticlesByUserId(userId);
        }else {
            articles = articleMapper.selectPublicArticlesByUserId(userId);
        }

        // 获取用户名
        String username = userReadApi.getUsernameByUserId(userId);

        // 转换为 ArticleWithUsernameVO 列表，封装 username
        List<ArticleWithUsernameVO> voList = articles.stream().map(article -> {
            ArticleWithUsernameVO vo = new ArticleWithUsernameVO();
            BeanUtils.copyProperties(article, vo);
            vo.setUsername(username);
            return vo;
        }).collect(Collectors.toList());

        // 获取分页结果
        PageInfo<Article> pageInfo = new PageInfo<Article>(articles);

        return new PageResult<ArticleWithUsernameVO>(pageInfo.getTotal(), voList);
    }

    @Override
    @Deprecated
    public ArticleDetailVO getArticleByArticleId(Long userId, Long articleId) {
        // 0. 优先读取热点缓存（缓存频繁被访问的文章，减轻数据库压力）
        ArticleHotCacheData cacheData = articleCacheService.get(articleId);
        if (cacheData != null) {
            // 缓存中不含 isOwner，按当前请求用户动态计算；同时基于缓存数据再次校验权限
            Article cachedArticle = cacheData.getArticle();
            Long cachedCurrentUserId = userReadApi.getCurrentUserId();
            checkArticleViewPermission(cachedArticle, cachedCurrentUserId);
            Boolean cachedIsOwner = cachedCurrentUserId != null && cachedCurrentUserId.equals(userId);
            ArticleDetailVO cachedVO = new ArticleDetailVO();
            cachedVO.setIsOwner(cachedIsOwner);
            cachedVO.setArticle(cachedArticle);
            cachedVO.setArticleBlockVO(cacheData.getArticleBlockVO());
            cachedVO.setTagVOs(cacheData.getTagVOs());
            log.info("文章 {} 命中热点缓存，直接返回", articleId);
            return cachedVO;
        }

        // 布隆过滤器预判：ID 一定不存在时直接拦截，避免缓存未命中后穿透到 MySQL（缓存穿透防护）
        if (!articleBloomFilterService.maybeContains(articleId)) {
            log.info("文章 {} 未通过布隆过滤器预判，直接返回不存在（拦截缓存穿透）", articleId);
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 1. 获取文章
        Article article = articleMapper.selectArticleById(articleId);
        log.info("获取文章 -> {}",article);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 2. 获取当前登录用户ID
        Long currentUserId = null;
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails) {
                MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
                currentUserId = userDetails.getUser().getId();
            }
        } catch (Exception e) {
            // 忽略异常，currentUserId 保持 null
        }

        // 3. 权限校验
        // 校验status字段值，若不为1，则只有发表文章的用户能看
        // 注意：article.getUserCreateBy() 返回的是String类型
        checkArticleViewPermission(article, currentUserId);

        // 4. 判断是否为Owner
        // 利用SpringSecurity校验当前请求的用户ID是否和userId一致，若一致，isOwner则设为True
        Boolean isOwner = false;
        if (currentUserId != null && currentUserId.equals(userId)) {
            isOwner = true;
        }

        // 5. 获取文章内容块（已包含图片URL处理）
        List<ArticleBlockVO> blocks = articleMapper.selectArticleBlocksWithUrlByArticleId(articleId);
        log.info("获取文章内容块 -> {}",blocks);
        // 6. 获取标签列表
        List<TagVO> tagsVO = tagService.getTagVOsByTargetId(TagTargetTypeConstant.ARTICLE.getCode(), articleId);
        log.info("获取标签列表 -> {}",tagsVO);
        // 7. 封装返回结果
        ArticleDetailVO articleDetailVO = new ArticleDetailVO();
        articleDetailVO.setIsOwner(isOwner);
        articleDetailVO.setArticle(article);
        articleDetailVO.setArticleBlockVO(blocks);
        articleDetailVO.setTagVOs(tagsVO);

        // 8. 记录访问次数，达到阈值后加入热点缓存
        articleCacheService.recordRead(articleId, new ArticleHotCacheData(article, tagsVO, blocks, null));

        return articleDetailVO;
    }

    @Override
    @Transactional
    public void updateArticleStatus(Long userId, Long articleId, Integer status) {
        // 1. 校验参数
        if (userId == null || articleId == null || status == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "参数不完整");
        }
        if (status != 0 && status != 1) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "状态值非法");
        }

        // 2. 获取当前登录用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new ClientException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof MyUserDetails)) {
            throw new ClientException(HttpStatus.UNAUTHORIZED, "用户认证信息异常");
        }
        MyUserDetails userDetails = (MyUserDetails) principal;
        Long currentUserId = userDetails.getUser().getId();

        // 3. 校验操作者是否为作者本人
        // 3.1 检查 articleId 对应的文章是否存在
        Article article = articleMapper.selectArticleById(articleId);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        // 3.2 检查文章作者是否为当前登录用户
        String articleOwnerIdStr = article.getUserCreateBy();
        Long articleOwnerId = articleOwnerIdStr != null ? Long.valueOf(articleOwnerIdStr) : null;
        if (!currentUserId.equals(articleOwnerId)) {
            throw new ClientException(HttpStatus.FORBIDDEN, "无权修改该文章状态");
        }
        // 3.3 也可以校验传入的userId是否与当前用户一致（可选，严格模式下可以校验）
        if (!currentUserId.equals(userId)) {
             // 这里的 userId 是路径参数，如果路径参数和当前登录用户不一致，虽然权限上没问题（因为我们是校验了文章所有权），
             // 但逻辑上有点奇怪。为了严谨，可以拒绝。
            throw new ClientException(HttpStatus.FORBIDDEN, "非法操作");
        }

        // 4. 更新状态
        int updated = articleMapper.updateArticleStatus(articleId, status);
        if (updated <= 0) {
            throw new ClientException(HttpStatus.ERROR, "更新状态失败");
        }

        // 5. 状态变更可能影响文章可见性，失效热点缓存
        articleCacheService.remove(articleId);
    }

    @Override
    @Transactional
    public ArticleComment postComment(Long userId, Long articleId, CommentPostDTO dto) {
        // 1. 参数校验
        if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "评论内容不能为空");
        }
        
        // 2. 校验文章是否存在
        Article article = articleMapper.selectArticleById(articleId);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 3. 处理 rootId
        Long rootId = null;
        if (dto.getParentId() != null) {
            // 是回复
            ArticleComment parent = articleCommentMapper.selectArticleCommentById(dto.getParentId());
            if (parent == null) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "父评论不存在");
            }
            // 校验父评论是否属于同一文章
            if (!parent.getArticleId().equals(articleId)) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "父评论不属于当前文章");
            }
            int i = articleCommentMapper.updateCommentReplyCountById(parent.getId(), 1);
            if (i <= 0) {
                throw new ClientException(HttpStatus.ERROR, "更新父评论回复数量失败");
            }

            if (parent.getRootId() == null) {
                // 父评论是顶级评论
                rootId = parent.getId();
            } else {
                // 父评论是回复，继承其 rootId
                rootId = parent.getRootId();
            }
        }

        // 4. 构建实体
        ArticleComment comment = new ArticleComment();
        comment.setArticleId(articleId);
        comment.setParentId(dto.getParentId());
        comment.setRootId(rootId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setStatus(1); // 默认显示
        comment.setLikeCount(0);
        comment.setDislikeCount(0);
        comment.setReplyCount(0);
        comment.setVersion(0);
        comment.setCreateTime(Instant.now());
        comment.setUpdateTime(Instant.now());

        // 5. 插入
        int rows = articleCommentMapper.insertArticleComment(comment);
        if (rows <= 0) {
            throw new ClientException(HttpStatus.ERROR, "发表评论失败");
        }
        return comment;
    }

    @Override
    public CommentListVO getRootComments(Long articleId, Integer likeCount, Long createTime, Long id, Integer limit) {
        // 1. 参数校验
        if (limit == null || limit <= 0) {
            limit = 5; // 默认值
        }
        
        // 校验 cursor 参数：要么全有，要么全无
        boolean hasCursor = (likeCount != null && createTime != null && id != null);
        boolean noCursor = (likeCount == null && createTime == null && id == null);
        
        if (!hasCursor && !noCursor) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "分页参数不完整");
        }
        
        // 2. 转换时间戳
        Instant lastCreateTime = null;
        if (createTime != null) {
            lastCreateTime = Instant.ofEpochMilli(createTime);
        }

        // 3. 查询
        List<ArticleCommentVO> comments = articleCommentMapper.selectRootComments(articleId, likeCount, lastCreateTime, id, limit);
        Long currentUserId = userReadApi.getCurrentUserId();
        if (currentUserId != null) {
            for (ArticleCommentVO comment : comments) {
                // 查询用户对评论的点赞状态
                Integer vote = getUserCommentVoteStatus(currentUserId, comment.getId());
                comment.setCurrentUserVote(vote);
            }
        }
        // 4. 构建返回结果
        CommentListVO vo = new CommentListVO();
        vo.setComments(comments);
        
        if (comments != null && !comments.isEmpty()) {
            // 获取最后一条数据作为新的 cursor
            ArticleCommentVO last = comments.get(comments.size() - 1);
            vo.setLikeCount(last.getLikeCount());
            vo.setCreateTime(last.getCreateTime());
            vo.setId(last.getId());
        }
        
        return vo;
    }

    @Override
    public CommentListVO getRootCommentsByTime(Long articleId, Long createTime, Long id, Integer limit) {
        // 1. 参数校验
        if (limit == null || limit <= 0) {
            limit = 5; // 默认值
        }

        // 校验 cursor 参数：要么全有，要么全无
        boolean hasCursor = (createTime != null && id != null);
        boolean noCursor = (createTime == null && id == null);

        if (!hasCursor && !noCursor) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "分页参数不完整");
        }

        // 2. 转换时间戳
        Instant lastCreateTime = null;
        if (createTime != null) {
            lastCreateTime = Instant.ofEpochMilli(createTime);
        }

        // 3. 查询
        List<ArticleCommentVO> comments = articleCommentMapper.selectRootCommentsByTime(articleId, lastCreateTime, id, limit);
        Long currentUserId = userReadApi.getCurrentUserId();
        if (currentUserId != null) {
            for (ArticleCommentVO comment : comments) {
                // 查询用户对评论的点赞状态
                Integer vote = getUserCommentVoteStatus(currentUserId, comment.getId());
                comment.setCurrentUserVote(vote);
            }
        }

        // 4. 构建返回结果
        CommentListVO vo = new CommentListVO();
        vo.setComments(comments);

        if (comments != null && !comments.isEmpty()) {
            // 获取最后一条数据作为新的 cursor
            ArticleCommentVO last = comments.get(comments.size() - 1);
            vo.setCreateTime(last.getCreateTime());
            vo.setId(last.getId());
        }

        return vo;
    }

    @Override
    public CommentListVO getRepliesByHot(Long articleId, CommentReplyQueryDTO queryDTO) {
        // 1. 参数校验
        if (queryDTO.getLimit() == null || queryDTO.getLimit() <= 0) {
            queryDTO.setLimit(5); // 默认值
        }
        if (queryDTO.getId() == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "参数不完整：id不能为空");
        }

        // 校验 cursor 参数：要么全有，要么全无
        boolean hasCursor = (queryDTO.getLastLikeCount() != null && queryDTO.getLastCreateTime() != null && queryDTO.getLastId() != null);
        boolean noCursor = (queryDTO.getLastLikeCount() == null && queryDTO.getLastCreateTime() == null && queryDTO.getLastId() == null);

        if (!hasCursor && !noCursor) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "分页参数不完整");
        }

        // 2. 转换时间戳
        Instant lastCreateTime = null;
        if (queryDTO.getLastCreateTime() != null) {
            lastCreateTime = Instant.ofEpochMilli(queryDTO.getLastCreateTime());
        }
        
        // 3. 确定查询逻辑 (Level 1 vs Level 2+)
        // 我们需要查询的是 queryDTO.getId() 的 子评论
        // 首先查询 queryDTO.getId() 对应的评论信息，确定其 Level
        ArticleComment targetComment = articleCommentMapper.selectArticleCommentById(queryDTO.getId());
        if (targetComment == null) {
             throw new ClientException(HttpStatus.NOT_FOUND, "评论不存在");
        }
        
        Long queryParentId = null;
        Long queryRootId = null;
        
        if (targetComment.getParentId() == null && targetComment.getRootId() == null) {
            //确认为查看一级评论的回复的逻辑
            queryParentId = targetComment.getId();
            queryRootId = null;
            
        } else if (targetComment.getRootId() != null && targetComment.getParentId() != null && targetComment.getParentId().equals(targetComment.getRootId())) {
            //确认为查看二级评论的回复的逻辑
             queryParentId = null; // Set to null to trigger Case 2
             queryRootId = targetComment.getRootId();
        } else {
            // 确认为查看三级及以上评论的回复的逻辑，只返回该评论的直接子评论
             queryParentId = targetComment.getId();
             queryRootId = null;
        }

        // 4. 查询（多取一条用于判断是否还有更多回复）
        Integer originalLimit = queryDTO.getLimit();
        List<ArticleCommentVO> comments = articleCommentMapper.selectRepliesByHot(
                articleId,
                queryRootId,
                queryParentId,
                queryDTO.getLastLikeCount(),
                lastCreateTime,
                queryDTO.getLastId(),
                originalLimit + 1
        );

        // 5. 判断是否还有更多回复
        boolean hasMore = false;
        if (comments != null && comments.size() > originalLimit) {
            hasMore = true;
            // 移除多余的一条数据（它只用于判断 hasMore）
            comments = comments.subList(0, originalLimit);
        }

        Long currentUserId = userReadApi.getCurrentUserId();
        if (currentUserId != null) {
            for (ArticleCommentVO comment : comments) {
                // 查询用户对评论的点赞状态
                Integer vote = getUserCommentVoteStatus(currentUserId, comment.getId());
                comment.setCurrentUserVote(vote);
            }
        }
        // 6. 构建返回结果
        CommentListVO vo = new CommentListVO();
        vo.setComments(comments);
        vo.setHasMore(hasMore);

        if (comments != null && !comments.isEmpty()) {
            // 获取最后一条数据作为新的 cursor
            ArticleCommentVO last = comments.get(comments.size() - 1);
            vo.setLikeCount(last.getLikeCount());
            vo.setCreateTime(last.getCreateTime());
            vo.setId(last.getId());
        }

        return vo;
    }

    @Override
    public int batchCreateArticleViews(List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIds) {
        log.info("批量创建文章浏览记录 -> {}",articleIdsWithUserIds);
        return articleViewsMapper.batchInsertArticleView(articleIdsWithUserIds);
    }

    @Override
    public List<ArticleView> getArticleViewsByListofArticleIdsWithUserIds(List<ArticleIdsWithUserIdsDTO> articleIdsWithUserIds) {
        return articleViewsMapper.selectArticleViewsByListOfArticleIdsWithUserIds(articleIdsWithUserIds);
    }

    @Override
    public int batchUpdateArticleViews(Map<Long, Long> articleViewsMap) {
        return articleMapper.batchUpdateArticleViews(articleViewsMap);
    }

    @Override
    public void incrementArticleViews(Long articleId) {
        // 1. 获取当前登录用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            log.info("用户未登录，无法记录文章浏览记录");
            return;
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof MyUserDetails)) {
            log.info("用户认证信息异常，无法记录文章浏览记录");
            return;
        }
        MyUserDetails userDetails = (MyUserDetails) principal;
        Long currentUserId = userDetails.getUser().getId();

        //2. 从redis中查询，判断该用户是否已经浏览过该文章
        SetOperations<String, String> setOperations = stringRedisTemplate.opsForSet();
        String key = RedisKeyConstants.ARTICLES_VIEWS_USERS_KEY + currentUserId;
        Boolean isExist = setOperations.isMember(key, articleId.toString());
        if (isExist != null && isExist){
            log.info("用户 {} 已经浏览过文章 {}，不重复记录",currentUserId,articleId);
            return;
        }
        //3. 若未游览，写入redis的文章游览用户缓存，自增文章游览变化量数据，触发定时任务
        //3.1 写入redis文章游览用户缓存
        setOperations.add(key, articleId.toString());
        //3.2 自增文章游览变化量数据
        String deltaKey = RedisKeyConstants.ARTICLES_VIEWS_DELTA_KEY;
        stringRedisTemplate.opsForHash().increment(deltaKey, articleId.toString(), 1L);
        //3.3 触发定时任务
        log.info("触发延迟任务，处理文章浏览量");
        delayHandleArticleViews();
    }

    @Override
    public void voteComment(Long userId, Long commentId, Integer type) {
        // 1. 参数校验
        if (commentId == null || type == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "参数不完整");
        }
        if (type != ArticleCommentVoteConstants.LIKE && type != ArticleCommentVoteConstants.DISLIKE && type != ArticleCommentVoteConstants.STATELESS) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "投票类型非法");
        }

        // 2. 校验评论是否存在
        ArticleComment comment = articleCommentMapper.selectArticleCommentById(commentId);
        if (comment == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "评论不存在");
        }

        // 3. 构建 Redis 键
        String likeKey = RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY + userId;
        String dislikeKey = RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY + userId;
        String statelessKey = RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY + userId;
        // 4. 根据投票类型处理逻辑
        DefaultRedisScript<Long> deleteScript = new DefaultRedisScript<>();
        deleteScript.setScriptSource(new ResourceScriptSource(new ClassPathResource(RedisLuaConstants.ARTICLE_COMMENTS_VOTE_LUA_SCRIPT_PATH)));
        deleteScript.setResultType(Long.class);
        Long execute = null;
        // 5. 尝试获取分布式锁
        RLock lock = redisson.getLock(RedisKeyConstants.ARTICLES_COMMENTS_VOTES_LOCK_KEY + userId);
        boolean isLocked = false;
        try {
            isLocked = lock.tryLock(0, RedisKeyConstants.ARTICLES_COMMENTS_VOTES_LOCK_KEY_EXPIRE_TIME, TimeUnit.SECONDS);
            if (!isLocked) {
                throw new ClientException(HttpStatus.SERVICE_UNAVAILABLE, "系统繁忙，请稍后再试");
            } else {
                // 获取到锁，执行投票逻辑
                switch (type) {
                    case ArticleCommentVoteConstants.LIKE:
                        // 4. 处理点赞逻辑
                        execute = stringRedisTemplate.execute(deleteScript, Arrays.asList(likeKey, dislikeKey, statelessKey), commentId.toString());
                        if (execute == null) {
                            throw new ClientException(HttpStatus.SERVICE_UNAVAILABLE, "处理点踩逻辑失败");
                        }
                        break;
                    case ArticleCommentVoteConstants.DISLIKE:
                        // 5. 处理点踩逻辑
                        execute = stringRedisTemplate.execute(deleteScript, Arrays.asList(dislikeKey, likeKey, statelessKey), commentId.toString());
                        if (execute == null) {
                            throw new ClientException(HttpStatus.SERVICE_UNAVAILABLE, "处理点踩逻辑失败");
                        }
                        break;
                    case ArticleCommentVoteConstants.STATELESS:
                        execute = stringRedisTemplate.execute(deleteScript, Arrays.asList(statelessKey, dislikeKey, likeKey), commentId.toString());
                        if (execute == null) {
                            throw new ClientException(HttpStatus.ERROR, "处理无状态逻辑失败");
                        }
                        break;
                    default:
                        throw new ClientException(HttpStatus.BAD_REQUEST, "未知的投票类型");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ClientException(HttpStatus.ERROR, "系统繁忙，请稍后再试");
        } finally {
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("用户 {} 的锁已释放", userId);
            }
        }
    }

    /**
     * 获取用户对单个评论的投票状态
     * @param userId       用户id
     * @param commentId     评论id
     * @return      该评论的投票状态
     */
    public Integer getUserCommentVoteStatus(Long userId, Long commentId) {
        String likeKey = RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY + userId;
        String dislikeKey = RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY + userId;
        String statelessKey = RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY + userId;

        SetOperations<String, String> setOperations = stringRedisTemplate.opsForSet();
        if (setOperations.isMember(likeKey, commentId.toString())) {
            return ArticleCommentVoteConstants.LIKE;
        } else if (setOperations.isMember(dislikeKey, commentId.toString())) {
            return ArticleCommentVoteConstants.DISLIKE;
        } else if (setOperations.isMember(statelessKey, commentId.toString())) {
            return ArticleCommentVoteConstants.STATELESS;
        } else {
//            Object vote = stringRedisTemplate.opsForHash().get(RedisKeyConstants.ARTICLES_COMMENTS_SHOWSTATUS_USERS_DATA_KEY + userId.toString(), commentId.toString());
//            if (vote != null){
//                return (Integer) vote;
//            }
            log.info("用户 {} 的评论 {} 的投票状态未缓存，正在查询数据库", userId, commentId);
            return articleCommentVoteMapper.selectCommentVoteStatusByUserIdAndCommentId(userId, commentId);
        }
    }

    /**
     * 批量获取用户对多个评论的投票状态
     *
     * @param userId      用户ID
     * @param commentIds  评论ID列表
     * @return 评论ID与投票状态的映射
     */
    public Map<Long, Integer> getUserCommentsVoteStatusList(Long userId, List<Long> commentIds) {
        // 构建 Redis 键
        String likeKey = RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY + userId;
        String dislikeKey = RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY + userId;
        String statelessKey = RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY + userId;

        // 获取 Redis 操作对象
        SetOperations<String, String> setOperations = stringRedisTemplate.opsForSet();

        // 查询 Redis 中的 Set 数据
        Set<String> likeSet = setOperations.members(likeKey);
        Set<String> dislikeSet = setOperations.members(dislikeKey);
        Set<String> statelessSet = setOperations.members(statelessKey);

        // 初始化结果映射
        Map<Long, Integer> result = new HashMap<>();

        // 遍历评论 ID 列表，判断每个评论的状态
        Iterator<Long> iterator = commentIds.iterator();
        while (iterator.hasNext()) {
            Long commentId = iterator.next();
            if (commentId == null) {
                log.warn("评论ID列表中包含null值，已跳过");
                iterator.remove(); // 从列表中移除null值
            }
            if (setOperations.isMember(likeKey, commentId.toString())) {
                result.put(commentId, ArticleCommentVoteConstants.LIKE);
            } else if (setOperations.isMember(dislikeKey, commentId.toString())) {
                result.put(commentId, ArticleCommentVoteConstants.DISLIKE);
            } else if (setOperations.isMember(statelessKey, commentId.toString())) {
                result.put(commentId, ArticleCommentVoteConstants.STATELESS);
            }
            iterator.remove(); // 从列表中移除已处理的评论ID
        }
        // 查询redis
        // 将commentIds转换为字符串列表
//        List<String> commentIdStrs = commentIds.stream()
//                .map(Object::toString)
//                .collect(Collectors.toList());
        Collection<Object> commentIdObjects = commentIds.stream()
                .map(Object::toString)
                .collect(Collectors.toCollection(ArrayList::new));
        //TODO 以后改，现在懒得改了
        List<Object> objects = stringRedisTemplate.opsForHash().multiGet(RedisKeyConstants.ARTICLES_COMMENTS_SHOWSTATUS_USERS_DATA_KEY + userId.toString(), commentIdObjects);
        for (int i = 0; i < commentIds.size(); i++) {
            if (objects.get(i) != null) {
                result.put(commentIds.get(i), (Integer) objects.get(i));
            }
        }
        // 查询数据库
        return result;
    }

    @Transactional
    @Override
    public Boolean syncVote() {
        Set<String> userLikesKeys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY + "*");
        Set<String> userDislikesKeys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY + "*");
        Set<String> userStatelessKeys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY + "*");
        if (userLikesKeys.isEmpty() && userDislikesKeys.isEmpty() && userStatelessKeys.isEmpty()){
            log.info("没有需要同步的数据");
            return true;
        }
        List<ArticleCommentVote> votes = new ArrayList<>();      // 保存所有投票数据
        Set<Long> TotalcommentId = new HashSet<>();     // 保存所有评论id
        Map<Long, Set<String>> likesUserIdToCommentIdsMap = new HashMap<>();
        Map<Long, Set<String>> dislikesUserIdToCommentIdsMap = new HashMap<>();
        Map<Long, Set<String>> statelessUserIdToCommentIdsMap = new HashMap<>();
        for (String userLikesKey : userLikesKeys) {
            String userId = userLikesKey.replace(RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY, "");
            Set<String> commentIds = stringRedisTemplate.opsForSet().members(userLikesKey);
            for (String commentId : commentIds) {
                votes.add(new ArticleCommentVote(Long.parseLong(commentId), Long.parseLong(userId), ArticleCommentVoteConstants.LIKE, null, null));
                TotalcommentId.add(Long.parseLong(commentId));
                // 更新或新增likesUserIdToCommentIdsMap键值对，值的set集合新增commentId
                likesUserIdToCommentIdsMap.computeIfAbsent(Long.parseLong(userId), k -> new HashSet<>()).add(commentId);
            }
        }
        for (String userDislikesKey : userDislikesKeys) {
            String userId = userDislikesKey.replace(RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY, "");
            Set<String> commentIds = stringRedisTemplate.opsForSet().members(userDislikesKey);
            for (String commentId : commentIds) {
                votes.add(new ArticleCommentVote(Long.parseLong(commentId), Long.parseLong(userId), ArticleCommentVoteConstants.DISLIKE, null, null));
                TotalcommentId.add(Long.parseLong(commentId));
                // 更新或新增dislikesUserIdToCommentIdsMap键值对，值的set集合新增commentId
                dislikesUserIdToCommentIdsMap.computeIfAbsent(Long.parseLong(userId), k -> new HashSet<>()).add(commentId);
            }
        }
        for (String userStatelessKey : userStatelessKeys) {
            String userId = userStatelessKey.replace(RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY, "");
            Set<String> commentIds = stringRedisTemplate.opsForSet().members(userStatelessKey);
            for (String commentId : commentIds) {
                votes.add(new ArticleCommentVote(Long.parseLong(commentId), Long.parseLong(userId), ArticleCommentVoteConstants.STATELESS, null, null));
                TotalcommentId.add(Long.parseLong(commentId));
                // 添加到statelessUserIdToCommentIdsMap键值对，值的set集合新增commentId
                statelessUserIdToCommentIdsMap.computeIfAbsent(Long.parseLong(userId), k -> new HashSet<>()).add(commentId);
            }
        }
        // 根据votes执行落库逻辑（包含插入/更新）
        if (!votes.isEmpty()){
            int i = articleCommentVoteMapper.batchInsertOrUpdate(votes);
            if (i < 0){
                throw new ClientException(HttpStatus.ERROR, "批量插入或更新数据失败");
            }
            log.info("批量插入或更新数据成功，数量为：{}", i);
        } else {
            log.info("没有需要落库的数据");
            return true;
        }
        // 根据TotalcommentId集合中的commentId，利用聚合函数获取对应表中对应评论的likeCount和dislikeCount，封装成List<updateCommentVoteCountDTO> updateCommentVoteCountDTOList
        List<UpdateCommentVoteCountDTO> updateCommentVoteCountDTOList = getCommentLikeCountAndDislikeCountByListOfCommentId(TotalcommentId);
        // 根据updateCommentVoteCountDTOList执行批量更新的逻辑，作用的表为x_article_comments，使用case when then语法更新likeCount和dislikeCount
        int updated = batchUpdateCommentLikeCountAndDislikeCount(updateCommentVoteCountDTOList, MySQLBatchSizeConstants.DEFAULT_UPDATE_BATCH_SIZE);
        if (updated < 0){
            throw new ClientException(HttpStatus.ERROR, "批量更新数据失败");
        }
        log.info("批量更新数据成功，更新数量为：{}", updated);
        // 清空Redis中的数据
        DefaultRedisScript<Long> deleteScript = new DefaultRedisScript<>();
        deleteScript.setScriptSource(new ResourceScriptSource(new ClassPathResource(RedisLuaConstants.BATCH_REMOVE_MEMBERS_FROM_SET_LUA_SCRIPT_PATH)));
        deleteScript.setResultType(Long.class);
        likesUserIdToCommentIdsMap.forEach((userId, commentIdSet) -> {
            Long result = stringRedisTemplate.execute(deleteScript, List.of(RedisKeyConstants.ARTICLES_COMMENTS_LIKES_USERS_KEY + userId.toString()), commentIdSet.toArray());
            if (result == null || result < 0){
                log.error("批量删除用户 {} 缓存点赞的评论失败，欲删除的commentId -> {}", userId, commentIdSet);
            }
        });
        dislikesUserIdToCommentIdsMap.forEach((userId, commentIdSet) -> {
            Long result = stringRedisTemplate.execute(deleteScript, List.of(RedisKeyConstants.ARTICLES_COMMENTS_DISLIKES_USERS_KEY + userId.toString()), commentIdSet.toArray());
            if (result == null || result < 0){
                log.error("批量删除用户 {} 缓存点踩的评论失败，欲删除的commentId -> {}", userId, commentIdSet);
            }
        });
        statelessUserIdToCommentIdsMap.forEach((userId, commentIdSet) -> {
            Long result = stringRedisTemplate.execute(deleteScript, List.of(RedisKeyConstants.ARTICLES_COMMENTS_STATELESS_USERS_KEY + userId.toString()), commentIdSet.toArray());
            if (result == null || result < 0){
                log.error("批量删除用户 {} 缓存无状态的评论失败，欲删除的commentId -> {}", userId, commentIdSet);
            }
        });
        return true;
    }

    /**
     * 批量更新评论的点赞数和点踩数
     * @param updateCommentVoteCountDTOList     需要更新的评论点赞数和点踩数列表
     * @param batchSize                   批次大小，建议根据实际情况调整，过大可能导致单次更新过慢，过小可能导致更新次数过多
     * @return      成功更新的记录数
     */
    public int batchUpdateCommentLikeCountAndDislikeCount(List<UpdateCommentVoteCountDTO> updateCommentVoteCountDTOList, Integer batchSize) {
        int totalUpdated = 0;
        for (int i = 0; i < updateCommentVoteCountDTOList.size(); i += batchSize) {
            // 截取当前批次的数据
            List<UpdateCommentVoteCountDTO> batch = updateCommentVoteCountDTOList.subList(
                    i,
                    Math.min(i + batchSize, updateCommentVoteCountDTOList.size())
            );
            // 执行当前批次的更新
            int updated = articleCommentMapper.batchUpdateCommentLikeCountAndDislikeCount(batch);
            if (updated < 0) {
                log.error("批量更新数据失败，当前批次更新数量: {}", updated);
                return -1;
            }
            totalUpdated += updated;

            log.info("批量更新评论点赞/点踩数，当前批次更新数量: {}, 累计更新数量: {}", updated, totalUpdated);
        }
        return totalUpdated;
    }

    /**
     * 根据评论ID列表聚合查询点赞和点踩数量
     * @param totalcommentId    评论ID集合
     * @return  评论点赞数和点踩数列表
     */
    public List<UpdateCommentVoteCountDTO> getCommentLikeCountAndDislikeCountByListOfCommentId(Set<Long> totalcommentId) {
        return articleCommentVoteMapper.selectCommentLikeCountAndDislikeCountByListOfCommentId(totalcommentId);
    }



    /**
     * 验证并构建排序条件，防止SQL注入
     * @param orderBy 排序参数
     * @return 安全的排序条件
     */
    private String validateAndBuildOrderBy(String orderBy) {
        if (orderBy == null || orderBy.trim().isEmpty()) {
            // 默认按点赞数降序排序
            return "likes DESC";
        }

        // 定义允许的排序字段白名单
        String orderByTrimmed = orderBy.trim();

        // 验证排序字段和方向是否在允许范围内
        if (orderByTrimmed.matches("^(likes|stars|views|create_time|update_time|published_at)\\s+(ASC|DESC|asc|desc)$")) {
            return orderByTrimmed;
        }

        // 如果不在白名单中，默认使用likes DESC排序
        return "likes DESC";
    }

    /**
     * 触发延迟任务，确保在DELAY_SECONDS后执行一次
     */
    private void delayHandleArticleViews(){
        log.info("进入延时任务逻辑");
        RLock lock = redisson.getLock(RedisKeyConstants.ARTICLES_VIEWS_LOCK_KEY);
        boolean isLock = false;
        try {
            // 尝试获取锁，
            isLock = lock.tryLock(0, EXPIRED_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        log.info("尝试获取分布式锁 -> {}",isLock);
        if (!isLock){
            // 已经有线程获取锁，直接返回
            return;
        }
        scheduler.schedule(() -> {
            try{
                log.info("进入处理逻辑");
                handleArticleViews();
            }finally {
                if (lock.isHeldByCurrentThread()){
                    lock.unlock();
                }
            }
        }, DELAY_SECONDS, TimeUnit.SECONDS);
    }

    private void handleArticleViews() {
        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus status) {
                try {
                    //1. 获取包含userId和articleId的集合
                    Set<String> keys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_VIEWS_USERS_KEY + "*");
//                    Set<Map.Entry<Long, Long>> entrySet = new HashSet<>();
                    List<ArticleIdsWithUserIdsDTO> dtoList = new ArrayList<>();
                    if (keys != null && !keys.isEmpty()) {
                        for (String key : keys) {
                            String userId = key.replace(RedisKeyConstants.ARTICLES_VIEWS_USERS_KEY, "");
                            Set<String> articleIds = stringRedisTemplate.opsForSet().members(key);
                            if (articleIds != null && !articleIds.isEmpty()) {
                                for (String articleId : articleIds) {
                                    Long articleIdLong = Long.parseLong(articleId);
//                                    entrySet.add(Map.entry(articleIdLong, Long.parseLong(userId)));
                                    dtoList.add(new ArticleIdsWithUserIdsDTO(articleIdLong, Long.parseLong(userId)));
                                }
                            }
                        }
                        //2. 批量查询文章浏览记录，匹配redis中的记录，计算浏览量变化量
                        List<ArticleView> articleViews = getArticleViewsByListofArticleIdsWithUserIds(dtoList);
                        if (articleViews != null && !articleViews.isEmpty()) {
                            Map<Long, Long> articleCountMap = articleViews.stream()
                                    .collect(Collectors.groupingBy(
                                            ArticleView::getArticleId,
                                            Collectors.counting()
                                    ));
                            log.info("articleCountMap berore-> {}",articleCountMap);
                            articleCountMap.forEach((articleId, count) -> {
                                String deltaKey = RedisKeyConstants.ARTICLES_VIEWS_DELTA_KEY;
                                log.info("redis -> before -> {}",stringRedisTemplate.opsForHash().get(deltaKey, articleId.toString()));
                                stringRedisTemplate.opsForHash().increment(deltaKey, articleId.toString(), -count);
                                log.info("redis -> after -> {}",stringRedisTemplate.opsForHash().get(deltaKey, articleId.toString()));
                            });
                            log.info("articleCountMap after-> {}",articleCountMap);
                        }
                        //2.2 构建Map<Long, Long> 文章ID -> 浏览量变化量；游览量从redis中获取
                        Map<Object, Object> deltaEntries = stringRedisTemplate.opsForHash().entries(RedisKeyConstants.ARTICLES_VIEWS_DELTA_KEY);
                        Map<Long, Long> articleViewsDelta = deltaEntries.entrySet().stream()
                                .collect(Collectors.toMap(
                                        entry -> Long.valueOf(entry.getKey().toString()),
                                        entry -> Long.valueOf(entry.getValue().toString())
                                ));
                        //3. 批量插入文章浏览记录
                        if (dtoList != null && !dtoList.isEmpty()) {
                            log.info("dtoList -> {}",dtoList);
                            int i = batchCreateArticleViews(dtoList);
                        }
                        //4. 批量更新文章浏览量
                        //TODO batchUpdateArticleViews方法需要改造，防止SQL过长导致执行失败
                        log.info("articleViewsDelta -> {}",articleViewsDelta);
                        int i = batchUpdateArticleViews(articleViewsDelta);
                        log.info("更新文章浏览量数量 -> {}", i);
                        //5. 清理Redis中的数据
                        DefaultRedisScript<Long> deleteScript = new DefaultRedisScript<>();
                        deleteScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("redis/lua/del_articles_views.lua")));
                        deleteScript.setResultType(Long.class);
                        Long execute = stringRedisTemplate.execute(deleteScript, Collections.emptyList(), RedisKeyConstants.ARTICLES_VIEWS_USERS_KEY + "*");
                        log.info("删除key数量 -> {}", execute);
                    }
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("执行业务逻辑失败，事务回滚", e);
                    throw e;
                }
            }
        });
    }

    @Override
    public List<ArticleWithUsernameVO> selectArticlesForEsSync(Instant lastSyncTime, List<Long> failedIds) {
        return articleMapper.selectArticlesForEsSync(lastSyncTime, failedIds);
    }

    // ==================== Markdown 文章（v2） ====================

    private static final int MAX_CONTENT_MD_LENGTH = 5 * 1024 * 1024; // 5MB 文本上限

    @Override
    @Transactional
    public void saveMarkdownArticle(ArticleMarkdownDraftDTO dto, MultipartFile coverImage) {
        // 1. 参数校验
        if (dto == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求体不能为空");
        }
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "标题不能为空");
        }
        if (dto.getContentMd() == null || dto.getContentMd().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容不能为空");
        }
        if (dto.getContentMd().length() > MAX_CONTENT_MD_LENGTH) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容过长，请控制在 5MB 以内");
        }

        // 2. 从 SpringSecurity 获取当前用户信息（复用 v1 模式）
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null){
            throw new ClientException(HttpStatus.UNAUTHORIZED, "用户未登录或登录信息异常");
        }
        String username = userReadApi.getUsernameByUserId(userId);

        // 3. 可选：上传封面图片
        Long coverAssetId = null;
        String coverAssetUrl = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            String relativePath = FilePathConstants.USER + userId
                    + ArticleUploadPathConstant.ARTICLE_UPLOAD_PATH + "/cover";
            String url = fileWriteApi.uploadImage(coverImage, relativePath);

            ArticleAsset articleAsset = new ArticleAsset();
            articleAsset.setUrl(url);
            articleAsset.setUserId(userId);
            articleAsset.setOwnerUser(username);
            articleAsset.setCreateTime(Instant.now());
            articleAsset.setUpdateTime(Instant.now());
            int r = articleMapper.insertArticleAsset(articleAsset);
            if (r <= 0 || articleAsset.getId() == null) {
                throw new ClientException(HttpStatus.ERROR, "封面上传失败");
            }
            coverAssetId = articleAsset.getId();
            coverAssetUrl = url;
        }

        // 4. 构建 Article 实体
        Article article = new Article();
        Boolean isPublished = dto.getIsPublished();
        if (isPublished == null || !isPublished) {
            article.setStatus(ArticleStatusConstant.STATUS_DRAFT);
            article.setPublishedAt(null);
        } else {
            article.setStatus(ArticleStatusConstant.STATUS_PUBLISHED);
            article.setPublishedAt(Instant.now());
        }
        article.setTitle(dto.getTitle().trim());
        article.setSummary(dto.getSummary());
        article.setContentFormat(ArticleContentFormatConstant.MARKDOWN);
        article.setVersion(1);
        article.setContentJson(null);
        article.setRemark(dto.getRemark());
        article.setCoverAssetId(coverAssetId);
        article.setCoverAssetUrl(coverAssetUrl);
        article.setUserCreateBy(userId != null ? userId.toString() : null);
        article.setUserUpdateBy(userId != null ? userId.toString() : null);
        article.setCreateTime(Instant.now());
        article.setUpdateTime(Instant.now());

        // 5. 插入 article 表
        int inserted = articleMapper.insertArticle(article);
        if (inserted <= 0 || article.getId() == null) {
            throw new ClientException(HttpStatus.ERROR, "保存文章失败");
        }
        Long articleId = article.getId();
        // 将新文章 ID 写入布隆过滤器，保证后续查询能命中（缓存穿透防护）
        articleBloomFilterService.add(articleId);

        // 6. 插入 article_content 表（Markdown 原文）
        ArticleContent articleContent = new ArticleContent();
        articleContent.setArticleId(articleId);
        articleContent.setContentMd(dto.getContentMd());
        articleContent.setCreateTime(Instant.now());
        articleContent.setUpdateTime(Instant.now());
        int contentInserted = articleMapper.insertArticleContent(articleContent);
        if (contentInserted <= 0) {
            throw new ClientException(HttpStatus.ERROR, "保存文章内容失败");
        }
        log.info("Markdown 文章内容已保存，articleId={}", articleId);

        // 7. 绑定标签
        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            // 校签名称长度不能超过 64 个字符，最多 10 个标签
            if (dto.getTags().stream().anyMatch(tag -> tag.length() > MAX_TAG_NAME_LENGTH)) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "标签名称长度不能超过 " + MAX_TAG_NAME_LENGTH + " 个字符");
            }
            if (dto.getTags().size() > MAX_TAG_COUNT) {
                throw new ClientException(HttpStatus.BAD_REQUEST, "最多只能绑定 " + MAX_TAG_COUNT + " 个标签");
            }
            Boolean isSaveTag = tagService.batchSaveTag(
                    TagTargetTypeConstant.ARTICLE.getCode(), articleId, dto.getTags());
            if (!isSaveTag) {
                throw new ClientException(HttpStatus.ERROR, "保存文章标签失败");
            }
        }

        // 8. 更新x_user_profiles表中的文章数
        int i = userProfileMapper.updateArticleCount(userId, 1);
        if (i <= 0) {
            log.error("更新用户文章数失败，用户userId={}, 文章变化量i={}", userId, i);
            throw new ClientException(HttpStatus.ERROR, "更新用户文章数失败");
        }
        log.info("更新用户文章数成功，用户userId={}, 文章变化量i={}", userId, i);
    }

    @Override
    public ArticleMarkdownDetailVO getMarkdownArticleByArticleId(Long userId, Long articleId) {
        // 0. 优先读取热点缓存（缓存频繁被访问的文章，减轻数据库压力）
        ArticleHotCacheData cacheData = articleCacheService.get(articleId);
        if (cacheData != null) {
            // 记录访问次数，达到阈值后重置文章缓存TTL
            articleCacheService.recordRead(articleId, cacheData);
            // 缓存中不含 isOwner，按当前请求用户动态计算；同时基于缓存数据再次校验权限
            Article cachedArticle = cacheData.getArticle();
            Long cachedCurrentUserId = userReadApi.getCurrentUserId();
            checkArticleViewPermission(cachedArticle, cachedCurrentUserId);
            Boolean cachedIsOwner = cachedCurrentUserId != null && cachedCurrentUserId.equals(userId);
            log.info("文章 {} 命中热点缓存，直接返回", articleId);
            return new ArticleMarkdownDetailVO(cachedIsOwner, cacheData.getTagVOs(),
                    cacheData.getContentMd(), cachedArticle);
        }

        // 布隆过滤器预判：ID 一定不存在时直接拦截，避免缓存未命中后穿透到 MySQL（缓存穿透防护）
        if (!articleBloomFilterService.maybeContains(articleId)) {
            log.info("文章 {} 未通过布隆过滤器预判，直接返回不存在（拦截缓存穿透）", articleId);
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 1. 获取文章
        Article article = articleMapper.selectArticleById(articleId);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 2. 获取当前登录用户 ID（允许匿名访问）
        Long currentUserId = null;
        currentUserId = userReadApi.getCurrentUserId();

        // 3. 权限校验：非公开文章仅作者可看
        checkArticleViewPermission(article, currentUserId);

        // 4. 判断是否为作者
        Boolean isOwner = currentUserId != null && currentUserId.equals(userId);

        // 5. 获取 Markdown 内容
        ArticleContent articleContent = articleMapper.selectArticleContentByArticleId(articleId);
        String contentMd = articleContent != null ? articleContent.getContentMd() : null;

        // 6. 获取标签列表
        List<TagVO> tagsVO = tagService.getTagVOsByTargetId(
                TagTargetTypeConstant.ARTICLE.getCode(), articleId);
        log.info("获取标签列表 -> {}", tagsVO);

        // 7. 记录访问次数，达到阈值后加入热点缓存
        articleCacheService.recordRead(articleId, new ArticleHotCacheData(article, tagsVO, null, contentMd));

        // 8. 封装返回结果
        return new ArticleMarkdownDetailVO(isOwner, tagsVO, contentMd, article);
    }

    @Override
    @Transactional
    public void updateMarkdownArticle(ArticleMarkdownDraftDTO dto, MultipartFile coverImage, Long articleId) {
        // 1. 参数校验
        if (dto == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求体不能为空");
        }
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "标题不能为空");
        }
        if (dto.getContentMd() == null || dto.getContentMd().trim().isEmpty()) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容不能为空");
        }
        if (dto.getContentMd().length() > MAX_CONTENT_MD_LENGTH) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章内容过长，请控制在 5MB 以内");
        }
        if (articleId == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "文章 ID 不能为空");
        }

        // 2. 获取当前用户
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            throw new ClientException(HttpStatus.UNAUTHORIZED, "用户未登录或登录信息异常");
        }
        String username = userReadApi.getUsernameByUserId(userId);

        // 3. 校验文章存在且当前用户是作者
        Article existingArticle = articleMapper.selectArticleById(articleId);
        if (existingArticle == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        String articleOwnerIdStr = existingArticle.getUserCreateBy();
        Long articleOwnerId = articleOwnerIdStr != null ? Long.valueOf(articleOwnerIdStr) : null;
        if (!userId.equals(articleOwnerId)) {
            throw new ClientException(HttpStatus.FORBIDDEN, "无权编辑该文章");
        }

        // 4. 可选：上传新封面图片
        Long coverAssetId = existingArticle.getCoverAssetId();
        String coverAssetUrl = existingArticle.getCoverAssetUrl();
        if (coverImage != null && !coverImage.isEmpty()) {
            String relativePath = FilePathConstants.USER + userId
                    + ArticleUploadPathConstant.ARTICLE_UPLOAD_PATH + "/cover";
            String url = fileWriteApi.uploadImage(coverImage, relativePath);

            ArticleAsset articleAsset = new ArticleAsset();
            articleAsset.setUrl(url);
            articleAsset.setUserId(userId);
            articleAsset.setOwnerUser(username);
            articleAsset.setCreateTime(Instant.now());
            articleAsset.setUpdateTime(Instant.now());
            int r = articleMapper.insertArticleAsset(articleAsset);
            if (r <= 0 || articleAsset.getId() == null) {
                throw new ClientException(HttpStatus.ERROR, "封面上传失败");
            }
            coverAssetId = articleAsset.getId();
            coverAssetUrl = url;
        }

        // 5. 更新 article 表
        Article article = new Article();
        article.setId(articleId);
        article.setTitle(dto.getTitle().trim());
        article.setSummary(dto.getSummary());
        article.setCoverAssetId(coverAssetId);
        article.setCoverAssetUrl(coverAssetUrl);
        Boolean isPublished = dto.getIsPublished();
        if (isPublished != null && isPublished) {
            article.setStatus(ArticleStatusConstant.STATUS_PUBLISHED);
            // 若之前未发布，设置发布时间；否则保留原有发布时间
            article.setPublishedAt(
                    existingArticle.getPublishedAt() != null
                            ? existingArticle.getPublishedAt()
                            : Instant.now()
            );
        } else {
            // 保存为草稿时保留原有状态（不强制改状态）
            article.setStatus(existingArticle.getStatus());
            article.setPublishedAt(existingArticle.getPublishedAt());
        }
        article.setVersion(existingArticle.getVersion() + 1);
        article.setRemark(dto.getRemark());
        article.setUserUpdateBy(userId.toString());
        article.setUpdateTime(Instant.now());

        int updated = articleMapper.updateArticle(article);
        if (updated <= 0) {
            throw new ClientException(HttpStatus.ERROR, "更新文章失败");
        }

        // 6. 更新 article_content 表
        ArticleContent articleContent = new ArticleContent();
        articleContent.setArticleId(articleId);
        articleContent.setContentMd(dto.getContentMd());
        articleContent.setUpdateTime(Instant.now());
        int contentUpdated = articleMapper.updateArticleContent(articleContent);
        if (contentUpdated <= 0) {
            throw new ClientException(HttpStatus.ERROR, "更新文章内容失败");
        }
        log.info("Markdown 文章内容已更新，articleId={}", articleId);

        // 7. 重建标签：先删后建
        articleTagMapper.deleteByArticleId(articleId);
        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            Boolean isSaveTag = tagService.batchSaveTag(
                    TagTargetTypeConstant.ARTICLE.getCode(), articleId, dto.getTags());
            if (!isSaveTag) {
                throw new ClientException(HttpStatus.ERROR, "保存文章标签失败");
            }
        }

        // 8. 文章内容/标签已变更，失效热点缓存
        log.info("Markdown 文章内容/标签已变更，失效热点缓存，articleId={}", articleId);
        articleCacheService.remove(articleId);

        log.info("Markdown 文章更新完成，articleId={}, userId={}", articleId, userId);
    }

    // ==================== 文章点赞 ====================

    @Override
    public int toggleArticleLike(Long userId, Long articleId, Boolean isLike) {
        // 1. 参数校验
        if (userId == null || articleId == null || isLike == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "参数不完整");
        }

        // 2. 校验文章是否存在
        Article article = articleMapper.selectArticleById(articleId);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 3. 执行原子设置（Redis Lua 脚本，Hash 结构）
        String userLikeKey = RedisKeyConstants.ARTICLES_LIKES_USERS_KEY + userId;
        int isLikeInt = Boolean.TRUE.equals(isLike) ? 1 : 0;

        DefaultRedisScript<Long> setScript = new DefaultRedisScript<>();
        setScript.setScriptSource(new ResourceScriptSource(
                new ClassPathResource(RedisLuaConstants.ARTICLE_LIKE_TOGGLE_LUA_SCRIPT_PATH)));
        setScript.setResultType(Long.class);

        Long result = stringRedisTemplate.execute(setScript,
                List.of(userLikeKey), articleId.toString(), String.valueOf(isLikeInt));

        if (result == null) {
            throw new ClientException(HttpStatus.ERROR, "操作失败，请稍后重试");
        }

        log.info("用户 {} 对文章 {} 的点赞状态设置为: {}", userId, articleId, result == 1 ? "已点赞" : "已取消");

        // 4. 触发延迟同步任务
        delayHandleArticleLikesAndStars();

        return result.intValue();
    }

    @Override
    public boolean getArticleLikeStatus(Long userId, Long articleId) {
        if (userId == null || articleId == null) {
            return false;
        }
        String userLikeKey = RedisKeyConstants.ARTICLES_LIKES_USERS_KEY + userId;
        Object fieldValue = stringRedisTemplate.opsForHash().get(userLikeKey, articleId.toString());
        // 若 Redis Hash 中不存在该字段，查询数据库确认
        if (fieldValue == null) {
            Boolean dbStatus = articleLikesMapper.selectStatusByArticleIdAndUserId(articleId, userId);
            return Boolean.TRUE.equals(dbStatus);
        }
        return "1".equals(fieldValue.toString());
    }

    // ==================== 文章收藏 ====================

    @Override
    public int toggleArticleStar(Long userId, Long articleId, Boolean isStar) {
        // 1. 参数校验
        if (userId == null || articleId == null || isStar == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "参数不完整");
        }

        // 2. 校验文章是否存在
        Article article = articleMapper.selectArticleById(articleId);
        if (article == null) {
            throw new ClientException(HttpStatus.NOT_FOUND, "文章不存在");
        }

        // 3. 执行原子设置（Redis Lua 脚本，Hash 结构）
        String userStarKey = RedisKeyConstants.ARTICLES_STARS_USERS_KEY + userId;
        int isLikeInt = Boolean.TRUE.equals(isStar) ? 1 : 0;

        DefaultRedisScript<Long> setScript = new DefaultRedisScript<>();
        setScript.setScriptSource(new ResourceScriptSource(
                new ClassPathResource(RedisLuaConstants.ARTICLE_LIKE_TOGGLE_LUA_SCRIPT_PATH)));
        setScript.setResultType(Long.class);

        Long result = stringRedisTemplate.execute(setScript,
                List.of(userStarKey), articleId.toString(), String.valueOf(isLikeInt));

        if (result == null) {
            throw new ClientException(HttpStatus.ERROR, "操作失败，请稍后重试");
        }

        log.info("用户 {} 对文章 {} 的收藏状态设置为: {}", userId, articleId, result == 1 ? "已收藏" : "已取消");

        // 4. 触发延迟同步任务
        delayHandleArticleLikesAndStars();

        return result.intValue();
    }

    @Override
    public boolean getArticleStarStatus(Long userId, Long articleId) {
        if (userId == null || articleId == null) {
            return false;
        }
        String userStarKey = RedisKeyConstants.ARTICLES_STARS_USERS_KEY + userId;
        Object fieldValue = stringRedisTemplate.opsForHash().get(userStarKey, articleId.toString());
        // 若 Redis Hash 中不存在该字段，查询数据库确认
        if (fieldValue == null) {
            Boolean dbStatus = articleStarsMapper.selectStatusByArticleIdAndUserId(articleId, userId);
            return Boolean.TRUE.equals(dbStatus);
        }
        return "1".equals(fieldValue.toString());
    }

    // ==================== 点赞/收藏数据同步 ====================

    /**
     * 同步文章点赞和收藏数据到数据库，同时更新x_user_profiles中的点赞数和收藏数
     * @return  是否同步成功
     */
    @Override
    public Boolean syncLikeAndStar() {
        log.info("开始同步文章点赞和收藏数据...");
        // ---- 点赞同步（Hash 结构）----
        Set<Long> allLikesArticleIds = new HashSet<>();
        List<ArticleLikeCountVO> articleLikesCountVO = new ArrayList<>();
        Set<String> userLikeKeys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_LIKES_USERS_KEY + "*");
        if (userLikeKeys != null && !userLikeKeys.isEmpty()) {
            List<ArticleLikes> likesList = new ArrayList<>();
            for (String key : userLikeKeys) {
                String userIdStr = key.replace(RedisKeyConstants.ARTICLES_LIKES_USERS_KEY, "");
                Long userId = Long.parseLong(userIdStr);
                // 读取 Hash 中所有字段及状态值
                Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
                if (entries != null && !entries.isEmpty()) {
                    for (Map.Entry<Object, Object> entry : entries.entrySet()) {
                        Long articleIdLong = Long.parseLong(entry.getKey().toString());
                        int status = Integer.parseInt(entry.getValue().toString());
                        allLikesArticleIds.add(articleIdLong);
                        ArticleLikes like = new ArticleLikes();
                        like.setArticleId(articleIdLong);
                        like.setUserId(userId);
                        like.setStatus(status); // 1=点赞, 0=取消
                        likesList.add(like);
                    }
                }
            }

            if (!likesList.isEmpty()) {
                int inserted = articleLikesMapper.batchInsertOrUpdate(likesList);
                log.info("点赞数据同步完成，处理 {} 条记录", inserted);
            }

            // 汇总后一次性查询，避免循环覆盖
            if (!allLikesArticleIds.isEmpty()) {
                articleLikesCountVO = articleLikesMapper.selectLikeCountByArticleIds(allLikesArticleIds);
            }
        }

        // ---- 收藏同步（Hash 结构）----
        Set<Long> allStarsArticleIds = new HashSet<>();
        List<ArticleStarCountVO> articleStarsCountVO = new ArrayList<>();
        Set<String> userStarKeys = stringRedisTemplate.keys(RedisKeyConstants.ARTICLES_STARS_USERS_KEY + "*");
        if (userStarKeys != null && !userStarKeys.isEmpty()) {
            List<ArticleStars> starsList = new ArrayList<>();
            for (String key : userStarKeys) {
                String userIdStr = key.replace(RedisKeyConstants.ARTICLES_STARS_USERS_KEY, "");
                Long userId = Long.parseLong(userIdStr);
                // 读取 Hash 中所有字段及状态值
                Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
                if (entries != null && !entries.isEmpty()) {
                    for (Map.Entry<Object, Object> entry : entries.entrySet()) {
                        Long articleIdLong = Long.parseLong(entry.getKey().toString());
                        int status = Integer.parseInt(entry.getValue().toString());
                        allStarsArticleIds.add(articleIdLong);
                        ArticleStars star = new ArticleStars();
                        star.setArticleId(articleIdLong);
                        star.setUserId(userId);
                        star.setStatus(status); // 1=收藏, 0=取消
                        starsList.add(star);
                    }
                }
            }

            if (!starsList.isEmpty()) {
                int inserted = articleStarsMapper.batchInsertOrUpdate(starsList);
                log.info("收藏数据同步完成");
            }

            // 汇总后一次性查询，避免循环覆盖
            if (!allStarsArticleIds.isEmpty()) {
                articleStarsCountVO = articleStarsMapper.selectStarCountByArticleIds(allStarsArticleIds);
            }

        }

        // ---- 更新文章计数（合并 Likes + Stars 后批量更新）----
        if (!articleStarsCountVO.isEmpty() || !articleLikesCountVO.isEmpty()) {
            List<ArticleLikeCountVO> finalArticleLikesCountVO = articleLikesCountVO;
            List<ArticleStarCountVO> finalArticleStarsCountVO = articleStarsCountVO;
            transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                @Override
                protected void doInTransactionWithoutResult(TransactionStatus status) {
                    try {
                        // 以 articleId 为 key，合并 Likes 和 Stars 数据
                        Map<Long, UpdateArticleLikesAndStarsDTO> mergeMap = new LinkedHashMap<>();

                        // 填入点赞计数
                        for (ArticleLikeCountVO likeVO : finalArticleLikesCountVO) {
                            UpdateArticleLikesAndStarsDTO dto = mergeMap.computeIfAbsent(
                                    likeVO.getArticleId(),
                                    k -> new UpdateArticleLikesAndStarsDTO());
                            dto.setArticleId(likeVO.getArticleId());
                            dto.setLikes(likeVO.getLikeCount());
                        }

                        // 填入收藏计数（同一 articleId 合并到已有 DTO）
                        for (ArticleStarCountVO starVO : finalArticleStarsCountVO) {
                            UpdateArticleLikesAndStarsDTO dto = mergeMap.computeIfAbsent(
                                    starVO.getArticleId(),
                                    k -> new UpdateArticleLikesAndStarsDTO());
                            dto.setArticleId(starVO.getArticleId());
                            dto.setStars(starVO.getStarCount());
                        }

                        List<UpdateArticleLikesAndStarsDTO> updateArticleLikesAndStarsDTOList =
                                new ArrayList<>(mergeMap.values());

                        if (!updateArticleLikesAndStarsDTOList.isEmpty()) {
                            int updated = articleMapper.batchUpdateArticleLikesAndStars(
                                    updateArticleLikesAndStarsDTOList);
                            log.info("批量更新文章点赞/收藏数: {} 条", updated);

                            // ---- 同步更新 x_user_profiles 的点赞/收藏统计 ----
                            Set<Long> affectedArticleIds = updateArticleLikesAndStarsDTOList.stream()
                                    .map(UpdateArticleLikesAndStarsDTO::getArticleId)
                                    .collect(Collectors.toSet());
                            List<UserLikeStarCountDTO> userCounts = articleMapper
                                    .sumLikesAndStarsGroupByUserForArticles(affectedArticleIds);
                            if (userCounts != null && !userCounts.isEmpty()) {
                                int profileUpdated = userProfileMapper.batchUpdateLikeAndStarCount(userCounts);
                                log.info("批量更新用户资料点赞/收藏数: {} 位用户", profileUpdated);
                            }
                        }
                    } catch (Exception e) {
                        status.setRollbackOnly();
                        log.error("更新文章点赞/收藏计数失败", e);
                        throw e;
                    }
                }
            });
        }

        // ---- 清理 Redis 中的点赞/收藏 Hash ----
        if (userLikeKeys != null) {
            for (String key : userLikeKeys) {
                stringRedisTemplate.delete(key);
            }
        }
        if (userStarKeys != null) {
            for (String key : userStarKeys) {
                stringRedisTemplate.delete(key);
            }
        }

        log.info("文章点赞和收藏数据同步完成");
        return true;
    }

    /**
     * 触发延迟任务，处理文章点赞/收藏数据同步
     */
    private void delayHandleArticleLikesAndStars() {
        RLock lock = redisson.getLock(RedisKeyConstants.ARTICLES_LIKES_LOCK_KEY);
        boolean isLock = false;
        try {
            isLock = lock.tryLock(0, EXPIRED_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        if (!isLock) {
            // 已有线程获取锁，直接返回
            return;
        }
        scheduler.schedule(() -> {
            try {
                log.info("进入文章点赞/收藏延迟同步逻辑");
                syncLikeAndStar();
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }, DELAY_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 检查文章的查看权限
     * @param article 文章实体
     * @param currentUserId 当前登录用户ID
     */
    private void checkArticleViewPermission(Article article, Long currentUserId) {
        String articleOwnerIdStr = article.getUserCreateBy();
        Long articleOwnerId = articleOwnerIdStr != null ? Long.valueOf(articleOwnerIdStr) : null;
        if (article.getStatus() != ArticleStatusConstant.STATUS_PUBLISHED) {
            if (currentUserId == null || !currentUserId.equals(articleOwnerId)) {
                throw new ClientException(HttpStatus.FORBIDDEN, "无权查看该文章");
            }
        }
    }

    /**
     * 发送文章创建事件 —— RabbitMQ 临时禁用（保留代码，以后可能启用）
     * @param articleId 文章ID
     */
//    private void publishArticleCreateEvent(Long articleId) {
//        ArticleCreateData articleCreateData = new ArticleCreateData(articleId);
//        BaseEvent<ArticleCreateData> articleCreateEvent = BaseEvent.<ArticleCreateData>builder()
//                .eventId(UUID.randomUUID().toString())
//                .eventType(EventTypeConstant.ARTICLE_CREATE_EVENT)
//                .timestamp(Instant.now())
//                .version(1)
//                .traceId(UUID.randomUUID().toString())
//                .source("spaceblog-server")
//                .data(articleCreateData)
//                .build();
//        rabbitTemplate.convertAndSend(
//                RabbitMQConstant.ARTICLE_EVNENT_EXCHANGE_KEY,
//                RabbitMQConstant.ARTICLE_SAVE_QUEUE_KEY,
//                articleCreateEvent);
//    }

    // ==================== Feed 流 ====================

    private static final String FEED_TYPE_LATEST = "latest";
    private static final String FEED_TYPE_RECOMMENDED = "recommended";

    /**
     * 获取文章 Feed 流（最新/推荐），使用游标分页
     * <p>
     * 游标校验：最新模式需 lastPublishedAt 和 lastId 同时有值或同时为空；
     * 推荐模式需 lastScore 和 lastId 同时有值或同时为空。
     * 查询 limit+1 条记录，若存在第 limit+1 条则用其字段作为返回的游标。
     */
    @Override
    public ArticleCursorPageVO<ArticleFeedVO> getArticleFeed(ArticleFeedQueryDTO queryDTO) {
        if (queryDTO == null) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "请求参数不能为空");
        }

        String feedType = queryDTO.getFeedType();
        if (feedType == null || feedType.isBlank()) {
            feedType = FEED_TYPE_LATEST;
        }
        int limit = normalizeLimit(queryDTO.getLimit());

        if (FEED_TYPE_LATEST.equals(feedType)) {
            return getLatestFeed(queryDTO, limit);
        } else if (FEED_TYPE_RECOMMENDED.equals(feedType)) {
            return getRecommendedFeed(queryDTO, limit);
        } else {
            throw new ClientException(HttpStatus.BAD_REQUEST, "不支持的 feedType: " + feedType + "，可选值: latest, recommended");
        }
    }

    /**
     * 获取最新文章 Feed（按发布时间倒序）
     */
    private ArticleCursorPageVO<ArticleFeedVO> getLatestFeed(ArticleFeedQueryDTO queryDTO, int limit) {
        // 游标全有或全无校验
        if ((queryDTO.getLastPublishedAt() == null) != (queryDTO.getLastId() == null)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "lastPublishedAt 和 lastId 必须同时提供或同时为空");
        }

        Instant lastPublishedAt = null;
        if (queryDTO.getLastPublishedAt() != null) {
            lastPublishedAt = Instant.ofEpochMilli(queryDTO.getLastPublishedAt());
        }

        // 多取一条，用于判断是否有下一页
        List<ArticleFeedVO> records = articleMapper.selectLatestArticlesCursor(
                lastPublishedAt, queryDTO.getLastId(), limit + 1);

        return buildLatestCursorPage(records, limit);
    }

    /**
     * 获取推荐文章 Feed（按推荐评分倒序）
     */
    private ArticleCursorPageVO<ArticleFeedVO> getRecommendedFeed(ArticleFeedQueryDTO queryDTO, int limit) {
        // 游标全有或全无校验
        if ((queryDTO.getLastScore() == null) != (queryDTO.getLastId() == null)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "lastScore 和 lastId 必须同时提供或同时为空");
        }

        // 多取一条，用于判断是否有下一页
        List<ArticleFeedVO> records = articleMapper.selectRecommendedArticlesCursor(
                queryDTO.getLastScore(), queryDTO.getLastId(), limit + 1);

        return buildRecommendedCursorPage(records, limit);
    }

    /**
     * 构建最新模式游标分页结果
     * records 可能包含 limit+1 条，多出来的一条用于提取下一页游标
     */
    private ArticleCursorPageVO<ArticleFeedVO> buildLatestCursorPage(List<ArticleFeedVO> records, int limit) {
        ArticleCursorPageVO<ArticleFeedVO> page = new ArticleCursorPageVO<>();

        if (records == null || records.isEmpty()) {
            page.setRecords(new ArrayList<>());
            return page;
        }

        boolean hasMore = records.size() > limit;
        if (hasMore) {
            records = records.subList(0, limit);
        }

        page.setRecords(records);

        if (hasMore) {
            ArticleFeedVO last = records.get(records.size() - 1);
            if (last.getPublishedAt() != null) {
                page.setLastPublishedAt(last.getPublishedAt().toEpochMilli());
            }
            page.setLastId(last.getId());
        }

        return page;
    }

    /**
     * 构建推荐模式游标分页结果
     */
    private ArticleCursorPageVO<ArticleFeedVO> buildRecommendedCursorPage(List<ArticleFeedVO> records, int limit) {
        ArticleCursorPageVO<ArticleFeedVO> page = new ArticleCursorPageVO<>();

        if (records == null || records.isEmpty()) {
            page.setRecords(new ArrayList<>());
            return page;
        }

        boolean hasMore = records.size() > limit;
        if (hasMore) {
            records = records.subList(0, limit);
        }

        page.setRecords(records);

        if (hasMore) {
            ArticleFeedVO last = records.get(records.size() - 1);
            // 重新计算最后一条的推荐评分作为下一页游标
            long lastScore = (last.getLikes() != null ? last.getLikes() : 0) * 2
                    + (last.getStars() != null ? last.getStars() : 0) * 3
                    + (long) ((last.getViews() != null ? last.getViews() : 0) * 0.5);
            page.setLastScore(lastScore);
            page.setLastId(last.getId());
        }

        return page;
    }

    /**
     * 标准化 limit 参数
     */
    private int normalizeLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return 10;
        }
        return Math.min(limit, 50); // 上限 50，防止一次拉取过多
    }
}