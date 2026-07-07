package com.qingyan.education.service;

import com.qingyan.education.entity.VocabWord;
import java.util.List;
import java.util.Map;

public interface VocabService {
    List<VocabWord> getWordsByDifficulty(int difficulty);
    Map<String, Object> generateAndSaveWords(int difficulty, int count);
    Map<String, Object> markWordStatus(Long userId, Long wordId, Integer status);
    Map<String, Object> getVocabStats(Long userId);
    List<VocabWord> getLearningList(Long userId, int difficulty);
}
