package Authentication.Authentication.repository;

import Authentication.Authentication.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp,Long> {

    Optional<Otp> findTopByUserIdOrderByIdDesc(Long userId);

    /*
    Otp -> read about optional
    @Query (user id + diff(existing otp expiration date and now))
    Optional<Otp> findByUserIdAndNotExpired(Long userId);
     */
}
