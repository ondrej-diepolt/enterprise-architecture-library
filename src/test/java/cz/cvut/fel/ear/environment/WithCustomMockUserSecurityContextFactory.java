package cz.cvut.fel.ear.environment;

import cz.cvut.fel.ear.model.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

public class WithCustomMockUserSecurityContextFactory implements WithSecurityContextFactory<WithCustomMockUser> {

    @Override
    public SecurityContext createSecurityContext(WithCustomMockUser annotation) {
        final User user = new User();
        user.setFirstName(annotation.firstName());
        user.setLastName(annotation.lastName());
        user.setUsername(annotation.username());
        user.setRole(annotation.role());
        user.setId(999);
        return Environment.setCurrentUser(user);
    }
}
