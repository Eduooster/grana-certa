package com.granacerta.unit.domain;

import com.granacerta.modules.invoice.domain.resolve.InvoiceCycleCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceCycleCalculatorTest {

    private final InvoiceCycleCalculator calculator = new InvoiceCycleCalculator();

    @Test
    void purchaseBeforeClosingBelongsToCurrentClosingCycle() {
        var cycle = calculator.calculate(25, 5, LocalDate.of(2026, 10, 24));

        assertEquals(LocalDate.of(2026, 9, 26), cycle.openingDate());
        assertEquals(LocalDate.of(2026, 10, 25), cycle.closingDate());
        assertEquals(LocalDate.of(2026, 11, 5), cycle.dueDate());
    }

    @Test
    void purchaseOnClosingDateIsIncludedInThatCycle() {
        var cycle = calculator.calculate(25, 5, LocalDate.of(2026, 10, 25));

        assertEquals(LocalDate.of(2026, 10, 25), cycle.closingDate());
        assertEquals(LocalDate.of(2026, 9, 26), cycle.openingDate());
    }

    @Test
    void purchaseAfterClosingBelongsToNextCycle() {
        var cycle = calculator.calculate(25, 5, LocalDate.of(2026, 10, 26));

        assertEquals(LocalDate.of(2026, 10, 26), cycle.openingDate());
        assertEquals(LocalDate.of(2026, 11, 25), cycle.closingDate());
        assertEquals(LocalDate.of(2026, 12, 5), cycle.dueDate());
    }

    @ParameterizedTest
    @CsvSource({"2025,28,28", "2025,29,28", "2025,30,28", "2025,31,28",
            "2024,28,28", "2024,29,29", "2024,30,29", "2024,31,29"})
    void clampsClosingDayToLastDayInFebruary(int year, int configuredDay, int expectedDay) {
        LocalDate purchaseDate = LocalDate.of(year, 2, 28);

        var cycle = calculator.calculate(configuredDay, 5, purchaseDate);

        assertEquals(LocalDate.of(year, 2, expectedDay), cycle.closingDate());
    }

    @Test
    void handlesDecemberToJanuaryTransition() {
        var cycle = calculator.calculate(25, 5, LocalDate.of(2026, 12, 26));

        assertEquals(LocalDate.of(2026, 12, 26), cycle.openingDate());
        assertEquals(LocalDate.of(2027, 1, 25), cycle.closingDate());
        assertEquals(LocalDate.of(2027, 2, 5), cycle.dueDate());
    }

    @Test
    void usesDueDateInClosingMonthWhenItFallsAfterClosing() {
        var cycle = calculator.calculate(25, 28, LocalDate.of(2026, 10, 24));

        assertEquals(LocalDate.of(2026, 10, 28), cycle.dueDate());
    }

    @Test
    void movesDueDateToFollowingMonthWhenConfiguredDayIsOnClosingDate() {
        var cycle = calculator.calculate(25, 25, LocalDate.of(2026, 10, 24));

        assertEquals(LocalDate.of(2026, 11, 25), cycle.dueDate());
    }

    @Test
    void clampsNonexistentDueDayAndKeepsItAfterClosing() {
        var cycle = calculator.calculate(31, 31, LocalDate.of(2026, 1, 31));

        assertEquals(LocalDate.of(2026, 2, 28), cycle.dueDate());
        assertTrue(cycle.dueDate().isAfter(cycle.closingDate()));
    }

    @ParameterizedTest
    @CsvSource({
            "2026-10-10,2026-09-11,2026-10-10,2026-10-20",
            "2026-10-11,2026-10-11,2026-11-10,2026-11-20",
            "2026-12-31,2026-12-11,2027-01-10,2027-01-20",
            "2027-01-10,2026-12-11,2027-01-10,2027-01-20"
    })
    void calculatesInclusiveCyclesAcrossMonthAndYearBoundaries(
            LocalDate purchase, LocalDate opening, LocalDate closing, LocalDate due) {
        var cycle = calculator.calculate(10, 20, purchase);

        assertEquals(opening, cycle.openingDate());
        assertEquals(closing, cycle.closingDate());
        assertEquals(due, cycle.dueDate());
    }

    @ParameterizedTest
    @CsvSource({"10,5,2026-10-10,2026-11-05", "10,10,2026-10-10,2026-11-10",
            "28,31,2027-02-28,2027-03-31", "31,30,2027-02-28,2027-03-30"})
    void movesDueDateToNextMonthWhenActualDueDateDoesNotFollowClosing(
            int closingDay, int dueDay, LocalDate purchase, LocalDate expectedDue) {
        var cycle = calculator.calculate(closingDay, dueDay, purchase);

        assertEquals(expectedDue, cycle.dueDate());
        assertTrue(cycle.dueDate().isAfter(cycle.closingDate()));
    }

    @ParameterizedTest
    @CsvSource({"10,2026-10-10", "10,2026-12-10", "10,2027-01-10",
            "31,2026-01-31", "31,2026-02-28", "31,2024-02-29",
            "31,2026-04-30", "31,2026-12-31"})
    void consecutiveCyclesHaveNoGapsOrOverlaps(int closingDay, LocalDate closing) {
        var current = calculator.calculate(closingDay, 20, closing);
        var next = calculator.calculate(closingDay, 20, closing.plusDays(1));

        assertEquals(closing, current.closingDate());
        assertEquals(current.closingDate().plusDays(1), next.openingDate());
        assertTrue(next.closingDate().isAfter(current.closingDate()));
        assertEquals(next, calculator.calculate(closingDay, 20, next.closingDate()));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 0, 32})
    void rejectsInvalidClosingDay(Integer day) {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(day, 20, LocalDate.of(2026, 10, 1)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 0, 32})
    void rejectsInvalidDueDay(Integer day) {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(10, day, LocalDate.of(2026, 10, 1)));
    }

    @Test
    void rejectsMissingPurchaseDate() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(25, 5, null));
    }
}
