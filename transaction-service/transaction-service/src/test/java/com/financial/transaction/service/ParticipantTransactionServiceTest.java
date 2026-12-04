
package com.financial.transaction.service;

import com.financial.transaction.dto.PrepareRequest;
import com.financial.transaction.entity.Account;
import com.financial.transaction.entity.PreparedTransaction;
import com.financial.transaction.repository.AccountRepository;
import com.financial.transaction.repository.PreparedTransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipantTransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PreparedTransactionRepository preparedRepository;

    @InjectMocks
    private ParticipantTransactionService service;

    private Account sender;
    private Account receiver;

    @BeforeEach
    void setUp() {
        sender = new Account();
        sender.setBalance(new BigDecimal("5000.00"));
        sender.setReservedBalance(BigDecimal.ZERO);

        receiver = new Account();
        receiver.setBalance(new BigDecimal("2500.00"));
        receiver.setReservedBalance(BigDecimal.ZERO);
    }

    private PrepareRequest validRequest() {
        return new PrepareRequest(
                "TXN-TEST-001",
                "ACC1001",
                "ACC1002",
                new BigDecimal("500.00")
        );
    }

    // 1. Reject invalid request
    @Test
    void shouldRejectInvalidPrepareRequest() {
        assertEquals("NO", service.prepare(null));

        verifyNoInteractions(accountRepository);
        verifyNoInteractions(preparedRepository);
    }

    // 2. Reject transfer to same account
    @Test
    void shouldRejectSameAccountTransfer() {
        PrepareRequest request = new PrepareRequest(
                "TXN-TEST-002",
                "ACC1001",
                "ACC1001",
                new BigDecimal("100.00")
        );

        assertEquals("NO", service.prepare(request));

        verifyNoInteractions(accountRepository);
    }

    // 3. Reject insufficient balance
    @Test
    void shouldRejectInsufficientBalance() {
        sender.setBalance(new BigDecimal("100.00"));

        when(preparedRepository.findByTransactionReference(
                "TXN-TEST-001")).thenReturn(Optional.empty());

        when(accountRepository.findByAccountNumberForUpdate("ACC1001"))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findByAccountNumberForUpdate("ACC1002"))
                .thenReturn(Optional.of(receiver));

        assertEquals("NO", service.prepare(validRequest()));

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(sender.getReservedBalance())
        );

        verify(preparedRepository, never()).save(any());
    }

    // 4. Successfully prepare transaction
    @Test
    void shouldPrepareTransactionSuccessfully() {
        when(preparedRepository.findByTransactionReference(
                "TXN-TEST-001")).thenReturn(Optional.empty());

        when(accountRepository.findByAccountNumberForUpdate("ACC1001"))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findByAccountNumberForUpdate("ACC1002"))
                .thenReturn(Optional.of(receiver));

        assertEquals("YES", service.prepare(validRequest()));

        assertEquals(
                new BigDecimal("500.00"),
                sender.getReservedBalance()
        );

        verify(accountRepository).save(sender);
        verify(preparedRepository).save(any(PreparedTransaction.class));
    }

    // 5. Idempotent prepare
    @Test
    void shouldReturnYesForRepeatedPreparedRequest() {
        PreparedTransaction existing = new PreparedTransaction();

        existing.setFromAccount("ACC1001");
        existing.setToAccount("ACC1002");
        existing.setAmount(new BigDecimal("500.00"));
        existing.setStatus("PREPARED");

        when(preparedRepository.findByTransactionReference(
                "TXN-TEST-001")).thenReturn(Optional.of(existing));

        assertEquals("YES", service.prepare(validRequest()));

        verifyNoInteractions(accountRepository);
    }

    // 6. Reject duplicate reference with different request
    @Test
    void shouldRejectDifferentRequestWithSameReference() {
        PreparedTransaction existing = new PreparedTransaction();

        existing.setFromAccount("ACC1001");
        existing.setToAccount("ACC1002");
        existing.setAmount(new BigDecimal("100.00"));
        existing.setStatus("PREPARED");

        when(preparedRepository.findByTransactionReference(
                "TXN-TEST-001")).thenReturn(Optional.of(existing));

        assertEquals("NO", service.prepare(validRequest()));

        verifyNoInteractions(accountRepository);
    }

    // 7. Get transaction status
    @Test
    void shouldReturnTransactionStatus() {
        PreparedTransaction prepared = new PreparedTransaction();
        prepared.setStatus("PREPARED");

        when(preparedRepository.findByTransactionReference("TXN-TEST-001"))
                .thenReturn(Optional.of(prepared));

        assertEquals("PREPARED", service.getStatus("TXN-TEST-001"));
    }

    // 8. Return NOT_FOUND for missing transaction
    @Test
    void shouldReturnNotFoundForUnknownTransaction() {
        when(preparedRepository.findByTransactionReference("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertEquals("NOT_FOUND", service.getStatus("UNKNOWN"));
    }

    // 9. Commit transaction successfully
    @Test
    void shouldCommitTransactionSuccessfully() {
        PreparedTransaction prepared = new PreparedTransaction();

        prepared.setTransactionReference("TXN-TEST-001");
        prepared.setFromAccount("ACC1001");
        prepared.setToAccount("ACC1002");
        prepared.setAmount(new BigDecimal("500.00"));
        prepared.setStatus("PREPARED");

        sender.setReservedBalance(new BigDecimal("500.00"));

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        when(accountRepository.findByAccountNumberForUpdate("ACC1001"))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findByAccountNumberForUpdate("ACC1002"))
                .thenReturn(Optional.of(receiver));

        assertEquals("COMMITTED", service.commit("TXN-TEST-001"));

        assertEquals(new BigDecimal("4500.00"), sender.getBalance());

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(sender.getReservedBalance())
        );

        assertEquals(new BigDecimal("3000.00"), receiver.getBalance());
        assertEquals("COMMITTED", prepared.getStatus());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(preparedRepository).save(prepared);
    }

    // 10. Repeated commit
    @Test
    void shouldReturnCommittedForRepeatedCommit() {
        PreparedTransaction prepared = new PreparedTransaction();
        prepared.setStatus("COMMITTED");

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        assertEquals("COMMITTED", service.commit("TXN-TEST-001"));

        verifyNoInteractions(accountRepository);
    }

    // 11. Abort transaction successfully
    @Test
    void shouldAbortTransactionSuccessfully() {
        PreparedTransaction prepared = new PreparedTransaction();

        prepared.setFromAccount("ACC1001");
        prepared.setAmount(new BigDecimal("500.00"));
        prepared.setStatus("PREPARED");

        sender.setReservedBalance(new BigDecimal("500.00"));

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        when(accountRepository.findByAccountNumberForUpdate("ACC1001"))
                .thenReturn(Optional.of(sender));

        assertEquals("ABORTED", service.abort("TXN-TEST-001"));

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(sender.getReservedBalance())
        );

        assertEquals(new BigDecimal("5000.00"), sender.getBalance());
        assertEquals("ABORTED", prepared.getStatus());

        verify(accountRepository).save(sender);
        verify(preparedRepository).save(prepared);
    }

    // 12. Repeated abort
    @Test
    void shouldReturnAbortedForRepeatedAbort() {
        PreparedTransaction prepared = new PreparedTransaction();
        prepared.setStatus("ABORTED");

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        assertEquals("ABORTED", service.abort("TXN-TEST-001"));

        verifyNoInteractions(accountRepository);
    }

    // 13. Reject commit when transaction is not prepared
    @Test
    void shouldRejectCommitForInvalidStatus() {
        PreparedTransaction prepared = new PreparedTransaction();
        prepared.setStatus("PENDING");

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        assertThrows(
                IllegalStateException.class,
                () -> service.commit("TXN-TEST-001")
        );

        verifyNoInteractions(accountRepository);
    }

    // 14. Reject abort when transaction is not prepared
    @Test
    void shouldRejectAbortForInvalidStatus() {
        PreparedTransaction prepared = new PreparedTransaction();
        prepared.setStatus("PENDING");

        when(preparedRepository.findByTransactionReferenceForUpdate(
                "TXN-TEST-001")).thenReturn(Optional.of(prepared));

        assertThrows(
                IllegalStateException.class,
                () -> service.abort("TXN-TEST-001")
        );

        verifyNoInteractions(accountRepository);
    }
}
