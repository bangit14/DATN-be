package com.backend.itjob.job.service;

import com.backend.itjob.job.dto.response.JdDraftResponse;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Reads the job form's fields out of a JD's plain text (from Tika): title, level, sections, salary, place, skills.
 * Rule-based on the headings and phrases Vietnamese and English JDs use; anything it cannot find is null so the
 * form keeps its own value. The employer reviews every field before posting.
 */
final class JdParser {

    record CatalogSkill(Long id, String name) {
    }

    private enum Sec { DESC, REQ, BENEFIT, LOCATION, OTHER }

    // Headings, accent-free and lower case. "prefix" ones may go on for a few words ("Yêu cầu ứng viên"),
    // "exact" ones must be the whole heading ("Job Description Java Developer" is a title, not a heading).
    private static final Map<String, Sec> PREFIX_HEADINGS = new LinkedHashMap<>();
    private static final Map<String, Sec> EXACT_HEADINGS = new LinkedHashMap<>();

    static {
        for (String h : List.of("mo ta cong viec", "chi tiet cong viec", "nhiem vu", "trach nhiem")) PREFIX_HEADINGS.put(h, Sec.DESC);
        for (String h : List.of("yeu cau")) PREFIX_HEADINGS.put(h, Sec.REQ);
        for (String h : List.of("quyen loi", "phuc loi", "che do dai ngo", "che do phuc loi")) PREFIX_HEADINGS.put(h, Sec.BENEFIT);
        for (String h : List.of("dia diem", "noi lam viec", "dia chi lam viec")) PREFIX_HEADINGS.put(h, Sec.LOCATION);
        for (String h : List.of("thoi gian lam viec", "lien he", "cach thuc ung tuyen", "ho so", "cac vong phong van",
                "quy trinh", "gioi thieu cong ty", "thong tin lien he")) PREFIX_HEADINGS.put(h, Sec.OTHER);
        for (String h : List.of("mo ta", "cong viec", "job description", "responsibilities", "job responsibilities",
                "what you will do")) EXACT_HEADINGS.put(h, Sec.DESC);
        for (String h : List.of("requirements", "job requirements", "qualifications", "your skills and experience")) EXACT_HEADINGS.put(h, Sec.REQ);
        for (String h : List.of("dai ngo", "benefits", "what we offer", "why you'll love working here")) EXACT_HEADINGS.put(h, Sec.BENEFIT);
        for (String h : List.of("location", "working location", "work location")) EXACT_HEADINGS.put(h, Sec.LOCATION);
        for (String h : List.of("contact", "how to apply", "working time", "about us", "ve chung toi")) EXACT_HEADINGS.put(h, Sec.OTHER);
    }

    private static final Pattern HEADING_NUMBER = Pattern.compile("^(?:[ivxlc]+|\\d+|[a-z])\\s*[.)/:-]\\s*");
    private static final Pattern BULLET = Pattern.compile("^[•●○▪▫◦·➢►▶✓✔❖◆\\-–*+]\\s*");
    private static final Pattern TITLE = Pattern.compile(
            // "Job Description Java Developer" needs no colon; "Vị trí: ..." does, or "Vị trí làm việc" would be a title.
            "^(?:(?:job description|cần tuyển|tuyển dụng)\\s*[:\\-–]?|(?:job title|position|vị trí(?: tuyển dụng| công việc| ứng tuyển)?|chức danh)\\s*[:\\-–])"
                    + "\\s*(.+)$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern YEARS = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*\\+?\\s*(?:-\\s*\\d+(?:[.,]\\d+)?\\s*)?(thang|nam|years?|months?)\\b");
    private static final String AMOUNT = "(\\d+(?:[.,]\\d+)*)";
    private static final String UNIT = "\\s*(trieu|tr|m|million|k)?\\b";
    private static final Pattern SALARY_RANGE = Pattern.compile("\\$?" + AMOUNT + UNIT + "\\s*(?:-|–|~|den|to)\\s*\\$?" + AMOUNT + UNIT);
    private static final Pattern SALARY_UP_TO = Pattern.compile("(?:up to|upto|toi da|toi|len den|len toi|max)\\s*\\$?" + AMOUNT + UNIT);
    private static final Pattern SALARY_FROM = Pattern.compile("(?:tu|from|min|tren)\\s*\\$?" + AMOUNT + "\\s*(trieu|tr|m|million)\\b");
    private static final Pattern DEADLINE = Pattern.compile(
            "(?:han nop|han chot|han cuoi|deadline|het han|nhan ho so (?:den|truoc))[^0-9]{0,25}(\\d{1,2})[/.-](\\d{1,2})[/.-](\\d{4})");
    private static final Pattern VACANCIES = Pattern.compile("so luong(?: can)?(?: tuyen)?(?: dung)?\\s*[:-]?\\s*(\\d{1,3})\\b");

