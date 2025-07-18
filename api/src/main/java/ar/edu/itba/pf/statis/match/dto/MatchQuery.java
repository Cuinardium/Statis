package ar.edu.itba.pf.statis.match.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * MatchQuery
 * Used for filtering matches in queries (e.g., by date).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchQuery {
    /**
     * Filter matches by date (YYYY-MM-DD)
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;
}
