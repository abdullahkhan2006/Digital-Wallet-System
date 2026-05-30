package com.wallet;
public class TestTransfer {

    public static void main(String[] args) {

        // example: wallet 1 sends 100 to wallet 2
        UserDAO.transferMoney(1, 2, 100);

    }
}