package dev.euphoria.api.commands.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.commands.Command;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CalculateCommand extends Command {

    public CalculateCommand() {
        super("calculate", "A calculator inside your client! wow.", "calc");
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 3) {
            Euphoria.sendChatMessage("Usage: calc <number> <operator> <number>");
            return;
        }

        try {
            double first = Double.parseDouble(args[0]);
            String op = args[1];
            double second = Double.parseDouble(args[2]);

            double result;

            switch (op.toLowerCase()) {
                case "+":
                    result = first + second;
                    break;

                case "-":
                    result = first - second;
                    break;

                case "*":
                case "x":
                    result = first * second;
                    break;

                case "/":
                    if (second == 0) {
                        Euphoria.sendChatMessage("Cannot divide by zero.");
                        return;
                    }
                    result = first / second;
                    break;

                case "%":
                    if (second == 0) {
                        Euphoria.sendChatMessage("Cannot modulo by zero.");
                        return;
                    }
                    result = first % second;
                    break;

                case "^":
                    result = Math.pow(first, second);
                    break;

                default:
                    Euphoria.sendChatMessage("Unknown operator: " + op);
                    return;
            }

            Euphoria.sendChatMessage(
                    format(first)
                            + " " + op +
                            " " + format(second)
                            + " = " + format(result)
            );

        } catch (NumberFormatException e) {
            Euphoria.sendChatMessage("Invalid number format!");
        }
    }

    private String format(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}