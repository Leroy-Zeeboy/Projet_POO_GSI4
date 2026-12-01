package cm.voyagecam.reservation.infrastructure.config;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "cm.voyagecam.reservation.infrastructure.client")
public class FeignConfig {}