    private JdParser() {
    }

    static JdDraftResponse parse(String text, List<CatalogSkill> catalog) {
        List<String> preamble = new ArrayList<>();
        Map<Sec, List<String>> sections = new EnumMap<>(Sec.class);
        Sec current = null;
        for (String raw : text.split("\n")) {
            String line = raw.strip();
            if (line.isEmpty()) continue;
            Sec heading = heading(line);
            if (heading != null) {
                current = heading;
                sections.putIfAbsent(current, new ArrayList<>());
                int colon = line.indexOf(':');
                String rest = colon < 0 ? "" : line.substring(colon + 1).strip();
                if (!rest.isEmpty()) add(sections.get(current), rest);
                continue;
            }
            add(current == null ? preamble : sections.get(current), line);
        }

        String description = join(sections.get(Sec.DESC));
        String requirements = join(sections.get(Sec.REQ));
        String benefits = join(sections.get(Sec.BENEFIT));
        String place = join(sections.get(Sec.LOCATION));
        String title = title(preamble);
        if (title != null && title.length() > 100) title = title.substring(0, 100).strip(); // the form copies it into position, VARCHAR(100)
        String workMode = workMode(fold(text));
        String location = location(fold(place != null ? place : text));
        if (location == null && "REMOTE".equals(workMode)) location = "Toàn quốc / Remote";

        Salary salary = salary(Stream.concat(lines(benefits), lines(text)).toList());
        String folded = fold(text);
        return new JdDraftResponse(text, title, level(title, requirements, text), description, requirements, benefits,
                location, workMode, salary.min, salary.max, salary.currency, salary.negotiable,
                vacancies(folded), deadline(folded), skills(catalog, requirements, text));
    }

    // ---------- sections ----------

    private static Sec heading(String line) {
        if (BULLET.matcher(line).find() || line.length() > 80) return null;
        // A heading starts with a capital or a number; a wrapped line ("yêu cầu của khách hàng") does not.
        int first = 0;
        while (first < line.length() && !Character.isLetterOrDigit(line.charAt(first))) first++;
        if (first == line.length() || Character.isLowerCase(line.charAt(first))) return null;
        String head = fold(line);
        head = HEADING_NUMBER.matcher(head).replaceFirst("");
        int colon = head.indexOf(':');
        if (colon >= 0) head = head.substring(0, colon);
        head = head.replaceAll("\\(.*?\\)", "").replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").strip();
        if (head.isEmpty() || line.endsWith(".") || line.endsWith(",")) return null;
        Sec exact = EXACT_HEADINGS.get(head);
        if (exact != null) return exact;
        int words = head.split(" ").length;
        for (Map.Entry<String, Sec> h : PREFIX_HEADINGS.entrySet()) {
            if ((head.equals(h.getKey()) || head.startsWith(h.getKey() + " ")) && words <= 6) return h.getValue();
        }
        return null;
    }

    /** Bullets start a new item; a wrapped line (PDF line break mid-sentence) joins the item above it. */
    private static void add(List<String> items, String line) {
        Matcher bullet = BULLET.matcher(line);
        if (bullet.find()) {
            items.add("- " + line.substring(bullet.end()).strip());
            return;
        }
        if (!items.isEmpty()) {
            String last = items.get(items.size() - 1);
            if (last.startsWith("- ") && !last.matches(".*[.!?:;]$")) {
                items.set(items.size() - 1, last + " " + line);
                return;
            }
        }
        items.add(line);
    }

    private static String join(List<String> items) {
        return items == null || items.isEmpty() ? null : String.join("\n", items);
    }

    private static Stream<String> lines(String s) {
        return s == null ? Stream.empty() : s.lines();
    }

    // ---------- single fields ----------

