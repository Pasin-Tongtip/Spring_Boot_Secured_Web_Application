package ku.restaurant.listener;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.authorization.event.AuthorizationGrantedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.stream.Collectors;

@Component
public class AuthorizationEventListener {
    private static final Logger logger =
            LoggerFactory.getLogger(AuthorizationEventListener.class);

    @EventListener
    public void onAuthorizationGranted(AuthorizationGrantedEvent<?> event) {
        Authentication auth = event.getAuthentication() != null
                ? event.getAuthentication().get()
                : null;
        String username = auth != null ? auth.getName() : "anonymous";
        String roles = formatRoles(auth);
        String target = formatTarget(event.getObject());
        logger.info("Access granted for user [{}] with roles [{}] to {} at {}",
                username, roles, target, Instant.now());
    }

    @EventListener
    public void onAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        Authentication auth = event.getAuthentication() != null
                ? event.getAuthentication().get()
                : null;
        String username = auth != null ? auth.getName() : "anonymous";
        String roles = formatRoles(auth);
        String target = formatTarget(event.getObject());
        logger.warn("Access denied for user [{}] with roles [{}] to {} at {}",
                username, roles, target, Instant.now());
    }

    private String formatRoles(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return "";
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(", "));
    }

    private String formatTarget(Object target) {
        if (target instanceof HttpServletRequest request) {
            return request.getMethod() + " " + request.getRequestURI();
        }
        return String.valueOf(target);
    }
}
