package com.anon.spaceblogserver.modules.tag.service.impl;

import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.tag.mapper.TagMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TagSearchTest {
    private final TagMapper mapper = mock(TagMapper.class);
    private final TagServiceImpl service = new TagServiceImpl();

    TagSearchTest() {
        ReflectionTestUtils.setField(service, "tagMapper", mapper);
    }

    @Test
    void normalizesKeywordBeforeLookingUpPublicTags() {
        var matches = List.of("spring-boot", "spring-boot-test");
        when(mapper.searchPublicSlugs("spring-boot")).thenReturn(matches);
        assertEquals(matches, service.searchTags(" Spring   Boot "));
    }

    @Test
    void avoidsEmptyAndOversizedSubstringQueries() {
        assertThrows(ClientException.class, () -> service.searchTags("  "));
        assertTrue(service.searchTags("---").isEmpty());
        assertTrue(service.searchTags("a".repeat(121)).isEmpty());
        verifyNoInteractions(mapper);
    }
}
