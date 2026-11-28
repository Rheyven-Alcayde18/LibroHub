package com.library.config;

import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
  @Override
  public void addInterceptors(InterceptorRegistry r) {
    r.addInterceptor(new LoginInterceptor()).addPathPatterns("/**");
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    // The location MUST end with "/". Path.toUri() only adds it when the folder already exists,
    // so create the folder first and guard the slash; otherwise uploaded covers 404 until a restart.
    java.nio.file.Path dir = Paths.get("uploads").toAbsolutePath().normalize();
    try { java.nio.file.Files.createDirectories(dir); } catch (java.io.IOException ignored) { }
    String uploadLocation = dir.toUri().toString();
    if (!uploadLocation.endsWith("/")) uploadLocation += "/";
    registry.addResourceHandler("/uploads/**").addResourceLocations(uploadLocation);
  }
}
