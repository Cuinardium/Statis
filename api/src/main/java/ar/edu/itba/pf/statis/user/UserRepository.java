package ar.edu.itba.pf.statis.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findBySub(String sub);
    Optional<User> findByEmail(String email);

    // Add extra methods
}
