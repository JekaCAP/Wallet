package ru.open.source.wallet.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.open.source.wallet.entity.Wallet;
import ru.open.source.wallet.exception.exceptions.EntityNotFoundException;

import java.util.Optional;
import java.util.UUID;

/**
 * WalletRepository — репозиторий для работы с сущностью Wallet.
 * <p>
 * Предоставляет методы для поиска, блокировки на запись (pessimistic lock)
 * и удобные методы с выбросом {@link ru.open.source.wallet.exception.exceptions.EntityNotFoundException}
 * при отсутствии кошелька.
 * </p>
 * <p>
 * Используется Spring Data JPA для базовых CRUD операций.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.id = :id")
    Optional<Wallet> findByIdForUpdate(@Param("id") UUID id);

    default Wallet getOrThrow(UUID walletId) {
        return findById(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found"));
    }

    default Wallet findByIdForUpdateOrThrow(UUID walletId) {
        return findByIdForUpdate(walletId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Wallet not found: " + walletId));
    }
}