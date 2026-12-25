package com.backend.itjob.cv.util;

import com.backend.itjob.profile.enums.Degree;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rule-based parser that splits CV plain text (from Tika) into profile sections by their headings
 * (Vietnamese or English). ponytail: heuristic only; unusual layouts (multi-column PDFs, headings
 * not in HEADINGS) yield partial or empty results. Upgrade to an LLM extractor if accuracy matters.
 */
public final class CvProfileParser {

    private CvProfileParser() {
    }

    enum Section { HEADER, SUMMARY, EDUCATION, EXPERIENCE, PROJECTS, SKILLS, LANGUAGES, OTHER }

    public record EducationItem(String school, String major, Degree degree, Float gpa, String description,
                                LocalDate startDate, LocalDate endDate) {
    }

    public record ExperienceItem(String companyName, String position, String description, boolean current,
                                 LocalDate startDate, LocalDate endDate) {
    }

    public record ProjectItem(String name, String role, String projectUrl, String description,
                              LocalDate startDate, LocalDate endDate) {
    }

    public record LanguageItem(String name, String level) {
    }

    /** skillsText is the SKILLS section, or the whole CV when it has none; matched against the skill catalog. */
    public record ParsedCv(String summary, List<EducationItem> educations, List<ExperienceItem> experiences,
                           List<ProjectItem> projects, String skillsText, List<LanguageItem> languages) {
    }

    record Line(String text, boolean bullet) {
    }

    record Range(LocalDate start, LocalDate end, boolean current) {
    }

    private static final Map<String, Section> HEADINGS = new HashMap<>();

    static {
        heading(Section.SUMMARY, "OBJECTIVE", "CAREER OBJECTIVE", "CAREER GOAL", "CAREER GOALS", "SUMMARY",
                "PROFESSIONAL SUMMARY", "PROFILE", "ABOUT ME", "ABOUT", "INTRODUCTION", "MỤC TIÊU",
                "MỤC TIÊU NGHỀ NGHIỆP", "GIỚI THIỆU", "GIỚI THIỆU BẢN THÂN", "TÓM TẮT", "TỔNG QUAN");
        heading(Section.EDUCATION, "EDUCATION", "ACADEMIC BACKGROUND", "HỌC VẤN", "TRÌNH ĐỘ HỌC VẤN",
                "QUÁ TRÌNH HỌC TẬP");
        heading(Section.EXPERIENCE, "EXPERIENCE", "WORK EXPERIENCE", "PROFESSIONAL EXPERIENCE",
                "EMPLOYMENT HISTORY", "WORK HISTORY", "KINH NGHIỆM", "KINH NGHIỆM LÀM VIỆC", "QUÁ TRÌNH LÀM VIỆC");
        heading(Section.PROJECTS, "PROJECTS", "PROJECT", "PERSONAL PROJECTS", "KEY PROJECTS", "DỰ ÁN",
                "DỰ ÁN NỔI BẬT", "DỰ ÁN CÁ NHÂN", "DỰ ÁN THAM GIA");
        heading(Section.SKILLS, "SKILLS", "TECHNICAL SKILLS", "CORE SKILLS", "HARD SKILLS", "KỸ NĂNG",
                "KỸ NĂNG CHUYÊN MÔN", "KỸ NĂNG CỨNG");
        heading(Section.LANGUAGES, "LANGUAGES", "FOREIGN LANGUAGES", "NGOẠI NGỮ", "TRÌNH ĐỘ NGOẠI NGỮ");
        heading(Section.OTHER, "SOFT SKILLS", "KỸ NĂNG MỀM", "CERTIFICATIONS", "CERTIFICATES", "CHỨNG CHỈ",
                "AWARDS", "GIẢI THƯỞNG", "ACTIVITIES", "HOẠT ĐỘNG", "INTERESTS", "HOBBIES", "SỞ THÍCH",
                "REFERENCES", "NGƯỜI THAM CHIẾU", "THÔNG TIN CÁ NHÂN", "CONTACT", "PERSONAL INFORMATION",
                "ADDITIONAL INFORMATION", "THÔNG TIN THÊM");
    }

    private static void heading(Section section, String... names) {
        for (String name : names) {
            HEADINGS.put(name, section);
        }
    }

