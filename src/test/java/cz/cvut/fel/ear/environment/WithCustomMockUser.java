package cz.cvut.fel.ear.environment;

import cz.cvut.fel.ear.model.Role;
import org.springframework.security.test.context.support.WithSecurityContext;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithCustomMockUserSecurityContextFactory.class)
public @interface WithCustomMockUser {

    String firstName() default "user";

    String lastName() default  "user";

    String username() default "user";

    Role role() default Role.ROLE_MEMBER;
}