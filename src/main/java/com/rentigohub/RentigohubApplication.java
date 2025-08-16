package com.rentigohub;

import com.rentigohub.authentication.repord.RSAAccessTokenRecord;
import com.rentigohub.authentication.repord.RefreshTokenRecord;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableConfigurationProperties({RefreshTokenRecord.class, RSAAccessTokenRecord.class})
@SpringBootApplication
@EnableAsync
@EnableJpaRepositories(basePackages = "com.rentigohub")
@ComponentScan(basePackages = "com.rentigohub")
public class RentigohubApplication {

	public static void main(String[] args) {
		SpringApplication.run(RentigohubApplication.class, args);
	}

}
