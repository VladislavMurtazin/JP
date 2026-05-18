package com.payflow.qa.extension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.payflow.qa.extension.TestDataExtension.TestDataResource;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Injects test data from YAML/JSON files declared via @TestDataResource. */
public class TestDataExtension implements ParameterResolver {

  private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
  private static final ObjectMapper JSON = new ObjectMapper();

  @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
  @java.lang.annotation.Target({java.lang.annotation.ElementType.PARAMETER, java.lang.annotation.ElementType.FIELD})
  public @interface TestDataResource {
    String value();
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
    return parameterContext.isAnnotated(TestDataResource.class)
        || parameterContext.getParameter().isAnnotationPresent(TestDataResource.class);
  }

  @Override
  public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
    TestDataResource annotation = parameterContext.findAnnotation(TestDataResource.class).orElseThrow();
    Parameter parameter = parameterContext.getParameter();
    return loadResource(annotation.value(), parameter.getType());
  }

  public static <T> T loadResource(String path, Class<T> type) {
    try (InputStream in = TestDataExtension.class.getClassLoader().getResourceAsStream(path)) {
      if (in == null) {
        throw new IllegalArgumentException("Test data not found: " + path);
      }
      if (path.endsWith(".yml") || path.endsWith(".yaml")) {
        return YAML.readValue(in, type);
      }
      return JSON.readValue(in, type);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load test data: " + path, e);
    }
  }

  public static void injectFields(Object testInstance) {
    for (Field field : testInstance.getClass().getDeclaredFields()) {
      if (!field.isAnnotationPresent(TestDataResource.class)) {
        continue;
      }
      TestDataResource annotation = field.getAnnotation(TestDataResource.class);
      field.setAccessible(true);
      try {
        field.set(testInstance, loadResource(annotation.value(), field.getType()));
      } catch (IllegalAccessException e) {
        throw new IllegalStateException("Cannot inject field: " + field.getName(), e);
      }
    }
  }
}
