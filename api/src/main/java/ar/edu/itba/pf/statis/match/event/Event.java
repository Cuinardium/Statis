package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.event.enums.EventKind;
import ar.edu.itba.pf.statis.match.event.enums.FoulType;
import ar.edu.itba.pf.statis.match.event.enums.Sanction;
import ar.edu.itba.pf.statis.match.event.enums.ShotResult;
import ar.edu.itba.pf.statis.match.event.enums.Side;
import ar.edu.itba.pf.statis.match.event.enums.TurnoverReason;
import ar.edu.itba.pf.statis.match.event.enums.Zone;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@NamedEntityGraph(
        name = "Event.withParticipants",
        attributeNodes = @NamedAttributeNode(value = "participants", subgraph = "participantsGraph"),
        subgraphs = @NamedSubgraph(
                name = "participantsGraph",
                attributeNodes = @NamedAttributeNode("user")
        )
)
@Table(name = "match_events")
@Getter
@Setter
@NoArgsConstructor
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventKind kind;

    @Column(nullable = false)
    private Integer clockSeconds;

    @Enumerated(EnumType.STRING)
    private ShotResult shotResult;

    @Enumerated(EnumType.STRING)
    private Zone shotZone;

    @Column
    private Boolean shotConverted;

    @Column
    private Boolean actionSuccessful;

    @Enumerated(EnumType.STRING)
    private Sanction sanction;

    @Enumerated(EnumType.STRING)
    private FoulType foulType;

    @Enumerated(EnumType.STRING)
    private TurnoverReason turnoverReason;

    @Enumerated(EnumType.STRING)
    private Side side;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EventParticipant> participants = new HashSet<>();
}
