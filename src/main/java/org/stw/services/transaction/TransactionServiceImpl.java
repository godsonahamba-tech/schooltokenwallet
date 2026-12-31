package org.stw.services.transaction;

import org.stw.infra.caching.DynamoDbCache;
import org.stw.interfaces.caching.DbCache;
import org.stw.interfaces.transaction.TransactionService;
import org.stw.models.*;
import org.stw.utils.Builder;

import javax.swing.*;
import java.util.List;

import static org.stw.models.Constants.DefaultWallets.*;

public class TransactionServiceImpl implements TransactionService {
    private final DbCache dto;
    private final String inProgressT;
    private final String transactionT;
    private final String transactionDetailT;
    private final String userT;

    public TransactionServiceImpl() {
        this(new DynamoDbCache());
    }
    public TransactionServiceImpl(DynamoDbCache dynamoDbCache) {
        this.dto = dynamoDbCache;
        this.inProgressT = Constants.DynamoTables.InProgress;
        this.transactionT = Constants.DynamoTables.Transactions;
        this.transactionDetailT = Constants.DynamoTables.TransactionDetails;
        this.userT = Constants.DynamoTables.Users;
    }

    @Override
    public Transaction topUpTransaction(String toWallet, double value) {
        topUpVault(value);
        Transaction transaction = Builder.buildTransaction(Constants.TransactionTypes.TopUp,
                vault, toWallet, value, Constants.TransactionStatus.InProgress);

        storeTransactionObject(transaction);

        if(!hasSufficientFunds(vault, value)) {
            transaction.setStatus(Constants.TransactionStatus.InsufficientFunds);
            updateTransactionObject(transaction);
            return transaction;
        }

        if(walletIsBusy(vault, toWallet)) {
            transaction.setStatus(Constants.TransactionStatus.WalletBusy);
        } else {
            //consider using completable future here
            lockWallets(vault, toWallet, transaction);

            User recipient = getWalletUser(toWallet);
            User vault = getWalletUser(Constants.DefaultWallets.vault);

            creditAndDebitWallets(vault, recipient, value);

            storeTransactionDetails(vault, recipient, value, transaction);

            unlockWallets(Constants.DefaultWallets.vault, toWallet);

            transaction.setStatus(Constants.TransactionStatus.Completed);
        }
        updateTransactionObject(transaction);
        return transaction;
    }

    @Override
    public Transaction transferTransaction(String fromWallet, String toWallet, double value) {
        Transaction transaction = Builder.buildTransaction(Constants.TransactionTypes.Transfer,
                fromWallet, toWallet, value, Constants.TransactionStatus.InProgress);

        storeTransactionObject(transaction);

        if(!hasSufficientFunds(fromWallet, value)) {
            transaction.setStatus(Constants.TransactionStatus.InsufficientFunds);
            updateTransactionObject(transaction);
            return transaction;
        }

        if(walletIsBusy(fromWallet, toWallet)) {
            transaction.setStatus(Constants.TransactionStatus.WalletBusy);
        } else {
            lockWallets(fromWallet, toWallet, transaction);

            User recipient = getWalletUser(toWallet);
            User sender = getWalletUser(fromWallet);

            creditAndDebitWallets(sender, recipient, value);

            storeTransactionDetails(sender, recipient, value, transaction);

            unlockWallets(fromWallet, toWallet);

            transaction.setStatus(Constants.TransactionStatus.Completed);
        }
        updateTransactionObject(transaction);
        return transaction;
    }

    @Override
    public Transaction withdrawTransaction(String fromWallet, double value) {
        //This method will eventually handle funds being paid out to an account.
        Transaction transaction = Builder.buildTransaction(Constants.TransactionTypes.Withdraw,
                fromWallet, payout, value, Constants.TransactionStatus.InProgress);

        storeTransactionObject(transaction);

        if(!hasSufficientFunds(fromWallet, value)) {
            transaction.setStatus(Constants.TransactionStatus.InsufficientFunds);
            updateTransactionObject(transaction);
            return transaction;
        }

        if(walletIsBusy(fromWallet, payout)) {
            transaction.setStatus(Constants.TransactionStatus.WalletBusy);
        } else {
            lockWallets(fromWallet, payout, transaction);

            User recipient = getWalletUser(payout);
            User sender = getWalletUser(fromWallet);

            creditAndDebitWallets(sender, recipient, value);

            storeTransactionDetails(sender, recipient, value, transaction);

            unlockWallets(fromWallet, payout);

            transaction.setStatus(Constants.TransactionStatus.Completed);
        }
        updateTransactionObject(transaction);
        return transaction;
    }

    @Override
    public Transaction getTransaction(String transactionId) {
        return dto.getObject(transactionId, transactionT, Transaction.class);
    }

    @Override
    public List<Transaction> getAllTransactions() {
        return dto.getAllObjects(transactionT, Transaction.class);
    }

