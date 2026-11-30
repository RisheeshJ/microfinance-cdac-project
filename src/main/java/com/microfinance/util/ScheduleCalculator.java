package com.microfinance.util;

import com.microfinance.model.Installment;
import com.microfinance.model.InterestType;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * The EMI engine. Given a loan's terms, it builds the full repayment schedule.
 *
 * It uses BigDecimal (never double) because double cannot store money exactly
 * (0.1 + 0.2 = 0.30000000000000004 in double). Every amount is rounded to 2 decimals (paise).
 *
 * It does not touch the database, so it can be tested on its own.
 */
public final class ScheduleCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;   // 34 digits of working precision
    private static final BigDecimal TWELVE_HUNDRED = BigDecimal.valueOf(1200); // 12 months x 100 percent

    private ScheduleCalculator() { }   // utility class, nobody creates objects of it

    public static List<Installment> generate(BigDecimal principal, BigDecimal annualRatePercent,
                                             int termMonths, InterestType type, LocalDate disbursementDate) {
        if (type == InterestType.FLAT) {
            return flat(principal, annualRatePercent, termMonths, disbursementDate);
        }
        return reducingBalance(principal, annualRatePercent, termMonths, disbursementDate);
    }

    // ---------------------------------------------------------------------------------
    // FLAT RATE: interest is charged on the FULL principal for the whole term.
    //   total interest = principal x rate/100 x (months/12)
    //   every month pays the same share of principal and the same share of interest.
    // ---------------------------------------------------------------------------------
    private static List<Installment> flat(BigDecimal principal, BigDecimal rate, int months, LocalDate start) {
        BigDecimal n = BigDecimal.valueOf(months);

        // multiply first, divide last, so rounding happens only once
        BigDecimal totalInterest = principal.multiply(rate).multiply(n)
                .divide(TWELVE_HUNDRED, 2, RoundingMode.HALF_UP);

        BigDecimal principalPart = principal.divide(n, 2, RoundingMode.HALF_UP);
        BigDecimal interestPart = totalInterest.divide(n, 2, RoundingMode.HALF_UP);

        BigDecimal principalLeft = principal;
        BigDecimal interestLeft = totalInterest;
        List<Installment> schedule = new ArrayList<>();

        for (int i = 1; i <= months; i++) {
            BigDecimal p = principalPart;
            BigDecimal in = interestPart;
            if (i == months) {          // last month absorbs the rounding leftovers
                p = principalLeft;      // so the totals match the loan EXACTLY
                in = interestLeft;
            }
            principalLeft = principalLeft.subtract(p);
            interestLeft = interestLeft.subtract(in);
            schedule.add(build(i, start.plusMonths(i), p, in));
        }
        return schedule;
    }

    // ---------------------------------------------------------------------------------
    // REDUCING BALANCE: interest is charged only on the amount still unpaid.
    //   r   = annual rate / 12 / 100          (monthly rate)
    //   EMI = P x r x (1+r)^n / ((1+r)^n - 1)
    //   each month:  interest  = balance x r
    //                principal = EMI - interest
    //                balance   = balance - principal
    // ---------------------------------------------------------------------------------
    private static List<Installment> reducingBalance(BigDecimal principal, BigDecimal rate, int months, LocalDate start) {
        BigDecimal r = rate.divide(TWELVE_HUNDRED, MC);                    // monthly rate
        BigDecimal emi;
        if (r.signum() == 0) {
            emi = principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        } else {
            BigDecimal growth = BigDecimal.ONE.add(r).pow(months, MC);     // (1+r)^n
            emi = principal.multiply(r).multiply(growth)
                    .divide(growth.subtract(BigDecimal.ONE), MC)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal balance = principal;
        List<Installment> schedule = new ArrayList<>();

        for (int i = 1; i <= months; i++) {
            BigDecimal interest = balance.multiply(r).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalPart = emi.subtract(interest);
            if (i == months) {
                principalPart = balance;     // last month clears whatever balance is left
            }
            balance = balance.subtract(principalPart);
            schedule.add(build(i, start.plusMonths(i), principalPart, interest));
        }
        return schedule;
    }

    private static Installment build(int number, LocalDate dueDate, BigDecimal principalPart, BigDecimal interestPart) {
        Installment inst = new Installment();
        inst.setInstallmentNumber(number);
        inst.setDueDate(dueDate);                        // plusMonths(i) from the original date, never chained
        inst.setPrincipalDue(principalPart);
        inst.setInterestDue(interestPart);
        inst.setTotalDue(principalPart.add(interestPart));
        return inst;                                      // amountPaid = 0, status = PENDING by default
    }
}
