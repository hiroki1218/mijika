package io.github.hiroki1218.mijika.util;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class RandomBase62Generator {

    // ランダムな文字列に使う候補
    private static final String BASE62_CHARS =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    // Randomだと予測される可能性があるため、SecureRandomを使用
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 受け取った長さのランダムな文字列を返す
     *
     * @param length 生成する文字列の長さ(指定する値は1以上のみ)
     * @return 引数で指定した長さ分のランダムな文字列(文字種：a~z, A~Z, 0~9)
     * @throws IllegalArgumentException 1未満の値の場合
     */
    public String generate(int length) {
        if (length < 1) {
            throw new IllegalArgumentException(
                "length は1以上にしてください　" + "受け取った値：" + length
            );
        }
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(BASE62_CHARS.length());
            builder.append(BASE62_CHARS.charAt(index));
        }
        return builder.toString();
    }
}
