package jar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record PovzetekStatistike(
        LocalDate od,
        @JsonProperty("do") LocalDate doDatuma,
        double skupaj,
        long steviloStroskov,
        double povprecjeNaDan) {
}
