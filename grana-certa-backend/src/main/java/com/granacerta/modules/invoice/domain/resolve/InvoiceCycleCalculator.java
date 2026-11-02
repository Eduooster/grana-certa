package com.granacerta.modules.invoice.domain.resolve;

import java.time.LocalDate;
import java.time.YearMonth;


public class InvoiceCycleCalculator {

    public InvoiceCycle calculate(Integer closingDay, Integer dueDay, LocalDate purchaseDate) {
        validateDay(closingDay, "closingDay");
        validateDay(dueDay, "dueDay");
        if (purchaseDate == null) {
            throw new IllegalArgumentException("Purchase date is required");
        }

        YearMonth purchaseMonth = YearMonth.from(purchaseDate);
        LocalDate closingDate = dateForDay(purchaseMonth, closingDay);
        if (purchaseDate.isAfter(closingDate)) {
            closingDate = dateForDay(purchaseMonth.plusMonths(1), closingDay);
        }

        LocalDate previousClosingDate = dateForDay(YearMonth.from(closingDate).minusMonths(1), closingDay);
        LocalDate openingDate = previousClosingDate.plusDays(1);

        LocalDate dueDate = dateForDay(YearMonth.from(closingDate), dueDay);
        if (!dueDate.isAfter(closingDate)) {
            dueDate = dateForDay(YearMonth.from(closingDate).plusMonths(1), dueDay);
        }

        return new InvoiceCycle(openingDate, closingDate, dueDate);
    }

    private static LocalDate dateForDay(YearMonth month, int configuredDay) {
        return month.atDay(Math.min(configuredDay, month.lengthOfMonth()));
    }

    private static void validateDay(Integer day, String fieldName) {
        if (day == null || day < 1 || day > 31) {
            throw new IllegalArgumentException(fieldName + " must be configured between 1 and 31");
        }
    }

    public record InvoiceCycle(LocalDate openingDate, LocalDate closingDate, LocalDate dueDate) { }
}
