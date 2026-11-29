package com.mrthaw.inventory_backend.common.util;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TraceHelperUtils {

    private static final List<String> excludeList = Arrays.asList(
            "org.springframework",
            "org.hibernate",
            "org.apache",
            "java",
            "jakarta"
    );

    public static String getTracesInString(List<StackTraceElement> traceList) {
        return traceList
                .stream()
                .map(StackTraceElement::toString)
                .filter(string -> excludeList.stream().noneMatch(string::startsWith))
                .collect(Collectors.joining("-----"));
    }
}
