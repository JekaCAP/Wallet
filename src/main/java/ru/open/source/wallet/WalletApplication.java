package ru.open.source.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * WalletApplication — точка входа в приложение Wallet.
 * <p>
 * Инициализирует контекст Spring Boot и запускает сервис для работы с кошельками и транзакциями.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@SpringBootApplication
public class WalletApplication {
    public static void main(String[] args) {
        SpringApplication.run(WalletApplication.class, args);
    }
}