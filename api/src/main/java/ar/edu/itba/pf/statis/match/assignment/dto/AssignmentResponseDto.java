package ar.edu.itba.pf.statis.match.assignment.dto;

import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentResponseDto {

    private Long matchId;
    private Long userId;
    private String userName;
    private String userEmail;
    private AssignmentStatus status;
    private String message;

    public static AssignmentResponseDto fromEntity(Assignment assignment, String message) {
        AssignmentResponseDto dto = new AssignmentResponseDto();
        dto.setMatchId(assignment.getMatch().getId());
        dto.setUserId(assignment.getUser().getId());
        dto.setUserName(assignment.getUser().getName());
        dto.setUserEmail(assignment.getUser().getEmail());
        dto.setStatus(assignment.getStatus());
        dto.setMessage(message);
        return dto;
    }
}