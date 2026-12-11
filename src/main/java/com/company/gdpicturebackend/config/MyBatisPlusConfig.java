package com.company.gdpicturebackend.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.company.gdpicturebackend.mapper")
public class MyBatisPlusConfig {

    /**
     * 实体字段和表列都是驼峰（userAccount / isDelete），必须关掉驼峰转下划线。
     * yml 里的 map-underscore-to-camel-case 在本版本（3.5.9）绑不进去，运行时仍然是 true，
     * 不关掉就会拼出 user_account、is_delete 这些表里不存在的列，所有查询报 Unknown column。
     *
     * @return {@link ConfigurationCustomizer}
     */
    @Bean
    public ConfigurationCustomizer mapUnderscoreToCamelCaseCustomizer() {
        return configuration -> configuration.setMapUnderscoreToCamelCase(false);
    }

    /**
     * 拦截器配置
     *
     * @return {@link MybatisPlusInterceptor}
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
