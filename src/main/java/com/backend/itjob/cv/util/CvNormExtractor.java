package com.backend.itjob.cv.util;

import com.backend.itjob.common.core.utils.ExperienceYears;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.util.CvProfileParser.Section;
import com.backend.itjob.profile.enums.Degree;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.stream.Stream;

/** Fills years, titles, education level and majors of a cv_norms row from an uploaded CV's text or an online CV's JSON. Skills need the catalog: see CvNormProcessor. */
public final class CvNormExtractor {

    private static final ObjectMapper JSON = new ObjectMapper();

    private CvNormExtractor() {
    }

    public static CvNorm extract(String content) {
        String text = content == null ? "" : content;
        List<String> periods = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        List<String> majors = new ArrayList<>();
        List<Degree> degrees = new ArrayList<>();

        JsonNode online = onlineCv(text);
        if (online != null) {
            for (JsonNode e : online.path("experiences")) {
                periods.add(e.path("duration").asText("")); // CVBuilder always saves "MM/YYYY - MM/YYYY"
                titles.add(e.path("role").asText(""));
            }
            for (JsonNode e : online.path("educations")) {
                String major = e.path("major").asText("");
                majors.add(major);
                degrees.add(CvProfileParser.degreeIn(major));
            }
        } else {
            CvProfileParser.split(text).getOrDefault(Section.EXPERIENCE, List.of()).forEach(line -> periods.add(line.text()));
            CvProfileParser.ParsedCv parsed = CvProfileParser.parse(text);
            parsed.experiences().forEach(e -> titles.add(e.position()));
            parsed.educations().forEach(e -> {
                majors.add(e.major());
                degrees.add(e.degree());
            });
        }

        return CvNorm.builder()
                .yearsTotal(yearsTotal(periods, text))
                .experienceTitles(distinct(titles))
                .educationLevel(degrees.stream().filter(Objects::nonNull).max(Comparator.naturalOrder()).map(Degree::getValue).orElse(null))
                .educationMajors(distinct(majors))
                .build();
    }

    private static JsonNode onlineCv(String text) {
        if (!text.stripLeading().startsWith("{")) {
            return null;
        }
        try {
            return JSON.readTree(text);
        } catch (JsonProcessingException e) {
            return null; // plain text that happens to start with "{"
        }
    }

    /**
     * Months covered by the work periods (overlapping jobs count once), else null = unknown. Periods given only in years
     * ("2022 - 2023") can be off by a year each, so the years the CV states win over them.
     */
    private static Double yearsTotal(List<String> periods, String text) {
        YearMonth now = YearMonth.now();
        Set<YearMonth> months = new HashSet<>();
        boolean exact = true;
        for (String period : periods) {
            Matcher m = CvProfileParser.RANGE.matcher(period);
            while (m.find()) {
                CvProfileParser.Range range = CvProfileParser.toRange(m);
                if (range.start() == null || (range.end() == null && !range.current())) {
                    continue;
                }
                exact &= m.group(1).length() > 4; // more than a bare year
                YearMonth end = range.current() || YearMonth.from(range.end()).isAfter(now) ? now : YearMonth.from(range.end());
                for (YearMonth month = YearMonth.from(range.start()); !month.isAfter(end); month = month.plusMonths(1)) {
                    months.add(month);
                }
            }
        }
        ExperienceYears stated = months.isEmpty() || !exact ? ExperienceYears.parse(text) : null;
        if (stated != null) {
            return stated.min().doubleValue();
        }
        return months.isEmpty() ? null : Math.round(months.size() / 12.0 * 10) / 10.0;
    }

    private static List<String> distinct(List<String> values) {
        Stream<String> nonBlank = values.stream().filter(v -> v != null && !v.isBlank()).map(String::strip);
        return nonBlank.distinct().toList();
    }
}