    private static String title(List<String> preamble) {
        for (String line : preamble) {
            Matcher m = TITLE.matcher(line);
            if (m.find()) {
                String t = clean(m.group(1));
                if (t.length() >= 2) return t;
            }
        }
        for (String line : preamble) {
            String f = fold(line);
            boolean company = Stream.of("cong ty", "company", "tap doan", "ngan hang", "luu y", "note", "(")
                    .anyMatch(f::startsWith) || f.matches(".*\\b(ltd|jsc|corp|inc)\\b.*");
            if (!company && line.length() <= 120 && !line.endsWith(":")) {
                String t = clean(line);
                if (t.length() >= 2) return t;
            }
        }
        return null;
    }

    private static String clean(String s) {
        return s.replaceAll("\\(.*?\\)", "").replaceAll("^[\\s\\-–:]+|[\\s\\-–:.,]+$", "").strip();
    }

    private static String level(String title, String requirements, String text) {
        String t = fold(title == null ? "" : title);
        if (t.matches(".*\\b(intern|thuc tap)\\b.*")) return "Intern";
        if (t.matches(".*\\bfresher\\b.*")) return "Fresher";
        if (t.matches(".*\\bjunior\\b.*")) return "Junior";
        if (t.matches(".*\\b(middle|mid)\\b.*")) return "Middle";
        if (t.matches(".*\\b(senior|sr)\\b.*")) return "Senior";
        if (t.matches(".*\\b(lead|truong nhom)\\b.*")) return "Lead";
        if (t.matches(".*\\b(manager|truong phong|head of)\\b.*")) return "Manager";

        String body = fold(requirements != null ? requirements : text);
        if (body.matches("(?s).*\\b(thuc tap sinh|intern|internship)\\b.*")) return "Intern";
        if (body.matches("(?s).*\\b(moi tot nghiep|fresher|chua co kinh nghiem|khong yeu cau kinh nghiem)\\b.*")) return "Fresher";
        for (String line : body.split("\n")) {
            if (!line.contains("kinh nghiem") && !line.contains("experience")) continue;
            Matcher m = YEARS.matcher(line);
            if (m.find()) {
                double years = Double.parseDouble(m.group(1).replace(',', '.'));
                if (m.group(2).startsWith("thang") || m.group(2).startsWith("month")) years /= 12;
                return years >= 4 ? "Senior" : years >= 2 ? "Middle" : years > 0 ? "Junior" : "Fresher";
            }
        }
        return null;
    }

    private static String workMode(String f) {
        if (f.matches("(?s).*\\bhybrid\\b.*")) return "HYBRID";
        if (f.matches("(?s).*\\b(on-?site|on site|tai van phong)\\b.*")) return "ONSITE";
        if (f.matches("(?s).*\\b(remote|lam viec tu xa|wfh|work from home)\\b.*")) return "REMOTE";
        return null;
    }

    /** The job form's city options; the one named first wins. */
    private static String location(String f) {
        Map<String, String> cities = Map.of("ha noi", "Hà Nội", "hanoi", "Hà Nội", "ho chi minh", "TP. Hồ Chí Minh",
                "hcm", "TP. Hồ Chí Minh", "sai gon", "TP. Hồ Chí Minh", "da nang", "Đà Nẵng", "can tho", "Cần Thơ");
        String best = null;
        int at = Integer.MAX_VALUE;
        for (Map.Entry<String, String> c : cities.entrySet()) {
            Matcher m = Pattern.compile("\\b" + c.getKey() + "\\b").matcher(f);
            if (m.find() && m.start() < at) {
                at = m.start();
                best = c.getValue();
            }
        }
        return best;
    }

    private record Salary(Long min, Long max, String currency, Boolean negotiable) {
    }

