package org.MontCarolPI;

import org.MontCarolPI.ExperimentConfig.ConfigReader;
import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.ExperimentController.ExperimentController;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int exit=1;
        String tmp;
        Scanner scanner = new Scanner(System.in);
        while(exit!=0){
            ConsoleUI ui = new ConsoleUI(scanner); // should be singleton
            ConfigReader reader = new ConfigReader(ui);
            ExperimentConfig config = reader.readConfig();
            ExperimentController ec = new ExperimentController(config);

            new ExperimentRunner(config).run();

            System.out.println("Enter 0 to exit, anything else to start a new experiment: ");
            tmp = scanner.nextLine().trim();

            try {
                exit = Integer.parseInt(tmp);
            } catch(NumberFormatException e){};
        }
        System.out.println("Exiting...");
        System.exit(0);
    }
}
