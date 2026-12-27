package io.github.hiroki1218.mijika.dto;

/**
 * 短縮URLが開かれたときに、ブラウザから届いたヘッダーの値（解析する前）
 *
 * <p>送られてこなかった値はnullになる。
 *
 * @param referrer どのサイトから来たか（Referer）
 * @param userAgent ブラウザ・OS・端末の情報が入った文字列（User-Agent）
 * @param acceptLanguage 読める言語と、その優先度（Accept-Language）
 */
public record AccessInfo(String referrer, String userAgent, String acceptLanguage) {}
