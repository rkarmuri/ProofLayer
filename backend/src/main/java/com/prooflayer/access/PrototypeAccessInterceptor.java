package com.prooflayer.access;

import com.prooflayer.shared.api.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PrototypeAccessInterceptor implements HandlerInterceptor {

    public static final String ACTOR_HEADER = "X-ProofLayer-Actor";
    public static final String SESSION_HEADER = "X-ProofLayer-Session-Id";

    private static final Pattern SESSION_PATH = Pattern.compile("^/api/v1/sessions/([^/]+)");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        String actor = request.getHeader(ACTOR_HEADER);
        if (actor != null && "CANDIDATE".equalsIgnoreCase(actor)) {
            if (path.contains("/report") || path.contains("/decision") || path.contains("/skill-map")
                    || path.contains("/review-queue") || path.contains("/triage")
                    || path.endsWith("/analyze") || "/api/v1/jobs".equals(path) && "POST".equals(request.getMethod())) {
                throw new ForbiddenException("Candidate cannot access recruiter-only data");
            }
        }

        Matcher sessionMatcher = SESSION_PATH.matcher(path);
        if (sessionMatcher.find()) {
            String sessionId = sessionMatcher.group(1);
            String claimed = request.getHeader(SESSION_HEADER);
            if (claimed != null && !claimed.isBlank() && !claimed.equals(sessionId)) {
                throw new ForbiddenException("Cannot access another session");
            }
        }
        return true;
    }
}
