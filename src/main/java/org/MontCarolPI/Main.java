package org.MontCarolPI;

import org.MontCarolPI.ConsoleUI.CliCommandHandler;
import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.Utils.WarmUpJit;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        WarmUpJit.warmUp();
        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleUI ui = new ConsoleUI(scanner);
            CliCommandHandler cli = new CliCommandHandler(ui);
            cli.start();
        }
    }

}
