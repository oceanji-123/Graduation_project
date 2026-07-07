package com.qingyan.education.service;

import com.qingyan.education.entity.DailySentence;
import java.util.List;
import java.util.Map;

public interface DailySentenceService {
    Map<String, Object> getTodaySentence();
    List<DailySentence> getHistory(int limit);
    Map<String, Object> generateAndSaveSentence(int difficulty);
}
