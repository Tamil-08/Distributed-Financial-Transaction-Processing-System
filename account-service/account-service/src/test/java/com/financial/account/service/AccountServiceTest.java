
package com.financial.account.service;

import java.util.Optional;
import java.math.BigDecimal;

import com.financial.account.entity.Account;
import com.financial.account.repository.AccountRepository;
import com.financial.account.exception.DuplicateAccountException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccountSuccessfully() {

        when(accountRepository.existsByAccountNumber("ACC2001"))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account account = accountService.createAccount(
                "ACC2001",
                "Test User",
                new BigDecimal("5000.00")
        );

        assertNotNull(account);
        assertEquals("ACC2001", account.getAccountNumber());
        assertEquals("Test User", account.getHolderName());
        assertEquals(0, new BigDecimal("5000.00")
                .compareTo(account.getBalance()));
        assertEquals("ACTIVE", account.getStatus());

        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void shouldRejectNegativeBalance() {

        assertThrows(IllegalArgumentException.class, () ->
                accountService.createAccount(
                        "ACC2002",
                        "Test User",
                        new BigDecimal("-500.00")
                )
        );

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldRejectDuplicateAccountNumber() {

        when(accountRepository.existsByAccountNumber("ACC2001"))
                .thenReturn(true);

        assertThrows(DuplicateAccountException.class, () ->
                accountService.createAccount(
                        "ACC2001",
                        "Duplicate User",
                        new BigDecimal("1000.00")
                )
        );

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldRetrieveAccountSuccessfully() {

        Account account = new Account();
        account.setAccountNumber("ACC2001");
        account.setHolderName("Test User");
        account.setBalance(new BigDecimal("5000.00"));
        account.setStatus("ACTIVE");

        when(accountRepository.findByAccountNumber("ACC2001"))
                .thenReturn(Optional.of(account));

        Account result = accountService.getAccount("ACC2001");

        assertNotNull(result);
        assertEquals("ACC2001", result.getAccountNumber());
        assertEquals("Test User", result.getHolderName());

        verify(accountRepository).findByAccountNumber("ACC2001");
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {

        when(accountRepository.findByAccountNumber("ACC9999"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                accountService.getAccount("ACC9999")
        );

        verify(accountRepository).findByAccountNumber("ACC9999");
    }
}
