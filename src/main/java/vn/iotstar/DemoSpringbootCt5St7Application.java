package vn.iotstar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

@SpringBootApplication
public class DemoSpringbootCt5St7Application {

	public static void main(String[] args) {
		SpringApplication.run(DemoSpringbootCt5St7Application.class, args);
		
	}
	
	@Bean
	 public InternalResourceViewResolver viewResolver() {


	 InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();


	 viewResolver.setViewClass(JstlView.class);


	 viewResolver.setPrefix("/WEB-INF/views/");


	 viewResolver.setSuffix(".html");


	 return viewResolver;


	 }


}
