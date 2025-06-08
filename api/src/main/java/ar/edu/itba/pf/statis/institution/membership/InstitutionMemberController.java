package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.institution.membership.dto.InstitutionMemberDto;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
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

    private final InstitutionMemberService institutionMemberService;

    public InstitutionMemberController(InstitutionMemberService institutionMemberService) {
        this.institutionMemberService = institutionMemberService;
    }

    @GetMapping
    public ResponseEntity<Slice<InstitutionMemberDto>> getMembers(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            Pageable pageable) {

        Slice<InstitutionMember> members = institutionMemberService.getMembers(institutionId, currentUserId, pageable);
        Slice<InstitutionMemberDto> memberDtos = members.map(InstitutionMemberDto::fromModel);

        return ResponseEntity.ok(memberDtos);
    }

    @GetMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> getMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId) {

        return institutionMemberService
                .getMember(institutionId, userId, currentUserId)
                .map(InstitutionMemberDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> updateMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId,
            @Valid UpdateInstitutionMemberRequest request) {

        InstitutionMember updatedMember = institutionMemberService.updateMember(
                institutionId, userId, request, currentUserId);
        return ResponseEntity.ok(InstitutionMemberDto.fromModel(updatedMember));
    }

    @DeleteMapping("/{userId:\\d+}")
    public ResponseEntity<Void> deleteMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId) {

        institutionMemberService.deleteMember(institutionId, userId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
