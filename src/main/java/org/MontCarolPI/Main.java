package org.MontCarolPI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        int exit=1;
        String tmp;
        Scanner scanner = new Scanner(System.in);
        while(exit!=0){
            // run config reader
            System.out.println("Enter 0 to exit, anything else to start a new experiment: ");
            tmp = scanner.nextLine().trim();

            try {
                exit = Integer.parseInt(tmp);
            } catch(NumberFormatException e){};
        }
        System.out.println("Exiting...");
    }
}