    private static final int CI = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    private static final Pattern BULLET = Pattern.compile("^(?:[•●▪■◦○▸►✓✔➢]\\s*|[*\\-–+]\\s+)");
    private static final String DATE =
            "(?:(?:jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*\\.?\\s+|(?:0?[1-9]|1[0-2])[/.\\-])?(?:19|20)\\d{2}";
    private static final String PRESENT = "present|now|current|nay|hiện tại|hiện nay|đến nay|to date";
    static final Pattern RANGE = Pattern.compile(
            "(" + DATE + ")\\s*(?:[–—\\-~]|to|đến)\\s*(" + DATE + "|" + PRESENT + ")(?:\\s*\\([^)]*\\))?", CI);
    private static final Pattern YEAR = Pattern.compile("(?:19|20)\\d{2}");
    private static final Pattern NUM_MONTH = Pattern.compile("^(0?[1-9]|1[0-2])[/.\\-]");
    private static final List<String> MONTHS =
            List.of("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec");

    private static final Pattern COMPANY = Pattern.compile(
            "\\b(company|corporation|corp|co\\.|ltd|llc|jsc|inc|group|bank)\\b|công ty|tập đoàn|ngân hàng|cty", CI);
    // weaker hint: also appears in job titles ("Software Engineer"), so only used as a fallback
    private static final Pattern COMPANY_HINT = Pattern.compile(
            "\\b(software|technolog(?:y|ies)|solutions?|studio|agency|tech)\\b", CI);
    private static final Pattern SCHOOL = Pattern.compile(
            "\\b(university|institute|academy|college|school|polytechnic)\\b|đại học|học viện|trường|cao đẳng", CI);
    private static final Pattern DEGREE = Pattern.compile(
            "^(cử nhân|kỹ sư|thạc sĩ|tiến sĩ|cao đẳng|bachelor(?:'s)?(?: degree)?|master(?:'s)?(?: degree)?|engineer(?:'s degree)?"
                    + "|ph\\.?d\\.?|doctor(?:ate)?|associate(?:'s)?(?: degree)?|b\\.?sc\\.?|m\\.?sc\\.?|high school|thpt)"
                    + "(?:\\s+(?:of|in|ngành|chuyên ngành))?(?![\\p{L}])[\\s:,\\-–]*(.*)$", CI);
    private static final Pattern MAJOR_LABEL = Pattern.compile("^(?:major|chuyên ngành|ngành)\\s*[:：]\\s*(.+)$", CI);
    private static final Pattern MAJOR_AT_SCHOOL = Pattern.compile(
            "(?:chuyên ngành|ngành|majoring in|major in)\\s+(.+?)\\s+(?:tại|at)\\s+(.+)$", CI);
    private static final Pattern GPA = Pattern.compile("\\b(?:GPA|CPA|điểm trung bình)\\s*[:：]?\\s*([0-9]+(?:[.,][0-9]+)?)(?:\\s*/\\s*[0-9.]+)?", CI);
    private static final Pattern ROLE = Pattern.compile("^(?:role|vai trò|position|vị trí)\\s*[:：]\\s*(.+)$", CI);
    private static final Pattern URL = Pattern.compile("(https?://\\S+|(?:github|gitlab)\\.com/\\S+)", CI);
    private static final Pattern LINK_SUFFIX = Pattern.compile("\\s*[–—\\-|]\\s*(?:github|gitlab|link|demo|source)\\b.*$", CI);

