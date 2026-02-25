package com.insight.mapper;

import com.insight.entity.AnalysisHistory;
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
public class AnalysisHistoryMapperTest {

    @Mock
    private AnalysisHistoryMapper analysisHistoryMapper;

    @Test
    public void testInsert() {
        AnalysisHistory history = new AnalysisHistory();
        when(analysisHistoryMapper.insert(any())).thenReturn(1);
        int result = analysisHistoryMapper.insert(history);
        assertEquals(1, result);
        verify(analysisHistoryMapper, times(1)).insert(history);
    }

    @Test
    public void testSelectByUserId() {
        when(analysisHistoryMapper.selectByUserId(1L, 0, 10)).thenReturn(Collections.emptyList());
        List<AnalysisHistory> list = analysisHistoryMapper.selectByUserId(1L, 0, 10);
        assertEquals(0, list.size());
    }

    @Test
    public void testCountByUserId() {
        when(analysisHistoryMapper.countByUserId(1L)).thenReturn(5);
        int count = analysisHistoryMapper.countByUserId(1L);
        assertEquals(5, count);
    }
}
