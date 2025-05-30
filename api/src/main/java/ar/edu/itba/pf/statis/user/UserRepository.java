package ar.edu.itba.pf.statis.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    // No extra methods needed for now
}
