package io.github.hiroki1218.mijika.util;

/**
 * User-Agentを解析した結果
 *
 * @param browser ブラウザ名（例：Chrome）
 * @param os OS名（例：Windows）
 * @param device 端末の種類（例：Desktop）
 */
public record UserAgentInfo(String browser, String os, String device) {}
