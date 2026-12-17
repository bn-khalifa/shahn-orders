package com.shahn.orders;



/** Formats long piastres for printing: 123450 -> "EGP 1,234.50". Owner: M6 (SHAHN-26). */
public class Money {

    private static final DecimalFormat EGP_FORMAT = createFormtter();

    private static DecimalFormat createFormtter() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGrupingSeparator(',');
        symbols.setDecimalSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        df.setGroupingUsed(true);
        return df;
    }
    public static String format(long piastres) {
        // TODO SHAHN-26
        boolean negative = piastres < 0 ;
        BigDecimal egpAmount = BigDecimal.valueOf(Math.abs(piastres), 2);
        String formattedNumber;
        synchronized (EGP_FORMAT){
            formattedNumber = EGP_FORMAT.format(egpAmount);
        }
        return (negative ? "-" : "") + "EGP " + formattedNumber;
    }
}