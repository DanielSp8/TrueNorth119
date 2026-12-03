package com.truenorth119.api.scripture.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ScriptureApiConfig {

    @Bean
    public RestClient scriptureRestClient(
            RestClient.Builder builder,
            @Value("${scripture.api.base-url}") String baseUrl,
            @Value("${scripture.api.connect-timeout}") Duration connectTimeout,
            @Value("${scripture.api.read-timeout}") Duration readTimeout) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }
}