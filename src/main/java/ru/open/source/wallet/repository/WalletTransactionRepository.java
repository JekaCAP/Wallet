package ru.open.source.wallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.open.source.wallet.entity.WalletTransaction;

/**
 * WalletTransactionRepository — репозиторий для работы с сущностью WalletTransaction.
 * <p>
 * Предоставляет стандартные CRUD операции для хранения и извлечения транзакций кошельков.
 * Используется Spring Data JPA для реализации.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
}