package com.example.sprintproject.service;

import java.util.regex.Pattern;

/**
 * Utility class for parsing and detecting custom financial commands
 */
public class CommandParser {
    
    public enum CommandType {
        WEEKLY_SUMMARY,
        COST_CUTTING,
        MONTHLY_COMPARISON,
        BUDGET_STATUS,
        GENERAL_QUERY
    }

    /**
     * Detect command type from user input
     * @param input The user input string to analyze
     * @return The detected command type
     */
    public static CommandType detectCommand(String input) {
        if (input == null || input.trim().isEmpty()) {
            return CommandType.GENERAL_QUERY;
        }

        String lowerInput = input.toLowerCase().trim();

        // Weekly spending summary
        if (Pattern.compile("\\b(summarize|summary|week|weekly|this week|last week)\\b"
                + ".*\\b(spending|spent|expenses?)\\b").matcher(lowerInput).find()
                || Pattern.compile("\\b(spending|spent|expenses?)\\b"
                + ".*\\b(summarize|summary|week|weekly|this week|last week)\\b")
                .matcher(lowerInput).find()) {
            return CommandType.WEEKLY_SUMMARY;
        }

        // Cost cutting suggestions
        if (Pattern.compile("\\b(suggest|recommendation|where|how)\\b"
                + ".*\\b(cut|reduce|save|lower)\\b.*\\b(cost|spending|expense)")
                .matcher(lowerInput).find()
                || Pattern.compile("\\b(cut|reduce|save|lower)\\b"
                + ".*\\b(cost|spending|expense)").matcher(lowerInput).find()) {
            return CommandType.COST_CUTTING;
        }

        // Monthly comparison
        if (Pattern.compile("\\b(compare|comparison|versus|vs)\\b"
                + ".*\\b(last month|previous month|month)").matcher(lowerInput).find()
                || Pattern.compile("\\b(perform|performance|did i do)\\b"
                + ".*\\b(last month|previous month|compared)").matcher(lowerInput).find()
                || Pattern.compile("\\b(how|what)\\b"
                + ".*\\b(last month|previous month)").matcher(lowerInput).find()) {
            return CommandType.MONTHLY_COMPARISON;
        }

        // Budget status
        if (Pattern.compile("\\b(budgets?)\\b.*\\b(status|how|doing|progress)")
                .matcher(lowerInput).find()
                || Pattern.compile("\\b(how am i|how's my)\\b.*\\b(budgets?)")
                .matcher(lowerInput).find()) {
            return CommandType.BUDGET_STATUS;
        }

        return CommandType.GENERAL_QUERY;
    }

    /**
     * Get a user-friendly description of the command type
     * @param type The command type
     * @return A user-friendly description string
     */
    public static String getCommandDescription(CommandType type) {
        switch (type) {
        case WEEKLY_SUMMARY:
            return "Analyzing your weekly spending...";
        case COST_CUTTING:
            return "Finding cost-cutting opportunities...";
        case MONTHLY_COMPARISON:
            return "Comparing with last month...";
        case BUDGET_STATUS:
            return "Checking your budget status...";
        case GENERAL_QUERY:
        default:
            return "Processing your request...";
        }
    }
}
