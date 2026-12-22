package uz.teznasiya.credit.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.teznasiya.credit.model.CreditProfile;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CreditRepository extends JpaRepository<CreditProfile, UUID> {

    Optional<CreditProfile> findByUserId(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from credit_profiles c where c.user.id = :user_id")
    Optional<CreditProfile> findByUserIdForUpdate(@Param("user_id") UUID id);

}
