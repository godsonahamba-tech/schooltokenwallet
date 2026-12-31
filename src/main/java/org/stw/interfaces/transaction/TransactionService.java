package org.stw.interfaces.transaction;

import org.stw.models.Transaction;
import org.stw.models.TransactionDetail;

import java.util.List;

public interface TransactionService {
    Transaction topUpTransaction(String toWallet, double value);
    Transaction transferTransaction(String fromWallet, String toWallet, double value);
    Transaction withdrawTransaction(String fromWallet, double value);
    Transaction getTransaction(String transactionId);
    List<Transaction> getAllTransactions();
    List<TransactionDetail> getWalletTransactions(String walletId);
    List<TransactionDetail> getWalletTransactions(String walletId, String transactionId);
}
