package io.github.luckyqing.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 全局配置
 * <p>
 * 雪花算法生成的 Long 型 ID（如 2116527990901268481）超出 JS Number 的安全整数范围（2^53 - 1），
 * 前端解析时会丢失精度，因此统一将 Long 序列化为字符串。
 * 反序列化不受影响：前端传字符串或数字均可被 Jackson 转为 Long。
 * </p>
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longToStringCustomizer() {
        return builder -> builder
                .serializerByType(Long.class, ToStringSerializer.instance)
                .serializerByType(Long.TYPE, ToStringSerializer.instance);
    }
}
