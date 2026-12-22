package uz.teznasiya.merchant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.teznasiya.merchant.model.Merchant;

import java.util.Optional;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {

    Optional<Merchant> findByInn(String inn);


    Optional<Merchant> findById(UUID uuid);

    @Query("select m from merchants m where m.owner.id = :id")
    Optional<Merchant> findByIdForUpdate(@Param("id") UUID id);

}
