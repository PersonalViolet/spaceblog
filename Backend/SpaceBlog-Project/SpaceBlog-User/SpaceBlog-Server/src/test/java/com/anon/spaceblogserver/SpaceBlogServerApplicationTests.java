package com.anon.spaceblogserver;

import com.anon.spaceblogserver.modules.tag.service.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class SpaceBlogServerApplicationTests {

    @Autowired
    private TagService tagService;

    @Test
    void contextLoads() {
    }

    @Test
    void testsaveTag() {
        System.out.println("开始测试");
        tagService.batchSaveTag("asd", 28L, List.of("该标签不会出现，因为targetType不合法"));
        tagService.batchSaveTag("article", 29L, List.of("I love you", "I LOVE you", "I LOVE YOU"));
        tagService.batchSaveTag("article", 30L, List.of("DO YOU LOVE ME?", "DO YOU love me?", "Do you love me?"));
        System.out.println("结束测试");
    }

    @Test
    void testBatchSaveTag() {
        List<String> tags = List.of("tag1", "tag2", "tag3");
        tagService.batchSaveTag("article", 10L, tags);
        tagService.batchSaveTag("artisle", 11L, tags);
    }

}
