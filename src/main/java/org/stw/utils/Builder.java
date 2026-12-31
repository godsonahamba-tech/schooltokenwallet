package org.stw.utils;

import org.stw.models.*;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class Builder {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").withZone(ZoneOffset.UTC);
    public static String generateId() {
        String timestamp = FORMATTER.format(Instant.now());
        String randomSuffix = UUID.randomUUID().toString().substring(0, 5);
        return timestamp + "-" + randomSuffix;
    }

    public static User buildUser(String firstName, String middleName, String lastName, String registrationNumber,
                                 String email, String phone, String role) {
        User user = new User();
        Wallet wallet = new Wallet();
        wallet.setWalletId(registrationNumber);
        wallet.setBalance(0);
        wallet.setAvailableBalance(0);
        user.setFirstName(firstName);
        user.setMiddleName(middleName);
        user.setLastName(lastName);
        user.setRegistrationNumber(registrationNumber);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole(role);
        user.setWallet(wallet);
        user.setActive(false);
        return user;
    }

    public static Transaction buildTransaction(String transactionType, String fromWallet,
                                         String toWallet, double value, String status) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionType + generateId());
        transaction.setFromWallet(fromWallet);
        transaction.setToWallet(toWallet);
        transaction.setTransactionType(transactionType);
        transaction.setValue(value);
        transaction.setStatus(status);
        transaction.setTransactionTime(Instant.now().toString());
        return transaction;

    }

    public static TransactionDetail buildTransactionDetail(String transactionId, String walletId, String type, double value, User user) {
        TransactionDetail transactionDetail = new TransactionDetail();
        transactionDetail.setTransactionId(transactionId);
        transactionDetail.setWalletId(walletId);
        transactionDetail.setType(type);
        transactionDetail.setValue(value);
        transactionDetail.setTransactionTime(Instant.now().toString());
        transactionDetail.setBalance(user.getWallet().getBalance());
        return transactionDetail;
    }

    public static InProgress buildInProgress(String transactionId, String walletId) {
        InProgress inProgress = new InProgress();
        inProgress.setTransactionId(transactionId);
        inProgress.setWalletId(walletId);
        return inProgress;
    }

    public static Authentication buildActivationAuthentication(String registrationNumber) {
        Authentication authentication = new Authentication();
        authentication.setRegistrationNumber(registrationNumber);
        authentication.setActivationCode(RandomGenerator.generateRandomString());
        authentication.setExpiry(Instant.now().plus(15, ChronoUnit.MINUTES).toString());
        return authentication;
    }

    public static Authentication buildLoginAuthentication(String registrationNumber) {
        Authentication authentication = new Authentication();
        authentication.setRegistrationNumber(registrationNumber);
        authentication.setSessionId(UUID.randomUUID().toString());
        authentication.setOtp(RandomGenerator.generateOtp());
        authentication.setActivationCode(RandomGenerator.generateRandomString());
        authentication.setExpiry(Instant.now().plus(5, ChronoUnit.MINUTES).toString());
        return authentication;
    }
}
