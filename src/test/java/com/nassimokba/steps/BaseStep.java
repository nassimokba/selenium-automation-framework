package com.nassimokba.steps;

import com.nassimokba.pages.ShadyMeadows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class BaseStep {

    private static Map<String, Object> testData = new HashMap<>();
    protected final String CHECKIN = "CHECKIN";
    protected final String CHECKOUT = "CHECKOUT";
    @Autowired
    protected ShadyMeadows shadyMeadows;

    protected static void saveTestData(String key, Object value) {
        testData.put(key, value);
    }

    protected static Object getTestData(String key) {
        return testData.get(key);
    }
}
