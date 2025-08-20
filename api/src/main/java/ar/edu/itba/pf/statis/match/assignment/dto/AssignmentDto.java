package ar.edu.itba.pf.statis.match.assignment.dto;

import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentDto {

    private Long matchId;
    private Long userId;
    private String userName;
    private String userEmail;
    private AssignmentStatus status;

    public static AssignmentDto fromEntity(Assignment assignment) {
        AssignmentDto dto = new AssignmentDto();
        dto.setMatchId(assignment.getMatch().getId());
        dto.setUserId(assignment.getUser().getId());
        dto.setUserName(assignment.getUser().getName());
        dto.setUserEmail(assignment.getUser().getEmail());
        dto.setStatus(assignment.getStatus());
        return dto;
    }
}