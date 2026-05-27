package net.proselyte.transactional.config;

import java.net.http.HttpClient;
import java.time.Duration;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class RestClientConfig {

    @Bean
    RestClient.Builder restClientBuilder(ObservationRegistry observationRegistry) {
        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .version(HttpClient.Version.HTTP_1_1)
            .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder()
            .requestFactory(requestFactory)
            .observationRegistry(observationRegistry);
    }

    @Bean
    RestClient paymentRestClient(RestClient.Builder builder,
            @Value("${demo.payment.base-url}") String paymentBaseUrl) {
        return builder.baseUrl(paymentBaseUrl).build();
    }
}
