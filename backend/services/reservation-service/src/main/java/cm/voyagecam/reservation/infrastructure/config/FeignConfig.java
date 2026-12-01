package cm.voyagecam.reservation.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(value = "voyagecam.feign.enabled", havingValue = "true", matchIfMissing = true)
@EnableFeignClients(basePackages = "cm.voyagecam.reservation.infrastructure.client")
public class FeignConfig {}
