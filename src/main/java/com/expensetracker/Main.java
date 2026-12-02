package com.expensetracker;

import com.expensetracker.service.ExpenseService;
import com.expensetracker.ui.ConsoleUi;

import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) {
        new ConsoleUi(new ExpenseService(), new InputStreamReader(System.in), System.out).run();
    }
}
