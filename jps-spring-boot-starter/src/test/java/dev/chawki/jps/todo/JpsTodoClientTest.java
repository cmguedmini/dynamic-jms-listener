package dev.chawki.jps.todo;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.web.client.RestClientAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import dev.chawki.jps.JsonPlaceholderServiceConfiguration;
import dev.chawki.jps.JsonPlaceholderServiceProperties;

public class JpsTodoClientTest {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner().withConfiguration(
			AutoConfigurations.of(JsonPlaceholderServiceConfiguration.class, RestClientAutoConfiguration.class));

	@Test
	void shouldContainTodoRestClientBean() {
		contextRunner.run(context -> {
			assertTrue(context.containsBean("jsonPlaceHolderRestClient"));
			assertTrue(context.containsBean("jpsTodoClient"));
		});
	}

	@Test
	void shouldContainDefaultBaseUrl() {
		contextRunner.run(context -> {
			assertThat(context).hasSingleBean(JsonPlaceholderServiceProperties.class);
			assertThat(context.getBean(JsonPlaceholderServiceProperties.class).baseUrl())
					.isEqualTo("https://jsonplaceholder.typicode.com");
		});
	}
	
	@Test
	void shouldSetCustomBaseUrl() {
		contextRunner
		.withPropertyValues("json-placeholder-service.baseUrl=http://localhost:3000")
		.run(context -> {
			assertThat(context).hasSingleBean(JsonPlaceholderServiceProperties.class);
			assertThat(context.getBean(JsonPlaceholderServiceProperties.class).baseUrl())
					.isEqualTo("http://localhost:3000");
		});
	}
}