    private static final Pattern LANGUAGE = Pattern.compile(
            "^(tiếng\\s+(?:anh|nhật|hàn|trung|pháp|đức|nga|tây ban nha|việt)|english|japanese|korean|chinese|mandarin"
                    + "|french|german|russian|spanish|vietnamese)(?![\\p{L}])\\s*[:\\-–(,]?\\s*(.*)$", CI);
    private static final Pattern LANGUAGE_CERT = Pattern.compile(
            "\\b(IELTS|TOEIC|TOEFL(?: iBT)?|VSTEP|JLPT|TOPIK|HSK)\\s*[:]?\\s*([0-9]+(?:[.,][0-9]+)?|N[1-5])", CI);
    private static final Map<String, String> LANGUAGE_NAMES = Map.ofEntries(
            Map.entry("english", "Tiếng Anh"), Map.entry("japanese", "Tiếng Nhật"), Map.entry("korean", "Tiếng Hàn"),
            Map.entry("chinese", "Tiếng Trung"), Map.entry("mandarin", "Tiếng Trung"), Map.entry("french", "Tiếng Pháp"),
            Map.entry("german", "Tiếng Đức"), Map.entry("russian", "Tiếng Nga"), Map.entry("spanish", "Tiếng Tây Ban Nha"),
            Map.entry("vietnamese", "Tiếng Việt"), Map.entry("ielts", "Tiếng Anh"), Map.entry("toeic", "Tiếng Anh"),
            Map.entry("toefl", "Tiếng Anh"), Map.entry("vstep", "Tiếng Anh"), Map.entry("jlpt", "Tiếng Nhật"),
            Map.entry("topik", "Tiếng Hàn"), Map.entry("hsk", "Tiếng Trung"));

    public static ParsedCv parse(String rawText) {
        Map<Section, List<Line>> sections = split(rawText == null ? "" : rawText);
        List<Line> skills = sections.get(Section.SKILLS);
        return new ParsedCv(
                summary(sections.get(Section.SUMMARY)),
                educations(sections.get(Section.EDUCATION)),
                experiences(sections.get(Section.EXPERIENCE)),
                projects(sections.get(Section.PROJECTS)),
                skills == null ? rawText : join(skills, "\n"),
                languages(sections));
    }

    // ---------- splitting ----------

    static Map<Section, List<Line>> split(String rawText) {
        Map<Section, List<Line>> sections = new EnumMap<>(Section.class);
        Section current = Section.HEADER;
        List<Line> lines = null;
        for (String rawLine : Normalizer.normalize(rawText, Normalizer.Form.NFC).split("\\R")) {
            // some PDF fonts extract "-" as a soft hyphen
            String text = rawLine.replace('\u00AD', '-').replace(' ', ' ').replaceAll("\\s+", " ").trim();
            if (text.isEmpty()) {
                continue;
            }
            Section heading = headingOf(text);
            if (heading != null) {
                current = heading;
                lines = sections.computeIfAbsent(current, k -> new ArrayList<>());
                continue;
            }
            if (lines == null) {
                lines = sections.computeIfAbsent(current, k -> new ArrayList<>());
            }
            Matcher bullet = BULLET.matcher(text);
            if (bullet.find()) {
                String body = text.substring(bullet.end()).trim();
                if (!body.isEmpty()) {
                    lines.add(new Line(body, true));
                }
                continue;
            }
            // PDF line wrap: an unfinished bullet or long paragraph line continues on the next line
            if (!lines.isEmpty()) {
                Line last = lines.get(lines.size() - 1);
                if ((last.bullet() || last.text().length() > 80) && !last.text().matches(".*[.!?:;]$")
                        && !RANGE.matcher(text).find()) {
                    lines.set(lines.size() - 1, new Line(last.text() + " " + text, last.bullet()));
                    continue;
                }
            }
            lines.add(new Line(text, false));
        }
        return sections;
    }

    private static Section headingOf(String text) {
        if (text.length() > 40) {
            return null;
        }
        String key = text.replaceAll("[:：]+$", "").trim().toUpperCase(Locale.ROOT);
        // "HỌC VẤN & CHỨNG CHỈ": the first part decides
        return HEADINGS.getOrDefault(key, HEADINGS.get(key.split(" (?:&|VÀ|AND) ")[0]));
    }

    /** Groups section lines into entries: a header line after body lines starts a new entry. */
    static List<List<Line>> entries(List<Line> lines) {
        List<List<Line>> entries = new ArrayList<>();
        List<Line> current = null;
        boolean seenBody = false;
        for (Line line : lines) {
            boolean body = isBody(line);
            if (current == null || (!body && seenBody)) {
                current = new ArrayList<>();
                entries.add(current);
                seenBody = false;
            }
            current.add(line);
            seenBody |= body;
        }
        return entries;
    }

