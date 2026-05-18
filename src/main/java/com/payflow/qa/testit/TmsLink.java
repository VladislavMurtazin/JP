package com.payflow.qa.testit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Links test to TestIT work item. Rendered in Allure via {@link TestItExtension} as TMS link.
 *
 * <p>Example: {@code @TmsLink("TC-RP-101")}
 */
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@Repeatable(TmsLinks.class)
public @interface TmsLink {
  String value();

  String name() default "";
}
