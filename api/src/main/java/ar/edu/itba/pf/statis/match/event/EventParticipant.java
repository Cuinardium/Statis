package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantSide;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "event_participants", uniqueConstraints = {
        // Enforce one row per role per event
        @UniqueConstraint(columnNames = { "event_id", "role" })
})
@Getter
@Setter
@NoArgsConstructor
public class EventParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantSide side;

    // OURS -> reference User
    @ManyToOne(fetch = FetchType.LAZY)
    private User user; // nullable

    // OPPONENT -> keep only jersey number
    @Column
    private Integer opponentShirtNumber; // nullable

    public EventParticipant(ParticipantRole role, User user) {
        this.role = role;
        this.side = ParticipantSide.OURS;
        this.user = user;
    }

    public EventParticipant(ParticipantRole role, int shirtNumber) {
        this.role = role;
        this.side = ParticipantSide.OPPONENT;
        this.opponentShirtNumber = shirtNumber;
    }
}
