package ar.edu.itba.pf.statis.testsupport;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionRepository;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchRepository;
import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.EventParticipant;
import ar.edu.itba.pf.statis.match.event.EventRepository;
import ar.edu.itba.pf.statis.match.event.enums.*;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamRepository;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamMemberId;
import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@TestConfiguration
public class ScenarioDataLoader {

    @Autowired private InstitutionRepository institutionRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private TeamMemberRepository teamMemberRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private EventRepository eventRepository;

    public static class ExpectedStats {
        public final int matchesPlayed;
        public final int shots;
        public final int goals;
        public final int saves;
        public final int goalsAllowed;
        public ExpectedStats(int matchesPlayed, int shots, int goals, int saves, int goalsAllowed) {
            this.matchesPlayed = matchesPlayed;
            this.shots = shots;
            this.goals = goals;
            this.saves = saves;
            this.goalsAllowed = goalsAllowed;
        }
    }

    // Map: user sub (e.g. "sub-0") -> expected stats
    public static final Map<String, ExpectedStats> EXPECTED_STATS = new HashMap<>();

    @PostConstruct
    public void loadScenario() {
        // Institution
        Institution institution = new Institution();
        institution.setName("Handball Academy");
        institution = institutionRepository.save(institution);

        // Team
        Team team = new Team();
        team.setName("Handball Titans");
        team.setInstitution(institution);
        team = teamRepository.save(team);

        // Users
        List<User> users = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String name = (i < 2) ? "Goalkeeper " + (i + 1) : "Player " + (i - 1);
            String email = name.toLowerCase().replace(" ", "") + "@team.com";
            LocalDate birthDate = LocalDate.of(2000, 1, i + 1);
            User user = new User("sub-" + i, name, email, birthDate);
            user = userRepository.save(user);
            users.add(user);
        }

