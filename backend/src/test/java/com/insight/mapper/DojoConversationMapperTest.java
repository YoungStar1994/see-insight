package com.insight.mapper;

import com.insight.entity.DojoConversation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DojoConversationMapperTest {

    @Mock
    private DojoConversationMapper dojoConversationMapper;

    @Test
    public void testInsert() {
        DojoConversation conversation = new DojoConversation();
        when(dojoConversationMapper.insert(any())).thenReturn(1);
        int result = dojoConversationMapper.insert(conversation);
        assertEquals(1, result);
        verify(dojoConversationMapper, times(1)).insert(conversation);
    }

    @Test
    public void testSelectByUserId() {
        when(dojoConversationMapper.selectByUserId(1L, 0, 10)).thenReturn(Collections.emptyList());
        List<DojoConversation> list = dojoConversationMapper.selectByUserId(1L, 0, 10);
        assertEquals(0, list.size());
    }

    @Test
    public void testCountByUserId() {
        when(dojoConversationMapper.countByUserId(1L)).thenReturn(3);
        int count = dojoConversationMapper.countByUserId(1L);
        assertEquals(3, count);
    }
}