    /** First line that talks about pay and states an amount; benefits section first. "9-13M" = 9 to 13 million VND. */
    private static Salary salary(List<String> lines) {
        boolean negotiable = false;
        for (String line : lines) {
            String f = fold(line);
            if (!f.matches(".*\\b(luong|salary|thu nhap|income)\\b.*")) continue;
            String currency = f.contains("usd") || f.contains("$") ? "USD" : "VND";
            Matcher m = SALARY_RANGE.matcher(f);
            if (m.find()) {
                Long min = amount(m.group(1), m.group(2) != null ? m.group(2) : m.group(4), currency);
                Long max = amount(m.group(3), m.group(4), currency);
                if (min != null && max != null && max >= min) return new Salary(min, max, currency, false);
            }
            m = SALARY_UP_TO.matcher(f);
            if (m.find()) {
                Long max = amount(m.group(1), m.group(2), currency);
                if (max != null) return new Salary(null, max, currency, false);
            }
            m = SALARY_FROM.matcher(f);
            if (m.find()) {
                Long min = amount(m.group(1), m.group(2), currency);
                if (min != null) return new Salary(min, null, currency, false);
            }
            negotiable |= f.matches(".*\\b(thoa thuan|negotiable|canh tranh|competitive)\\b.*");
        }
        return new Salary(null, null, null, negotiable ? Boolean.TRUE : null);
    }

    /** "15.000.000" -> 15000000; "9" or "9m"/"9 trieu" in VND -> 9000000; "1,5k" USD -> 1500. Null when implausible. */
    private static Long amount(String number, String unit, String currency) {
        double value;
        if (number.matches("\\d{1,3}([.,]\\d{3})+")) {
            value = Double.parseDouble(number.replaceAll("[.,]", ""));
        } else {
            try {
                value = Double.parseDouble(number.replace(',', '.'));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if ("k".equals(unit)) value *= 1_000;
        if ("VND".equals(currency) && value < 1_000) value *= 1_000_000; // "9-13M", "15 triệu", "9-13" next to "lương"
        long v = Math.round(value);
        return ("VND".equals(currency) ? v >= 1_000_000 && v <= 1_000_000_000 : v >= 100 && v <= 100_000) ? v : null;
    }

    private static Integer vacancies(String f) {
        Matcher m = VACANCIES.matcher(f);
        if (!m.find()) return null;
        int n = Integer.parseInt(m.group(1));
        return n > 0 ? n : null;
    }

    private static String deadline(String f) {
        Matcher m = DEADLINE.matcher(f);
        if (!m.find()) return null;
        try {
            return LocalDate.of(Integer.parseInt(m.group(3)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1))).toString();
        } catch (RuntimeException e) {
            return null; // 31/02 and the like
        }
    }

    // ---------- skills ----------

    /**
     * Catalog skills named in the JD; those in the requirements are must-haves. A name counts by any "/"-separated
     * part, without its "(...)" note. The first half of an "&" part ("Giao tiếp & Thuyết trình" -> "Giao tiếp") counts
     * only in the requirements: elsewhere such halves are ordinary words ("nghiên cứu phát triển phần mềm").
     */
    private static List<JdDraftResponse.Skill> skills(List<CatalogSkill> catalog, String requirements, String text) {
        List<JdDraftResponse.Skill> must = new ArrayList<>();
        List<JdDraftResponse.Skill> nice = new ArrayList<>();
        for (CatalogSkill s : catalog) {
            List<Pattern> full = new ArrayList<>();
            List<Pattern> half = new ArrayList<>();
            for (String part : s.name().replaceAll("\\(.*?\\)", " ").split("/")) {
                addPattern(full, part.strip());
                int amp = part.indexOf('&');
                if (amp > 0) addPattern(half, part.substring(0, amp).strip());
            }
            if (requirements != null && Stream.concat(full.stream(), half.stream()).anyMatch(p -> p.matcher(requirements).find())) {
                must.add(new JdDraftResponse.Skill(String.valueOf(s.id()), s.name(), "HIGH", true));
            } else if (full.stream().anyMatch(p -> p.matcher(text).find())) {
                nice.add(new JdDraftResponse.Skill(String.valueOf(s.id()), s.name(), "MEDIUM", false));
            }
        }
        must.addAll(nice);
        return must;
    }

    private static void addPattern(List<Pattern> out, String token) {
        if (token.length() < 2) return; // "C" in "C / C++" would match any lone C
        // Short all-capital names (PR, SEO, AWS) match that exact case only, or "pr" in running text would count.
        int flags = token.length() <= 3 && token.equals(token.toUpperCase(Locale.ROOT))
                ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        out.add(Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(token) + "(?![\\p{L}\\p{N}])", flags));
    }

    /** Lower case, no accents, đ -> d: headings and keywords are matched on this form. */
    static String fold(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
}
