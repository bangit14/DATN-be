package com.backend.itjob.common.core.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Years of experience stated in free text: "2–3 năm kinh nghiệm", "2+ years of experience", "kinh nghiệm từ 6 tháng". max is null for "at least N". */
public record ExperienceYears(BigDecimal min, BigDecimal max) {

    private static final int CI = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final String UNIT = "(năm|tháng|years?|yrs?|months?)";
    private static final String AMOUNT = "(?<![\\d.,/])(\\d{1,2}(?:[.,]\\d)?)\\s*\\+?\\s*" + UNIT + "?"
            + "(?:\\s*(?:[-–—~]|đến|tới|to)\\s*(\\d{1,2}(?:[.,]\\d)?))?\\s*\\+?\\s*" + UNIT + "(?![\\p{L}])";
    // the number and the word "experience" must be in the same clause
    private static final Pattern BEFORE = Pattern.compile(AMOUNT + "[^\\n.;,]{0,30}?(?:kinh nghiệm|experience)", CI);
    private static final Pattern AFTER = Pattern.compile("(?:kinh nghiệm|experience)[^\\n.;,\\d]{0,30}" + AMOUNT, CI);

    /** First statement found, or null. */
    public static ExperienceYears parse(String text) {
        if (text == null) {
            return null;
        }
        text = text.replace('\u00A0', ' '); // PDF text often uses no-break spaces
        for (Pattern pattern : new Pattern[]{BEFORE, AFTER}) {
            Matcher m = pattern.matcher(text);
            if (m.find()) {
                String unit = m.group(4);
                BigDecimal first = years(m.group(1), m.group(2) == null ? unit : m.group(2));
                return new ExperienceYears(first, m.group(3) == null ? null : years(m.group(3), unit));
            }
        }
        return null;
    }

    private static BigDecimal years(String number, String unit) {
        BigDecimal value = new BigDecimal(number.replace(',', '.'));
        String u = unit.toLowerCase();
        return u.startsWith("th") || u.startsWith("mo") ? value.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP) : value;
    }
}
