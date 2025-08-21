package ar.edu.itba.pf.statis.match.assignment.dto;

import ar.edu.itba.pf.statis.match.assignment.Assignment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentResponseDto {

    private Long matchId;
    private Long userId;
    private String message;

    public static AssignmentResponseDto fromEntity(Assignment assignment, String message) {
        AssignmentResponseDto dto = new AssignmentResponseDto();
        dto.setMatchId(assignment.getMatch().getId());
        dto.setUserId(assignment.getUser().getId());
        dto.setMessage(message);
        return dto;
    }
}