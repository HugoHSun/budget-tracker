package au.edu.sydney.uni.trackerbackend;

import au.edu.sydney.uni.trackerbackend.security.CorsProps;
import au.edu.sydney.uni.trackerbackend.security.JwtProps;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({ JwtProps.class, CorsProps.class })
public class BackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}
}