    private static boolean isBody(Line line) {
        String t = line.text();
        return line.bullet() || t.length() > 120 || (t.endsWith(".") && t.length() > 60);
    }

    // ---------- sections ----------

    private static String summary(List<Line> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Line line : lines) {
            if (!sb.isEmpty()) {
                sb.append(line.bullet() ? "\n" : " ");
            }
            sb.append(line.bullet() ? "• " : "").append(line.text());
        }
        return sb.toString();
    }

    private static List<EducationItem> educations(List<Line> lines) {
        List<EducationItem> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }
        EduBuilder cur = new EduBuilder();
        for (Line line : lines) {
            String text = line.text();
            boolean schoolLine = SCHOOL.matcher(text).find();
            Matcher degreeMatcher = DEGREE.matcher(text);
            boolean degreeLine = degreeMatcher.find();
            if ((schoolLine && !degreeLine && cur.school != null) || (degreeLine && cur.degree != null)) {
                cur.build(result);
                cur = new EduBuilder();
            }
            Matcher range = RANGE.matcher(text);
            if (cur.range == null && range.find()) {
                cur.range = toRange(range);
                text = without(text, range);
            }
            Matcher gpa = GPA.matcher(text);
            if (gpa.find()) {
                float value = Float.parseFloat(gpa.group(1).replace(',', '.'));
                if (value <= 4.0f) {
                    cur.gpa = value;
                }
                text = without(text, gpa);
            }
            if (degreeLine) {
                degreeLine = degreeMatcher.reset(text).find(); // groups without the dates and GPA
            }
            if (text.isEmpty()) {
                continue;
            }
            Matcher major = MAJOR_LABEL.matcher(text);
            Matcher majorAt = MAJOR_AT_SCHOOL.matcher(text);
            if (cur.school == null && majorAt.find()) {
                cur.major = clean(majorAt.group(1));
                cur.school = clean(majorAt.group(2));
            } else if (major.find()) {
                cur.major = cur.major == null ? clean(major.group(1)) : cur.major;
            } else if (degreeLine) {
                cur.degree = degreeOf(degreeMatcher.group(1));
                for (String part : degreeMatcher.group(2).split("[,|]|\\s[–—\\-]\\s")) {
                    String p = clean(part);
                    if (p.isEmpty()) {
                        continue;
                    }
                    if (SCHOOL.matcher(p).find() && cur.school == null) {
                        cur.school = p;
                    } else if (cur.major == null) {
                        cur.major = p;
                    }
                }
            } else if (schoolLine && cur.school == null) {
                cur.school = clean(text);
            } else if (cur.major == null && text.length() <= 100 && cur.school != null) {
                cur.major = text;
            } else {
                cur.description.add(text);
            }
        }
        cur.build(result);
        return result;
    }

    private static final class EduBuilder {
        String school;
        String major;
        Degree degree;
        Float gpa;
        Range range;
        final List<String> description = new ArrayList<>();

        void build(List<EducationItem> out) {
            if (school == null) {
                return;
            }
            out.add(new EducationItem(cut(school, 200), cut(major, 150), degree, gpa,
                    description.isEmpty() ? null : String.join("\n", description),
                    range == null ? null : range.start(), range == null ? null : range.end()));
        }
    }

    /** Degree a line starts with ("Cử nhân Marketing"), or null. */
    static Degree degreeIn(String text) {
        Matcher m = DEGREE.matcher(text);
        return m.find() ? degreeOf(m.group(1)) : null;
    }

    private static Degree degreeOf(String word) {
        String w = word.toLowerCase(Locale.ROOT);
        if (w.startsWith("thạc") || w.startsWith("master") || w.startsWith("m.") || w.startsWith("msc")) {
            return Degree.MASTER;
        }
        if (w.startsWith("tiến") || w.startsWith("ph") || w.startsWith("doctor")) {
            return Degree.PHD;
        }
        if (w.startsWith("cao") || w.startsWith("associate")) {
            return Degree.COLLEGE;
        }
        if (w.startsWith("high") || w.startsWith("thpt")) {
            return Degree.HIGH_SCHOOL;
        }
        return Degree.BACHELOR;
    }

    private static List<ExperienceItem> experiences(List<Line> lines) {
        List<ExperienceItem> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }
        for (List<Line> entry : entries(lines)) {
            Range range = null;
            int rangeHeader = -1;
            List<String> headers = new ArrayList<>();
            List<String> body = new ArrayList<>();
            for (Line line : entry) {
                if (isBody(line)) {
                    body.add(line.text());
                    continue;
                }
                String text = line.text();
                Matcher m = RANGE.matcher(text);
                if (range == null && m.find()) {
                    range = toRange(m);
                    rangeHeader = headers.size();
                    text = without(text, m);
                }
                if (!text.isEmpty()) {
                    headers.add(text);
                }
            }
            boolean oneLine = headers.size() == 1;
            if (oneLine) {
                // "Title — Company (2023 - Present)" on one line
                headers = List.of(headers.get(0).split("\\s+[–—\\-|]\\s+", 2));
            }
            String company = first(headers, COMPANY);
            if (company == null && headers.size() >= 2) {
                // "Company 06/2024 – Present" then "Title"; otherwise "Title" / "Company" / "06/2024 – Present"
                company = rangeHeader == 0 && !oneLine ? headers.get(0) : first(headers, COMPANY_HINT);
                company = company != null ? company : headers.get(1);
            }
            String chosen = company;
            String position = headers.stream().filter(h -> !h.equals(chosen)).findFirst().orElse(null);
            if (company != null && position != null) {
                result.add(experience(company, position, body, range));
            }
        }
        return result;
    }

    private static String first(List<String> headers, Pattern pattern) {
        return headers.stream().filter(h -> pattern.matcher(h).find()).findFirst().orElse(null);
    }

    private static ExperienceItem experience(String company, String position, List<String> body, Range range) {
        String title = clean(position.split("\\|")[0]);
        return new ExperienceItem(cut(company, 200), cut(title.isEmpty() ? position : title, 150), bullets(body),
                range != null && range.current(), range == null ? null : range.start(),
                range == null ? null : range.end());
    }

    private static List<ProjectItem> projects(List<Line> lines) {
        List<ProjectItem> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }
        for (List<Line> entry : entries(lines)) {
            Range range = null;
            String name = null;
            String role = null;
            String url = null;
            List<String> description = new ArrayList<>();
            for (Line line : entry) {
                String text = line.text();
                Matcher u = URL.matcher(text);
                if (url == null && u.find()) {
                    url = u.group(1).replaceAll("[).,;]+$", "");
                }
                Matcher r = ROLE.matcher(text);
                if (role == null && r.find()) {
                    role = clean(r.group(1));
                    continue;
                }
                if (name == null && !isBody(line)) {
                    Matcher m = RANGE.matcher(text);
                    if (m.find()) {
                        range = toRange(m);
                        text = text.substring(0, m.start()) + " " + text.substring(m.end());
                    }
                    name = clean(LINK_SUFFIX.matcher(text).replaceFirst(""));
                    continue;
                }
                description.add(text);
            }
            if (name != null && !name.isEmpty()) {
                result.add(new ProjectItem(cut(name, 255), cut(role, 150), url, bullets(description),
                        range == null ? null : range.start(), range == null ? null : range.end()));
            }
        }
        return result;
    }

    private static List<LanguageItem> languages(Map<Section, List<Line>> sections) {
        Map<String, String> found = new LinkedHashMap<>();
        for (Map.Entry<Section, List<Line>> section : sections.entrySet()) {
            for (Line line : section.getValue()) {
                String text = line.text();
                Matcher m = LANGUAGE.matcher(text);
                if (m.find()) {
                    addLanguage(found, canonicalLanguage(m.group(1)), levelOf(m.group(2)));
                } else if (section.getKey() == Section.LANGUAGES) {
                    String[] parts = text.split("\\s*[:\\-–(]\\s*", 2);
                    addLanguage(found, clean(parts[0]), parts.length > 1 ? levelOf(parts[1]) : "");
                }
                Matcher cert = LANGUAGE_CERT.matcher(text);
                while (cert.find()) {
                    addLanguage(found, LANGUAGE_NAMES.get(cert.group(1).split(" ")[0].toLowerCase(Locale.ROOT)),
                            cert.group(1).toUpperCase(Locale.ROOT) + " " + cert.group(2));
                }
            }
        }
        found.remove("Tiếng Việt"); // the profile section is for foreign languages
        List<LanguageItem> result = new ArrayList<>();
        found.forEach((name, level) -> result.add(new LanguageItem(name, level)));
        return result;
    }

    private static void addLanguage(Map<String, String> found, String name, String level) {
        if (name == null || name.isEmpty() || name.length() > 40) {
            return;
        }
        String existing = found.get(name);
        if (existing == null || (existing.isEmpty() && !level.isEmpty())) {
            found.put(name, level);
        }
    }

    private static String canonicalLanguage(String raw) {
        String key = raw.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        if (key.startsWith("tiếng ")) {
            String rest = key.substring("tiếng ".length());
            return "Tiếng " + Character.toUpperCase(rest.charAt(0)) + rest.substring(1);
        }
        return LANGUAGE_NAMES.getOrDefault(key, raw);
    }

    private static String levelOf(String rest) {
        String level = rest.split("[,;]|\\.\\s|\\.$")[0].replaceAll("[()]", "");
        return cut(clean(level), 50);
    }

    // ---------- helpers ----------

    static Range toRange(Matcher m) {
        LocalDate start = toDate(m.group(1));
        String endText = m.group(2);
        boolean current = !YEAR.matcher(endText).find();
        LocalDate end = current ? null : toDate(endText);
        if (start != null && end != null && end.isBefore(start)) {
            end = null; // DB check constraint: start_date <= end_date
        }
        return new Range(start, end, current);
    }

    private static LocalDate toDate(String text) {
        Matcher year = YEAR.matcher(text);
        if (!year.find()) {
            return null;
        }
        int month = 1;
        Matcher num = NUM_MONTH.matcher(text);
        if (num.find()) {
            month = Integer.parseInt(num.group(1));
        } else {
            String lower = text.toLowerCase(Locale.ROOT);
            for (int i = 0; i < MONTHS.size(); i++) {
                if (lower.startsWith(MONTHS.get(i))) {
                    month = i + 1;
                }
            }
        }
        return LocalDate.of(Integer.parseInt(year.group()), month, 1);
    }

    /**
     * Whole-word check that a CV mentions a catalog skill. Names look like "PostgreSQL / MySQL" or
     * "CRM (Salesforce / HubSpot)": any alias in the text counts.
     */
    public static boolean mentionsSkill(String text, String skillName) {
        if (text == null || skillName == null) {
            return false;
        }
        text = text.replace('\u00A0', ' '); // PDF text often uses no-break spaces
        for (String alias : skillName.replaceAll("\\(.*?\\)", "").split("/")) {
            String a = alias.trim();
            if (a.length() < 2) {
                continue; // "C" or "R" would match any lone letter
            }
            // short aliases (AI, Go) only match with exact case to avoid hitting ordinary words
            int flags = a.length() <= 3 ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
            // the second lookbehind: CVs built in the app are JSON, where a line break is a literal "\n"
            if (Pattern.compile("(?:(?<![\\p{L}\\p{N}+#.])|(?<=\\\\[nrt]))" + Pattern.quote(a) + "(?![\\p{L}\\p{N}+#])", flags)
                    .matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    private static String bullets(List<String> lines) {
        if (lines.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(sb.isEmpty() ? "" : "\n").append("• ").append(line);
        }
        return sb.toString();
    }

    private static String join(List<Line> lines, String sep) {
        StringBuilder sb = new StringBuilder();
        for (Line line : lines) {
            sb.append(sb.isEmpty() ? "" : sep).append(line.text());
        }
        return sb.toString();
    }

    /** The line without the matched dates or GPA, and without the brackets that held them. */
    private static String without(String text, Matcher m) {
        return clean((text.substring(0, m.start()) + " " + text.substring(m.end())).replaceAll("\\(\\s*\\)", " "));
    }

    private static String clean(String text) {
        return text.replaceAll("\\s+", " ").replaceAll("^[\\s,|:–—\\-]+|[\\s,|:–—\\-.]+$", "").trim();
    }

    private static String cut(String text, int max) {
        return text == null || text.length() <= max ? text : text.substring(0, max);
    }
}
