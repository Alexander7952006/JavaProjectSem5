//Это собственный фильтр, который перехватывает HTTP-запросы к API.

package com.example.student.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j // @Slf4j - Lombok создаёт логгер log
@Component // @Component - Spring автоматически регистрирует класс как компонент
@Order(Ordered.HIGHEST_PRECEDENCE) // @Order(Ordered.HIGHEST_PRECEDENCE) - фильтр получает высокий приоритет
public class RequestLoggingFilter extends OncePerRequestFilter { // OncePerRequestFilter - фильтр выполняется один раз на запрос в рамках обработки запроса

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/"); // фильтр пропускает всё, что не начинается с /api/
        // /api/v1/auth/login - будет логироваться
        // /swagger-ui/index.html - не будет логироваться этим фильтром
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start; // вычисляем продолжительность запросаx
            int status = response.getStatus();
            String message = "{} {} -> {} ({} ms)";
            if (status >= 500) {
                log.error(message, request.getMethod(), request.getRequestURI(), status, duration);
            } else if (status >= 400) {
                log.warn(message, request.getMethod(), request.getRequestURI(), status, duration);
            } else {
                log.info(message, request.getMethod(), request.getRequestURI(), status, duration);
            }
        }
    }
}
