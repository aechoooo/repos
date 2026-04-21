package com.example.dictionary.server;

import com.example.dictionary.common.Translator;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TranslatorService implements Translator {
    private final Map<String, String> dictionary;

    public TranslatorService() {
        this.dictionary = buildDictionary();
    }

    private Map<String, String> buildDictionary() {
        Map<String, String> englishToChinese = new HashMap<String, String>();
        englishToChinese.put("hello", "你好");
        englishToChinese.put("world", "世界");
        englishToChinese.put("computer", "计算机");
        englishToChinese.put("network", "网络");
        englishToChinese.put("java", "Java");
        englishToChinese.put("dictionary", "词典");
        englishToChinese.put("student", "学生");
        englishToChinese.put("teacher", "老师");
        englishToChinese.put("book", "书");
        englishToChinese.put("school", "学校");
        englishToChinese.put("data", "数据");
        englishToChinese.put("algorithm", "算法");

        Map<String, String> finalDictionary = new HashMap<String, String>();
        for (Map.Entry<String, String> entry : englishToChinese.entrySet()) {
            finalDictionary.put(entry.getKey(), entry.getValue());
            finalDictionary.put(entry.getValue(), entry.getKey());
        }
        return Collections.unmodifiableMap(finalDictionary);
    }

    @Override
    public String translate(String str) {
        if (str == null) {
            return null;
        }
        String input = str.trim();
        if (input.isEmpty()) {
            return null;
        }

        String directMatch = dictionary.get(input);
        if (directMatch != null) {
            return directMatch;
        }

        // 英文输入统一按小写再查一次，兼容大小写输入。
        String lowerCase = input.toLowerCase(Locale.ENGLISH);
        return dictionary.get(lowerCase);
    }
}
