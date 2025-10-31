package ru.open.source.wallet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.open.source.wallet.dto.WalletRequest;
import ru.open.source.wallet.dto.WalletResponse;
import ru.open.source.wallet.dto.enums.OperationType;
import ru.open.source.wallet.exception.exceptions.BusinessException;
import ru.open.source.wallet.service.WalletService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WalletController.class)
@DisplayName("Unit-тесты WalletController")
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WalletService walletService;

    private UUID existingWalletId;

    @BeforeEach
    void setUp() {
        existingWalletId = UUID.randomUUID();
    }

    @Test
    @DisplayName("POST /wallet — кошелёк не существует")
    void walletNotFound() throws Exception {
        WalletRequest request = new WalletRequest(existingWalletId, OperationType.DEPOSIT, BigDecimal.valueOf(100));

        Mockito.when(walletService.processOperation(any()))
                .thenThrow(new BusinessException("Wallet not found"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Wallet not found"));
    }

    @Test
    @DisplayName("POST /wallet — некорректный JSON")
    void invalidJson() throws Exception {
        String invalidJson = "{ \"walletId\": \"not-uuid\", \"operationType\": \"DEPOSIT\" }";

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    @DisplayName("POST /api/v1/wallet — депозит увеличивает баланс")
    void depositEndpoint() throws Exception {
        WalletRequest request = new WalletRequest(existingWalletId, OperationType.DEPOSIT, BigDecimal.valueOf(100));
        WalletResponse response = new WalletResponse(existingWalletId, BigDecimal.valueOf(1100));

        Mockito.when(walletService.processOperation(any(WalletRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(existingWalletId.toString()))
                .andExpect(jsonPath("$.balance").value(1100));
    }

    @Test
    @DisplayName("POST /api/v1/wallet — снятие уменьшает баланс")
    void withdrawEndpoint() throws Exception {
        WalletRequest request = new WalletRequest(existingWalletId, OperationType.WITHDRAW, BigDecimal.valueOf(500));
        WalletResponse response = new WalletResponse(existingWalletId, BigDecimal.valueOf(500));

        Mockito.when(walletService.processOperation(any(WalletRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(existingWalletId.toString()))
                .andExpect(jsonPath("$.balance").value(500));
    }

    @Test
    @DisplayName("GET /api/v1/wallets/{id} — получение баланса")
    void getBalanceEndpoint() throws Exception {
        WalletResponse response = new WalletResponse(existingWalletId, BigDecimal.valueOf(1000));
        Mockito.when(walletService.getBalance(existingWalletId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/wallets/{walletId}", existingWalletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(existingWalletId.toString()))
                .andExpect(jsonPath("$.balance").value(1000));
    }
}