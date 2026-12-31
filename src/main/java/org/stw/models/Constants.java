package org.stw.models;

public class Constants {

    public static class DynamoTables{
        public static final String Users = "User_Table";
        public static final String Authentications = "Authentication_Table";
        public static final String Transactions = "Transaction_Table";
        public static final String TransactionDetails = "TransactionDetail_Table";
        public static final String InProgress = "InProgress_Table";
    }
    public static class DynamoDbPk{
        public static final String UsersPk = "registrationNumber";
        public static final String WalletsPk = "walletId";
        public static final String TransactionsPk = "transactionId";
        public static final String TransactionDetailsPk = "walletId";
        public static final String InProgressPk = "walletId";
    }
    public static class DynamoDbSk{
        public static final String TransactionDetailsSk = "transactionId";
    }
    public static class UserRoles{
        public static final String Student = "Student";
        public static final String Staff = "Staff";
        public static final String Vendor = "Vendor";
        public static final String Admin = "Admin";
    }
    public static class TransactionTypes{
        public static final String TopUp = "TopUp";
        public static final String Transfer = "Transfer";
        public static final String Withdraw = "Withdraw";
    }
    public static class TransactionDetailTypes{
        public static final String Debit = "Debit";
        public static final String Credit = "Credit";
    }
    public static class TransactionStatus{
        public static final String InProgress = "In-Progress";
        public static final String WalletBusy = "WalletBusy";
        public static final String Failed = "Failed";
        public static final String Completed = "Completed";
        public static final String InsufficientFunds = "Insufficient-Funds";
    }
    public static class DefaultWallets{
        public static final String vault = "000-0000";
        public static final String bank = "XXX-XXXX";
        public static final String payout = "YYY-YYYY";
    }

}
