
package com.financial.account;

import com.financial.account.entity.Account;
import com.financial.account.repository.AccountRepository;
import com.financial.account.service.AccountService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceApplicationTests {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createAccountSuccessfully() {

        when(accountRepository.existsByAccountNumber("ACC1003"))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account account = accountService.createAccount(
                "ACC1003",
                "Test User",
                new BigDecimal("1000.00")
        );

        assertEquals("ACC1003", account.getAccountNumber());
        assertEquals("Test User", account.getHolderName());
        assertEquals(0, new BigDecimal("1000.00")
                .compareTo(account.getBalance()));

        verify(accountRepository).save(any(Account.class));
    }
}
