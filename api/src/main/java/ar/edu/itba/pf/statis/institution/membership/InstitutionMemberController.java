package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.institution.membership.dto.InstitutionMemberDto;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** InstitutionMemberController */
@RestController
@RequestMapping("/institutions/{institutionId:\\d+}/members")
public class InstitutionMemberController {

    private final UserService userService;
    private final InstitutionMemberService institutionMemberService;

    public InstitutionMemberController(
            UserService userService, InstitutionMemberService institutionMemberService) {
        this.userService = userService;
        this.institutionMemberService = institutionMemberService;
    }

    @GetMapping
    public ResponseEntity<Slice<InstitutionMemberDto>> getMembers(
            @AuthenticationPrincipal Jwt jwt, @PathVariable long institutionId, Pageable pageable) {
        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        Slice<InstitutionMember> members = institutionMemberService.getMembers(institutionId, user.getId(), pageable);
        Slice<InstitutionMemberDto> memberDtos = members.map(InstitutionMemberDto::fromModel);

        return ResponseEntity.ok(memberDtos);
    }

    @GetMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> getMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long institutionId,
            @PathVariable long userId) {
        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        return institutionMemberService
                .getMember(institutionId, userId, user.getId())
                .map(InstitutionMemberDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> updateMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long institutionId,
            @PathVariable long userId,
            @Valid UpdateInstitutionMemberRequest request) {
        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        InstitutionMember updatedMember = institutionMemberService.updateMember(institutionId, userId, request,
                user.getId());
        return ResponseEntity.ok(InstitutionMemberDto.fromModel(updatedMember));
    }

    @DeleteMapping("/{userId:\\d+}")
    public ResponseEntity<Void> deleteMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long institutionId,
            @PathVariable long userId) {
        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        institutionMemberService.deleteMember(institutionId, userId, user.getId());
        return ResponseEntity.noContent().build();
    }
}
