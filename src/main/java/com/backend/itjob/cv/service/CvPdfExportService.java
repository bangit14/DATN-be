package com.backend.itjob.cv.service;

import com.backend.itjob.cv.exception.CvExportException;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CvPdfExportService {

    /** Family name (as written in the CV's CSS), weight and classpath file of each embedded font. */
    private record EmbeddedFont(String family, int weight, String path) {}

    // Roboto is the CV font; Noto Sans stays as the fallback named after it in the CV's font-family list.
    private static final List<EmbeddedFont> FONTS = List.of(
            new EmbeddedFont("Roboto", 400, "fonts/Roboto-Regular.ttf"),
            new EmbeddedFont("Roboto", 700, "fonts/Roboto-Bold.ttf"),
            new EmbeddedFont("Noto Sans", 400, "fonts/NotoSans-Regular.ttf"),
            new EmbeddedFont("Noto Sans", 700, "fonts/NotoSans-Bold.ttf"));

    private final Map<EmbeddedFont, byte[]> fontBytes = new LinkedHashMap<>();

    public CvPdfExportService() {
        loadFonts();
    }

    private void loadFonts() {
        for (EmbeddedFont font : FONTS) {
            ClassPathResource res = new ClassPathResource(font.path());
            if (!res.exists()) {
                log.warn("Thiếu font {} trong resources", font.path());
                continue;
            }
            try (InputStream is = res.getInputStream()) {
                fontBytes.put(font, is.readAllBytes());
            } catch (Exception e) {
                log.warn("Không thể tải font {}: {}", font.path(), e.getMessage());
            }
        }
    }

    public byte[] exportToPdf(String htmlContent) {
        if (htmlContent == null || htmlContent.isBlank()) {
            throw new CvExportException("Nội dung HTML của CV không được để trống");
        }

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        try {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            // Client HTML is untrusted: only inline data: URIs may load (blocks SSRF / local file reads).
            builder.useUriResolver((baseUri, uri) -> uri != null && uri.startsWith("data:") ? uri : null);

            // Nhúng font tiếng Việt
            fontBytes.forEach((font, bytes) -> builder.useFont(() -> new ByteArrayInputStream(bytes),
                    font.family(), font.weight(), BaseRendererBuilder.FontStyle.NORMAL, true));

            builder.withHtmlContent(htmlContent, null);
            builder.toStream(os);
            builder.run();

            return os.toByteArray();
        } catch (Exception e) {
            log.error("Lỗi xuất CV sang PDF: {}", e.getMessage(), e);
            throw new CvExportException("Xuất PDF thất bại: " + e.getMessage(), e);
        }
    }
}
