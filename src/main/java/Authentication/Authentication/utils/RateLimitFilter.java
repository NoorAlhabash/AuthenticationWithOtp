package Authentication.Authentication.utils;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final Map<String, Integer> penalties = new ConcurrentHashMap<>();

    // Actions for the endpoints
    private enum Action {
        OTP_REQUEST,
        OTP_VERIFY
    }

    // Identify which action the request is
    private Action resolveAction(HttpServletRequest request) {
        String uri = request.getRequestURI();

        if (uri.contains("/otp/validateOtp")|| uri.contains("/otp/validateOtpWithoutToken")) {
            return Action.OTP_VERIFY;
        }
        return Action.OTP_REQUEST; // login + send OTP + forgot password
    }

    // Build key per user (IP + email)
    private String resolveKey(HttpServletRequest request) {
        return request.getRemoteAddr() + ":" + request.getParameter("email");
    }

    // Build bucket with progressive behavior based on penalty
    private Bucket resolveBucket(String key, Action action) {
        int penalty = penalties.getOrDefault(key, 0);

        int capacity;
        Duration refill;

        if (action == Action.OTP_REQUEST) {
            capacity = 5;
            refill = switch (penalty) {
                case 0 -> Duration.ofSeconds(30);
                case 1 -> Duration.ofMinutes(1);
                case 2 -> Duration.ofMinutes(3);
                default -> Duration.ofMinutes(10);
            };
        } else { // OTP_VERIFY
            capacity = 7;
            refill = switch (penalty) {
                case 0 -> Duration.ofSeconds(20);
                case 1 -> Duration.ofMinutes(1);
                case 2 -> Duration.ofMinutes(2);
                default -> Duration.ofMinutes(5);
            };
        }

        return buckets.computeIfAbsent(key, k ->
                Bucket.builder()
                        .addLimit(limit ->
                                limit.capacity(capacity)
                                        .refillGreedy(capacity, refill))
                        .build()
        );
    }

    // Only filter auth endpoints
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        Action action = resolveAction(request);
        String key = resolveKey(request);
        Bucket bucket = resolveBucket(key, action);

        if (bucket.tryConsume(1)) {
            // Success → reduce penalty (user is behaving well)
            penalties.computeIfPresent(key, (k, v) -> Math.max(0, v - 1));
            filterChain.doFilter(request, response);
        } else {
            // Failure → increase penalty (user is abusing)
            penalties.merge(key, 1, Integer::sum);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Too many requests, please slow down");
        }
    }
}
