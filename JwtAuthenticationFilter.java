package security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (ExpiredJwtException ex) {
                logger.error("JWT token is expired: " + ex.getMessage());
                // Lưu ngoại lệ vào request context để CustomAuthenticationEntryPoint xử lý
                request.setAttribute("exception", ex);
            } catch (SignatureException ex) {
                logger.error("Invalid JWT signature: " + ex.getMessage());
                request.setAttribute("exception", ex);
            } catch (MalformedJwtException ex) {
                logger.error("Invalid JWT token format: " + ex.getMessage());
                request.setAttribute("exception", ex);
            } catch (UnsupportedJwtException ex) {
                logger.error("JWT token is unsupported: " + ex.getMessage());
                request.setAttribute("exception", ex);
            } catch (IllegalArgumentException ex) {
                logger.error("JWT claims string is empty: " + ex.getMessage());
                request.setAttribute("exception", ex);
            }
        }

        // LUÔN LUÔN gọi doFilter để request tiếp tục đi qua Filter Chain
        // Luồng chạy sẽ chuyển tới CustomAuthenticationEntryPoint thay vì làm sập ứng dụng (lỗi 500)
        filterChain.doFilter(request, response);
    }
}
