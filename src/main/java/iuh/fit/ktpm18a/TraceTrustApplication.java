package iuh.fit.ktpm18a;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TraceTrustApplication {

	public static void main(String[] args) {
		String userDir = System.getProperty("user.dir");
		String dotenvDir = userDir.endsWith("tracetrust-service") ? "." : "./tracetrust-service";

		Dotenv dotenv = Dotenv.configure()
				.directory(dotenvDir)
				.ignoreIfMissing()
				.load();
		
		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

		SpringApplication.run(TraceTrustApplication.class, args);
	}




}