        // Team members
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            TeamMember member = new TeamMember();
            TeamMemberId id = new TeamMemberId();
            id.setTeamId(team.getId());
            id.setUserId(user.getId());
            member.setId(id);
            member.setTeam(team);
            member.setUser(user);
            member.setShirtNumber(10 + i);
            member.setTeamRole(i < 2 ? TeamRole.GOALKEEPER : TeamRole.PLAYER);
            teamMemberRepository.save(member);
        }

        // Matches
        List<Match> matches = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Match match = new Match();
            match.setOpponent("Opponent " + i);
            match.setDatetime(LocalDateTime.now().minusDays(5 - i));
            match.setLocation("Stadium " + i);
            match.setTeam(team);
            match = matchRepository.save(match);
            matches.add(match);
        }

        // Stats counters for each user
        Map<String, Integer> shots = new HashMap<>();
        Map<String, Integer> goals = new HashMap<>();
        Map<String, Integer> saves = new HashMap<>();
        Map<String, Integer> goalsAllowed = new HashMap<>();
        for (User user : users) {
            shots.put(user.getSub(), 0);
            goals.put(user.getSub(), 0);
            saves.put(user.getSub(), 0);
            goalsAllowed.put(user.getSub(), 0);
        }

        // Events
        for (Match match : matches) {
            // 10 SHOT events (our team)
            for (int s = 0; s < 10; s++) {
                Event shot = new Event();
                shot.setMatch(match);
                shot.setKind(EventKind.SHOT);
                shot.setClockSeconds(60 * s);
                if (s % 3 == 0) {
                    shot.setShotResult(ShotResult.TOP_LEFT);
                    shot.setShotZone(Zone.LEFT);
                } else if (s % 3 == 1) {
                    shot.setShotResult(ShotResult.CENTER);
                    shot.setShotZone(Zone.CENTER);
                } else {
                    shot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    shot.setShotZone(Zone.RIGHT);
                }
                shot.setShotConverted(s % 2 == 0); // even: goal, odd: miss
                shot.setParticipants(new HashSet<>());
                // Shooter
                User shooter = users.get(2 + (s % 8));
                EventParticipant shooterPart = new EventParticipant();
                shooterPart.setEvent(shot);
                shooterPart.setRole(ParticipantRole.PRIMARY);
                shooterPart.setSide(Side.OURS);
                shooterPart.setUser(shooter);
                shot.getParticipants().add(shooterPart);
                shots.put(shooter.getSub(), shots.get(shooter.getSub()) + 1);
                if (s % 2 == 0) {
                    goals.put(shooter.getSub(), goals.get(shooter.getSub()) + 1);
                }
                // Keeper (opponent, not tracked)
                EventParticipant keeperPart = new EventParticipant();
                keeperPart.setEvent(shot);
                keeperPart.setRole(ParticipantRole.SECONDARY);
                keeperPart.setSide(Side.OPPONENT);
                keeperPart.setOpponentShirtNumber(1 + (s % 2));
                shot.getParticipants().add(keeperPart);
                eventRepository.save(shot);
            }
            // 10 ENEMY SHOT events
            for (int e = 0; e < 10; e++) {
                Event enemyShot = new Event();
                enemyShot.setMatch(match);
                enemyShot.setKind(EventKind.SHOT);
                enemyShot.setClockSeconds(600 + 60 * e);
                if (e % 3 == 0) {
                    enemyShot.setShotResult(ShotResult.TOP_LEFT);
                    enemyShot.setShotZone(Zone.LEFT);
                } else if (e % 3 == 1) {
                    enemyShot.setShotResult(ShotResult.CENTER);
                    enemyShot.setShotZone(Zone.CENTER);
                } else {
                    enemyShot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    enemyShot.setShotZone(Zone.RIGHT);
                }
                enemyShot.setShotConverted(e % 2 == 1); // odd: goal, even: save
                enemyShot.setParticipants(new HashSet<>());
                // Enemy shooter (not tracked)
                EventParticipant enemyShooter = new EventParticipant();
                enemyShooter.setEvent(enemyShot);
                enemyShooter.setRole(ParticipantRole.PRIMARY);
                enemyShooter.setSide(Side.OPPONENT);
                enemyShooter.setOpponentShirtNumber(20 + e);
                enemyShot.getParticipants().add(enemyShooter);
                // Our GK
                User gk = users.get(e % 2);
                EventParticipant ourKeeper = new EventParticipant();
                ourKeeper.setEvent(enemyShot);
                ourKeeper.setRole(ParticipantRole.SECONDARY);
                ourKeeper.setSide(Side.OURS);
                ourKeeper.setUser(gk);
                enemyShot.getParticipants().add(ourKeeper);
                if (e % 2 == 0) {
                    saves.put(gk.getSub(), saves.get(gk.getSub()) + 1);
                } else {
                    goalsAllowed.put(gk.getSub(), goalsAllowed.get(gk.getSub()) + 1);
                }
                eventRepository.save(enemyShot);
            }
            // FOUL events (one technical, one walking)
            Event foul1 = new Event();
            foul1.setMatch(match);
            foul1.setKind(EventKind.FOUL);
            foul1.setClockSeconds(700);
            foul1.setFoulType(FoulType.FOUL);
            foul1.setParticipants(new HashSet<>());
            User offender1 = users.get(3);
            EventParticipant offenderPart1 = new EventParticipant();
            offenderPart1.setEvent(foul1);
            offenderPart1.setRole(ParticipantRole.PRIMARY);
            offenderPart1.setSide(Side.OURS);
            offenderPart1.setUser(offender1);
            foul1.getParticipants().add(offenderPart1);
            EventParticipant victimPart1 = new EventParticipant();
            victimPart1.setEvent(foul1);
            victimPart1.setRole(ParticipantRole.SECONDARY);
            victimPart1.setSide(Side.OPPONENT);
            victimPart1.setOpponentShirtNumber(5);
            foul1.getParticipants().add(victimPart1);
            eventRepository.save(foul1);
            Event foul2 = new Event();
            foul2.setMatch(match);
            foul2.setKind(EventKind.FOUL);
            foul2.setClockSeconds(1200);
            foul2.setFoulType(FoulType.WALKING);
            foul2.setParticipants(new HashSet<>());
            User walker = users.get(4);
            EventParticipant walkerPart = new EventParticipant();
            walkerPart.setEvent(foul2);
            walkerPart.setRole(ParticipantRole.PRIMARY);
            walkerPart.setSide(Side.OURS);
            walkerPart.setUser(walker);
            foul2.getParticipants().add(walkerPart);
            eventRepository.save(foul2);
            // TURNOVER events
            Event turnover1 = new Event();
            turnover1.setMatch(match);
            turnover1.setKind(EventKind.TURNOVER);
            turnover1.setClockSeconds(1500);
            turnover1.setTurnoverReason(TurnoverReason.BAD_PASS);
            turnover1.setParticipants(new HashSet<>());
            User turner1 = users.get(5);
            EventParticipant turnerPart1 = new EventParticipant();
            turnerPart1.setEvent(turnover1);
            turnerPart1.setRole(ParticipantRole.PRIMARY);
            turnerPart1.setSide(Side.OURS);
            turnerPart1.setUser(turner1);
            turnover1.getParticipants().add(turnerPart1);
            eventRepository.save(turnover1);
            Event turnover2 = new Event();
            turnover2.setMatch(match);
            turnover2.setKind(EventKind.TURNOVER);
            turnover2.setClockSeconds(1800);
            turnover2.setTurnoverReason(TurnoverReason.BAD_CONTROL);
            turnover2.setParticipants(new HashSet<>());
            User turner2 = users.get(6);
            EventParticipant turnerPart2 = new EventParticipant();
            turnerPart2.setEvent(turnover2);
            turnerPart2.setRole(ParticipantRole.PRIMARY);
            turnerPart2.setSide(Side.OURS);
            turnerPart2.setUser(turner2);
            turnover2.getParticipants().add(turnerPart2);
            eventRepository.save(turnover2);
            // SANCTION event (penalty)
            Event sanction = new Event();
            sanction.setMatch(match);
            sanction.setKind(EventKind.SANCTION);
            sanction.setClockSeconds(2000);
            sanction.setSanction(Sanction.TWO_MIN);
            sanction.setParticipants(new HashSet<>());
            User sanctioned = users.get(7);
            EventParticipant sanctionedPart = new EventParticipant();
            sanctionedPart.setEvent(sanction);
            sanctionedPart.setRole(ParticipantRole.PRIMARY);
            sanctionedPart.setSide(Side.OURS);
            sanctionedPart.setUser(sanctioned);
            sanction.getParticipants().add(sanctionedPart);
            eventRepository.save(sanction);
        }
        // Fill expected stats for each user
        for (int i = 0; i < users.size(); i++) {
            String sub = users.get(i).getSub();
            int shotsVal = shots.get(sub);
            int goalsVal = goals.get(sub);
            int savesVal = saves.get(sub);
            int goalsAllowedVal = goalsAllowed.get(sub);
            EXPECTED_STATS.put(sub, new ExpectedStats(5, shotsVal, goalsVal, savesVal, goalsAllowedVal));
        }
    }
}