    @Override
    public List<TransactionDetail> getWalletTransactions(String walletId) {
        return dto.getObjectsByPk(transactionDetailT, TransactionDetail.class, walletId);
    }

    @Override
    public List<TransactionDetail> getWalletTransactions(String walletId, String transactionId) {
        return dto.getObjectsByPkAndSk(transactionDetailT, TransactionDetail.class, walletId, transactionId);
    }


    private boolean hasSufficientFunds(String fromWallet, double value) {
        User user = getWalletUser(fromWallet);
        return !(user.getWallet().getAvailableBalance() < value);
    }

    private Wallet creditWallet(Wallet wallet, double value) {
        wallet.setBalance(wallet.getBalance() + value);
        wallet.setAvailableBalance(wallet.getAvailableBalance() + value);
        return wallet;
    }

    private Wallet debitWallet(Wallet wallet, double value) {
        wallet.setBalance(wallet.getBalance() - value);
        wallet.setAvailableBalance(wallet.getAvailableBalance() - value);
        return wallet;
    }

    private void unlockWallets(String fromWallet, String toWallet) {
        dto.deleteCacheEntry(InProgress.class, inProgressT, fromWallet);
        dto.deleteCacheEntry(InProgress.class, inProgressT, toWallet);
    }

    private void storeTransactionDetails(User sender, User recipient, double value, Transaction transaction) {
        TransactionDetail creditTransactioDetail = Builder.buildTransactionDetail(transaction.getTransactionId(), recipient.getWallet().getWalletId(), Constants.TransactionDetailTypes.Credit, value, recipient);
        dto.storeObjectWithUniquePkAndSk(TransactionDetail.class, transactionDetailT, creditTransactioDetail, recipient.getWallet().getWalletId(), transaction.getTransactionId());
        TransactionDetail debitTransactioDetail = Builder.buildTransactionDetail(transaction.getTransactionId(), sender.getWallet().getWalletId(), Constants.TransactionDetailTypes.Debit, value, sender);
        dto.storeObjectWithUniquePkAndSk(TransactionDetail.class, transactionDetailT, debitTransactioDetail, sender.getWallet().getWalletId(), transaction.getTransactionId());
    }

    private void creditAndDebitWallets(User sender, User recipient, double value) {
        Wallet recipientWallet = recipient.getWallet();
        Wallet updatedRecipientWallet = creditWallet(recipientWallet, value);
        recipient.setWallet((updatedRecipientWallet));

        dto.updateObject(User.class, userT, recipient);

        Wallet senderWallet = sender.getWallet();
        Wallet updatedSenderWallet = debitWallet(senderWallet, value);
        sender.setWallet(updatedSenderWallet);

        dto.updateObject(User.class, userT, sender);

    }

    private User getWalletUser(String walletId) {
        return dto.getObject(walletId, userT, User.class);
    }

    private void lockWallets(String fromWallet, String toWallet, Transaction transaction) {
        InProgress toWalletProgress = Builder.buildInProgress(transaction.getTransactionId(), toWallet);
        dto.storeObjectWithUniquePk(InProgress.class, inProgressT, toWalletProgress, toWallet);
        InProgress fromWalletProgress = Builder.buildInProgress(transaction.getTransactionId(), fromWallet);
        dto.storeObjectWithUniquePk(InProgress.class, inProgressT, fromWalletProgress, fromWallet);
    }

    private void updateTransactionObject(Transaction transaction) {
        dto.updateObject(Transaction.class, transactionT, transaction);
    }

    private boolean walletIsBusy(String fromWallet, String toWallet) {
        InProgress fromWalletProgress = dto.getObject(fromWallet, inProgressT, InProgress.class);
        InProgress toWalletProgress = dto.getObject(toWallet, inProgressT, InProgress.class);
        return fromWalletProgress != null || toWalletProgress != null;
    }

    private void storeTransactionObject(Transaction transaction) {
        dto.storeObjectWithUniquePk(Transaction.class, transactionT, transaction, transaction.getTransactionId());
    }

    private void topUpVault(double value) {
        Transaction transaction = Builder.buildTransaction(Constants.TransactionTypes.Transfer,
                bank, vault, value, Constants.TransactionStatus.InProgress);

        storeTransactionObject(transaction);

        if(walletIsBusy(bank, vault)) {
            transaction.setStatus(Constants.TransactionStatus.WalletBusy);
        } else {
            lockWallets(bank, vault, transaction);

            User recipient = getWalletUser(vault);
            User sender = getWalletUser(bank);

            creditAndDebitWallets(sender, recipient, value);

            storeTransactionDetails(sender, recipient, value, transaction);

            unlockWallets(bank, vault);

            transaction.setStatus(Constants.TransactionStatus.Completed);
        }
        updateTransactionObject(transaction);
    }
}
