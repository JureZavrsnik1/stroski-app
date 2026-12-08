package jar.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jar.model.Uporabnik;
import jar.service.UporabnikService;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

@Component
public class PrijavaInterceptor implements HandlerInterceptor {

    public static final String PRIJAVLJEN_UPORABNIK = "prijavljenUporabnik";

    private final UporabnikService uporabnikService;

    public PrijavaInterceptor(UporabnikService uporabnikService) {
        this.uporabnikService = uporabnikService;
    }

    @Override
    public boolean preHandle(HttpServletRequest zahteva, HttpServletResponse odgovor, Object handler)
            throws IOException {
        if (HttpMethod.OPTIONS.matches(zahteva.getMethod())) {
            return true;
        }
        Optional<Uporabnik> uporabnik = uporabnikService.poisciPoZetonu(zetonIzZahteve(zahteva));
        if (uporabnik.isEmpty()) {
            odgovor.setStatus(HttpStatus.UNAUTHORIZED.value());
            odgovor.setContentType("application/json;charset=UTF-8");
            odgovor.getWriter().write("{\"napaka\":\"Prijava je potrebna\"}");
            return false;
        }
        zahteva.setAttribute(PRIJAVLJEN_UPORABNIK, uporabnik.get());
        return true;
    }

    public static String zetonIzZahteve(HttpServletRequest zahteva) {
        String glava = zahteva.getHeader("Authorization");
        if (glava != null && glava.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
            return glava.substring("Bearer ".length()).trim();
        }
        return null;
    }
}
